package ic2.core.item.tool;

import net.minecraft.world.item.Tiers;

/**
 * Netherite Drill with Netherite Pickaxe base speed, no bonus EU on smithing, and stackable
 * offhand-applied upgrades + Isaac-style combos.
 */
public class ItemDrillNetherite extends ItemUpgradableDrill {
  public ItemDrillNetherite(Properties settings) {
    super(settings, 80, Tiers.NETHERITE, 30000, 100, 2, Tiers.NETHERITE.getSpeed());
  }
}
