import { query, withTransaction } from '../config/db.js';
import { env } from '../config/env.js';
import { pickRandomPetByDropRates } from '../services/petService.js';
import { HttpError } from '../utils/httpError.js';
import { isUuid, parseIntInRange, validationError } from '../utils/validation.js';

const EGG_TYPES = new Set(['common', 'rare', 'epic']);

function formatCatalogPet(pet) {
  const isUnlocked = Boolean(pet.unlocked);
  const imageData = pet.image_data || pet.image_url || null;
  return {
    id: pet.id,
    name: pet.name,
    title: pet.title || pet.name,
    species: pet.species || 'spirit',
    emoji: pet.emoji || '🐾',
    rarity: pet.rarity,
    description: pet.description || '',
    imageData,
    image_data: imageData,
    imageUrl: imageData,
    unlockCost: Number(pet.unlock_cost ?? 50),
    isUnlocked,
    unlocked: isUnlocked,
    quantity: Number(pet.quantity ?? (isUnlocked ? 1 : 0)),
    acquiredAt: pet.acquired_at ?? null
  };
}

function formatIncubator(row) {
  if (!row) return null;
  const elapsed = Math.max(0, Number(row.elapsed_seconds ?? 0));
  const duration = Number(row.hatch_duration_seconds);
  const remaining = Math.max(0, duration - elapsed);
  return {
    id: row.id,
    eggType: row.egg_type,
    startTime: row.start_time,
    hatchDurationSeconds: duration,
    elapsedSeconds: elapsed,
    remainingSeconds: remaining,
    readyToHatch: remaining === 0
  };
}

function formatEggInventory(rows) {
  const inventory = { common: 0, rare: 0, epic: 0 };
  for (const row of rows) {
    if (row.egg_type in inventory) {
      inventory[row.egg_type] = Number(row.quantity);
    }
  }
  return inventory;
}

export async function getState(request, response) {
  const [userRes, eggTypesRes, activeIncubatorsRes, petsRes] = await Promise.all([
    query('SELECT coins FROM users WHERE id = $1 AND deleted_at IS NULL', [request.user.id]),
    query('SELECT type, name, price, hatch_duration_seconds, drop_rates, description FROM egg_types ORDER BY price ASC'),
    query(
      `SELECT id, egg_type, start_time, hatch_duration_seconds,
              EXTRACT(EPOCH FROM (NOW() - start_time))::int AS elapsed_seconds
       FROM incubators
       WHERE user_id = $1 AND claimed_at IS NULL
       ORDER BY created_at ASC`,
      [request.user.id]
    ),
    query(
      `SELECT p.id, p.name, p.title, p.species, p.emoji, p.rarity, p.description,
              COALESCE(p.image_data, p.image_url) AS image_data, p.image_url, p.unlock_cost,
              (up.id IS NOT NULL) AS unlocked,
              COALESCE(up.quantity, 0)::int AS quantity,
              up.acquired_at
       FROM pets p
       LEFT JOIN user_pets up ON up.pet_id = p.id AND up.user_id = $1
       ORDER BY CASE p.rarity
         WHEN 'common' THEN 1
         WHEN 'rare' THEN 2
         WHEN 'epic' THEN 3
         ELSE 4
       END, p.name`,
      [request.user.id]
    )
  ]);

  if (!userRes.rowCount) {
    throw new HttpError(404, 'Account not found.', 'user_not_found');
  }

  const activeIncubators = activeIncubatorsRes.rows.map(formatIncubator);
  const catalog = petsRes.rows.map(formatCatalogPet);
  const groupedCatalog = {
    common: catalog.filter((pet) => pet.rarity === 'common'),
    rare: catalog.filter((pet) => pet.rarity === 'rare'),
    epic: catalog.filter((pet) => pet.rarity === 'epic'),
    legendary: catalog.filter((pet) => pet.rarity === 'legendary')
  };

  response.set('Cache-Control', 'no-store');
  response.json({
    coins: Number(userRes.rows[0].coins),
    shopEggs: eggTypesRes.rows.map((row) => ({
      eggType: row.type,
      name: row.name,
      price: Number(row.price),
      hatchDurationSeconds: env.INCUBATION_SECONDS_OVERRIDE ?? Number(row.hatch_duration_seconds),
      dropRates: row.drop_rates,
      description: row.description
    })),
    activeIncubators,
    activeIncubator: activeIncubators[0] ?? null,
    catalog,
    groupedCatalog,
    pets: catalog
  });
}

export async function buyEgg(request, response) {
  const eggType = typeof request.body?.eggType === 'string' ? request.body.eggType.trim().toLowerCase() : '';
  if (!EGG_TYPES.has(eggType)) {
    throw validationError('eggType must be one of: common, rare, epic.');
  }
  const quantity = parseIntInRange(request.body?.quantity, { min: 1, max: 10, fallback: 1, field: 'quantity' });
  const autoStart = Boolean(request.body?.autoStart);

  const result = await withTransaction(async (client) => {
    const userRes = await client.query(
      'SELECT id, coins FROM users WHERE id = $1 AND deleted_at IS NULL FOR UPDATE',
      [request.user.id]
    );
    if (!userRes.rowCount) {
      throw new HttpError(404, 'Account not found.', 'user_not_found');
    }

    const eggTypeRes = await client.query(
      'SELECT type, name, price, hatch_duration_seconds FROM egg_types WHERE type = $1',
      [eggType]
    );
    if (!eggTypeRes.rowCount) {
      throw new HttpError(404, 'Egg type not found.', 'egg_not_found');
    }

    const eggInfo = eggTypeRes.rows[0];
    const totalCost = Number(eggInfo.price) * quantity;
    const currentCoins = Number(userRes.rows[0].coins);
    if (currentCoins < totalCost) {
      throw new HttpError(409, 'Not enough coins to buy this egg.', 'insufficient_coins', {
        requiredCoins: totalCost,
        currentCoins
      });
    }

    const updatedUser = await client.query(
      'UPDATE users SET coins = coins - $2, updated_at = NOW() WHERE id = $1 RETURNING coins',
      [request.user.id, totalCost]
    );

    if (autoStart) {
      const durationSeconds = env.INCUBATION_SECONDS_OVERRIDE ?? Number(eggInfo.hatch_duration_seconds);
      const createdIncubators = [];
      for (let i = 0; i < quantity; i += 1) {
        const created = await client.query(
          `INSERT INTO incubators (user_id, egg_type, start_time, hatch_duration_seconds)
           VALUES ($1, $2, NOW(), $3)
           RETURNING id, egg_type, start_time, hatch_duration_seconds, 0 AS elapsed_seconds`,
          [request.user.id, eggType, durationSeconds]
        );
        createdIncubators.push(formatIncubator(created.rows[0]));
      }

      const allActiveRes = await client.query(
        `SELECT id, egg_type, start_time, hatch_duration_seconds,
                EXTRACT(EPOCH FROM (NOW() - start_time))::int AS elapsed_seconds
         FROM incubators
         WHERE user_id = $1 AND claimed_at IS NULL
         ORDER BY created_at ASC`,
        [request.user.id]
      );

      return {
        eggType,
        eggName: eggInfo.name,
        quantityPurchased: quantity,
        totalCost,
        coins: Number(updatedUser.rows[0].coins),
        incubator: createdIncubators[0],
        activeIncubators: allActiveRes.rows.map(formatIncubator)
      };
    }

    await client.query(
      `INSERT INTO user_eggs (user_id, egg_type, quantity, updated_at)
       VALUES ($1, $2, $3, NOW())
       ON CONFLICT (user_id, egg_type) DO UPDATE
         SET quantity = user_eggs.quantity + EXCLUDED.quantity,
             updated_at = NOW()`,
      [request.user.id, eggType, quantity]
    );

    const invRes = await client.query('SELECT egg_type, quantity FROM user_eggs WHERE user_id = $1', [request.user.id]);

    return {
      eggType,
      eggName: eggInfo.name,
      quantityPurchased: quantity,
      totalCost,
      coins: Number(updatedUser.rows[0].coins),
      eggInventory: formatEggInventory(invRes.rows)
    };
  });

  response.status(201).json(result);
}

export async function startIncubator(request, response) {
  const eggType = typeof request.body?.eggType === 'string' ? request.body.eggType.trim().toLowerCase() : '';
  if (!EGG_TYPES.has(eggType)) {
    throw validationError('eggType must be one of: common, rare, epic.');
  }

  const result = await withTransaction(async (client) => {
    const ownedRes = await client.query(
      'SELECT quantity FROM user_eggs WHERE user_id = $1 AND egg_type = $2 FOR UPDATE',
      [request.user.id, eggType]
    );
    const ownedCount = Number(ownedRes.rows[0]?.quantity ?? 0);
    if (ownedCount < 1) {
      throw new HttpError(409, 'You do not have this egg in your inventory.', 'insufficient_eggs');
    }

    const eggTypeRes = await client.query(
      'SELECT hatch_duration_seconds FROM egg_types WHERE type = $1',
      [eggType]
    );
    const durationSeconds = env.INCUBATION_SECONDS_OVERRIDE ?? Number(eggTypeRes.rows[0].hatch_duration_seconds);

    await client.query(
      `UPDATE user_eggs
       SET quantity = quantity - 1, updated_at = NOW()
       WHERE user_id = $1 AND egg_type = $2`,
      [request.user.id, eggType]
    );

    const createdRes = await client.query(
      `INSERT INTO incubators (user_id, egg_type, start_time, hatch_duration_seconds)
       VALUES ($1, $2, NOW(), $3)
       RETURNING id, egg_type, start_time, hatch_duration_seconds, 0 AS elapsed_seconds`,
      [request.user.id, eggType, durationSeconds]
    );

    const allActiveRes = await client.query(
      `SELECT id, egg_type, start_time, hatch_duration_seconds,
              EXTRACT(EPOCH FROM (NOW() - start_time))::int AS elapsed_seconds
       FROM incubators
       WHERE user_id = $1 AND claimed_at IS NULL
       ORDER BY created_at ASC`,
      [request.user.id]
    );

    return {
      incubator: formatIncubator(createdRes.rows[0]),
      activeIncubators: allActiveRes.rows.map(formatIncubator)
    };
  });

  response.status(201).json(result);
}

export async function hatchIncubator(request, response) {
  const incubatorId = request.body?.incubatorId;
  const instant = Boolean(request.body?.instant);
  if (incubatorId !== undefined && incubatorId !== null && !isUuid(incubatorId)) {
    throw validationError('Invalid incubatorId format.');
  }

  const result = await withTransaction(async (client) => {
    const incubatorRes = incubatorId
      ? await client.query(
        `SELECT id, egg_type, start_time, hatch_duration_seconds, claimed_at,
                EXTRACT(EPOCH FROM (NOW() - start_time))::int AS elapsed_seconds
         FROM incubators
         WHERE id = $1 AND user_id = $2
         FOR UPDATE`,
        [incubatorId, request.user.id]
      )
      : await client.query(
        `SELECT id, egg_type, start_time, hatch_duration_seconds, claimed_at,
                EXTRACT(EPOCH FROM (NOW() - start_time))::int AS elapsed_seconds
         FROM incubators
         WHERE user_id = $1 AND claimed_at IS NULL
         ORDER BY created_at ASC
         LIMIT 1
         FOR UPDATE`,
        [request.user.id]
      );

    if (!incubatorRes.rowCount) {
      throw new HttpError(404, 'No active incubator found.', 'incubator_not_found');
    }

    const incubator = incubatorRes.rows[0];
    if (incubator.claimed_at) {
      throw new HttpError(409, 'This egg has already been hatched.', 'already_claimed');
    }

    const elapsed = Math.max(0, Number(incubator.elapsed_seconds));
    const duration = Number(incubator.hatch_duration_seconds);
    if (!instant && elapsed < duration) {
      throw new HttpError(409, 'This egg is still incubating.', 'not_ready', {
        remainingSeconds: duration - elapsed
      });
    }

    const eggTypeRes = await client.query(
      'SELECT drop_rates FROM egg_types WHERE type = $1',
      [incubator.egg_type]
    );
    const dropRates = eggTypeRes.rows[0]?.drop_rates ?? { common: 100 };
    const chosenPet = await pickRandomPetByDropRates(client, dropRates);

    await client.query(
      'UPDATE incubators SET claimed_at = NOW(), pet_id = $2 WHERE id = $1',
      [incubator.id, chosenPet.id]
    );

    const inventoryRes = await client.query(
      `INSERT INTO user_pets (user_id, pet_id, source, quantity)
       VALUES ($1, $2, 'incubator', 1)
       ON CONFLICT (user_id, pet_id) DO UPDATE
         SET quantity = user_pets.quantity + 1
       RETURNING quantity, acquired_at`,
      [request.user.id, chosenPet.id]
    );

    const [userRes, remainingRes] = await Promise.all([
      client.query('SELECT coins FROM users WHERE id = $1', [request.user.id]),
      client.query(
        `SELECT id, egg_type, start_time, hatch_duration_seconds,
                EXTRACT(EPOCH FROM (NOW() - start_time))::int AS elapsed_seconds
         FROM incubators
         WHERE user_id = $1 AND claimed_at IS NULL
         ORDER BY created_at ASC`,
        [request.user.id]
      )
    ]);

    const quantity = Number(inventoryRes.rows[0].quantity);

    return {
      incubatorId: incubator.id,
      eggType: incubator.egg_type,
      coins: Number(userRes.rows[0]?.coins ?? 0),
      newlyUnlocked: quantity === 1,
      activeIncubators: remainingRes.rows.map(formatIncubator),
      pet: formatCatalogPet({
        ...chosenPet,
        unlocked: true,
        quantity,
        acquired_at: inventoryRes.rows[0].acquired_at
      })
    };
  });

  response.json(result);
}
