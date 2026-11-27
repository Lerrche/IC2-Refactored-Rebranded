package ic2.core.item.tool;

import ic2.api.item.ElectricItem;
import ic2.api.item.IElectricItem;
import ic2.core.ref.Ic2Items;
import ic2.core.util.StackUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Shared helpers for stackable offhand-applied upgrades on electric tools. */
public final class ToolUpgradeHelper {
  private static final String UPGRADES_TAG = "drillUpgrades";

  private ToolUpgradeHelper() {}

  public static boolean isCommonUpgrade(Item item) {
    return item == Ic2Items.OVERCLOCKER_UPGRADE
        || item == Ic2Items.PULLING_UPGRADE
        || item == Ic2Items.ADVANCED_PULLING_UPGRADE
        || item == Ic2Items.ENERGY_STORAGE_UPGRADE
        || item == Ic2Items.TRANSFORMER_UPGRADE
        || item == Ic2Items.RE_BATTERY
        || item == Ic2Items.ADVANCED_RE_BATTERY
        || item == Ic2Items.ENERGY_CRYSTAL
        || item == Ic2Items.LAPOTRON_CRYSTAL;
  }

  public static List<Item> getInstalledUpgrades(ItemStack stack) {
    List<Item> result = new ArrayList<>();
    CompoundTag nbt = StackUtil.getTag(stack);
    if (nbt == null || !nbt.contains(UPGRADES_TAG, Tag.TAG_LIST)) {
      return result;
    }
    ListTag list = nbt.getList(UPGRADES_TAG, Tag.TAG_STRING);
    for (int i = 0; i < list.size(); i++) {
      ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
      if (id != null && BuiltInRegistries.ITEM.containsKey(id)) {
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item != Items.AIR) {
          result.add(item);
        }
      }
    }
    return result;
  }

  public static void setInstalledUpgrades(ItemStack stack, List<Item> upgrades) {
    CompoundTag nbt = StackUtil.getOrCreateNbtData(stack);
    if (upgrades.isEmpty()) {
      nbt.remove(UPGRADES_TAG);
    } else {
      ListTag list = new ListTag();
      for (Item item : upgrades) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        if (id != null) {
          list.add(StringTag.valueOf(id.toString()));
        }
      }
      nbt.put(UPGRADES_TAG, list);
    }
    StackUtil.setTag(stack, nbt);
  }

  public static int countUpgrade(ItemStack stack, Item target) {
    int count = 0;
    for (Item item : getInstalledUpgrades(stack)) {
      if (item == target) {
        count++;
      }
    }
    return count;
  }

  public static double getStorageBonus(ItemStack stack) {
    double total = 0.0;
    for (Item item : getInstalledUpgrades(stack)) {
      if (item == Ic2Items.ENERGY_STORAGE_UPGRADE || item == Ic2Items.RE_BATTERY) {
        total += 10000.0;
      } else if (item == Ic2Items.ADVANCED_RE_BATTERY) {
        total += 100000.0;
      } else if (item == Ic2Items.ENERGY_CRYSTAL) {
        total += 1000000.0;
      } else if (item == Ic2Items.LAPOTRON_CRYSTAL) {
        total += 10000000.0;
      }
    }
    return total;
  }

  public static boolean hasPullingUpgrade(ItemStack stack) {
    return countUpgrade(stack, Ic2Items.PULLING_UPGRADE) > 0
        || countUpgrade(stack, Ic2Items.ADVANCED_PULLING_UPGRADE) > 0;
  }

  public static boolean hasEnergyCrystal(ItemStack stack) {
    return countUpgrade(stack, Ic2Items.ENERGY_CRYSTAL) > 0
        || countUpgrade(stack, Ic2Items.LAPOTRON_CRYSTAL) > 0;
  }

  public static boolean tryApplyOffhandUpgrade(Level world, Player player, ItemStack toolStack) {
    ItemStack offhand = player.getOffhandItem();
    if (!world.isClientSide) {
      List<Item> upgrades = getInstalledUpgrades(toolStack);
      upgrades.add(offhand.getItem());
      setInstalledUpgrades(toolStack, upgrades);

      if (offhand.getItem() instanceof IElectricItem) {
        double stored = ElectricItem.manager.getCharge(offhand);
        if (stored > 0.0) {
          ElectricItem.manager.charge(toolStack, stored, Integer.MAX_VALUE, true, false);
        }
      }

      if (!player.getAbilities().instabuild) {
        offhand.shrink(1);
        if (offhand.isEmpty()) {
          player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        }
      }
      player.containerMenu.broadcastChanges();
      world.playSound(
          null,
          player.getX(),
          player.getY(),
          player.getZ(),
          SoundEvents.EXPERIENCE_ORB_PICKUP,
          SoundSource.PLAYERS,
          0.6F,
          1.2F);
    }
    return true;
  }

  public static boolean tryRemoveLastUpgrade(
      Level world, Player player, ItemStack toolStack, IElectricItem electricItem) {
    List<Item> upgrades = getInstalledUpgrades(toolStack);
    if (upgrades.isEmpty()) {
      return false;
    }
    if (!world.isClientSide) {
      Item removed = upgrades.remove(upgrades.size() - 1);
      setInstalledUpgrades(toolStack, upgrades);

      double newMax = electricItem.getMaxCharge(toolStack);
      double currentCharge = ElectricItem.manager.getCharge(toolStack);
      if (currentCharge > newMax) {
        ElectricItem.manager.discharge(
            toolStack, currentCharge - newMax, Integer.MAX_VALUE, true, false, false);
      }

      ItemStack returned = new ItemStack(removed);
      if (!player.getInventory().add(returned)) {
        player.drop(returned, false);
      }
      player.containerMenu.broadcastChanges();
      world.playSound(
          null,
          player.getX(),
          player.getY(),
          player.getZ(),
          SoundEvents.ITEM_PICKUP,
          SoundSource.PLAYERS,
          0.6F,
          0.8F);
    }
    return true;
  }

  public static void appendUpgradeTooltips(
      ItemStack stack, List<Component> tooltip, List<Component> combos) {
    tooltip.add(
        Component.translatable("ic2.item.netherite_drill.tooltip.apply")
            .withStyle(ChatFormatting.GRAY));
    tooltip.add(
        Component.translatable("ic2.item.netherite_drill.tooltip.remove")
            .withStyle(ChatFormatting.GRAY));

    List<Item> upgrades = getInstalledUpgrades(stack);
    if (!upgrades.isEmpty()) {
      tooltip.add(
          Component.translatable("ic2.item.netherite_drill.tooltip.upgrades")
              .withStyle(ChatFormatting.AQUA));
      for (int i = 0; i < upgrades.size(); i++) {
        String indent = " ".repeat(i + 1);
        Component name = new ItemStack(upgrades.get(i)).getHoverName();
        tooltip.add(
            Component.literal(indent).append(name).withStyle(ChatFormatting.DARK_AQUA));
      }
    }

    if (!combos.isEmpty()) {
      tooltip.add(
          Component.translatable("ic2.item.netherite_drill.tooltip.combos")
              .withStyle(ChatFormatting.GOLD));
      for (Component combo : combos) {
        tooltip.add(
            Component.literal(" \u2726 ").append(combo).withStyle(ChatFormatting.YELLOW));
      }
    }
  }
}
