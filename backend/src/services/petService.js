export function pickRarityByDropRates(dropRates, availableRarities = null, rng = Math.random) {
  const entries = Object.entries(dropRates ?? {})
    .map(([rarity, weight]) => [rarity, Number(weight)])
    .filter(([rarity, weight]) => {
      if (!Number.isFinite(weight) || weight <= 0) return false;
      if (availableRarities && !availableRarities.includes(rarity)) return false;
      return true;
    });

  if (!entries.length) {
    if (availableRarities && availableRarities.length > 0) {
      return availableRarities[0];
    }
    throw new Error('No eligible rarities configured in drop_rates.');
  }

  const totalWeight = entries.reduce((sum, [, weight]) => sum + weight, 0);
  const roll = Math.max(0, Math.min(0.999999999, rng())) * totalWeight;
  let cursor = 0;

  for (const [rarity, weight] of entries) {
    cursor += weight;
    if (roll < cursor) {
      return rarity;
    }
  }

  return entries[entries.length - 1][0];
}

export async function pickRandomPetByDropRates(client, dropRates, rng = Math.random) {
  const petsResult = await client.query(
    `SELECT id, name, title, species, emoji, rarity, description,
            COALESCE(image_data, image_url) AS image_data, image_url, unlock_cost
     FROM pets
     ORDER BY name`
  );
  if (!petsResult.rowCount) {
    throw new Error('No pets configured in database.');
  }

  const byRarity = new Map();
  for (const pet of petsResult.rows) {
    if (!byRarity.has(pet.rarity)) {
      byRarity.set(pet.rarity, []);
    }
    byRarity.get(pet.rarity).push(pet);
  }

  const chosenRarity = pickRarityByDropRates(dropRates, [...byRarity.keys()], rng);
  const candidates = byRarity.get(chosenRarity);
  const index = Math.floor(Math.max(0, Math.min(0.999999999, rng())) * candidates.length);
  return candidates[index];
}
