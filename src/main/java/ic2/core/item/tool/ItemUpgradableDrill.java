package ic2.core.item.tool;

import ic2.api.item.ElectricItem;
import ic2.api.item.IElectricItem;
import ic2.core.ref.Ic2Items;
import ic2.core.util.StackUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * Base class for drills supporting offhand-applied stackable upgrades and Isaac-style combo
 * synergies.
 */
public abstract class ItemUpgradableDrill extends ItemDrill {
  private static final String UPGRADES_TAG = "drillUpgrades";
  private static boolean dropsListenerRegistered = false;
  private static final ThreadLocal<Boolean> BREAKING_AREA = ThreadLocal.withInitial(() -> false);

  protected ItemUpgradableDrill(
      Properties settings,
      int operationEnergyCost,
      Tier material,
      int maxCharge,
      int transferLimit,
      int tier,
      float miningSpeed) {
    super(settings, operationEnergyCost, material, maxCharge, transferLimit, tier, miningSpeed);
    if (!dropsListenerRegistered) {
      dropsListenerRegistered = true;
      NeoForge.EVENT_BUS.register(DropPullHandler.class);
    }
  }

  public boolean isSupportedUpgrade(Item item) {
    return item == Ic2Items.OVERCLOCKER_UPGRADE
        || item == Ic2Items.PULLING_UPGRADE
        || item == Ic2Items.ADVANCED_PULLING_UPGRADE
        || item == Ic2Items.ENERGY_STORAGE_UPGRADE
        || item == Ic2Items.TRANSFORMER_UPGRADE
        || item == Ic2Items.RE_BATTERY
        || item == Ic2Items.ADVANCED_RE_BATTERY
        || item == Ic2Items.ENERGY_CRYSTAL
        || item == Ic2Items.LAPOTRON_CRYSTAL
        || item == Ic2Items.MINING_LASER;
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

  protected static void setInstalledUpgrades(ItemStack stack, List<Item> upgrades) {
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

  private static double getStorageBonus(Item item) {
    if (item == Ic2Items.ENERGY_STORAGE_UPGRADE || item == Ic2Items.RE_BATTERY) {
      return 10000.0;
    }
    if (item == Ic2Items.ADVANCED_RE_BATTERY) {
      return 100000.0;
    }
    if (item == Ic2Items.ENERGY_CRYSTAL) {
      return 1000000.0;
    }
    if (item == Ic2Items.LAPOTRON_CRYSTAL) {
      return 10000000.0;
    }
    return 0.0;
  }

  public static boolean hasPullingUpgrade(ItemStack stack) {
    return countUpgrade(stack, Ic2Items.PULLING_UPGRADE) > 0
        || countUpgrade(stack, Ic2Items.ADVANCED_PULLING_UPGRADE) > 0;
  }

  public static boolean hasTunnelBoreCombo(ItemStack stack) {
    return countUpgrade(stack, Ic2Items.OVERCLOCKER_UPGRADE) >= 9;
  }

  public static boolean hasThermalCoreCombo(ItemStack stack) {
    return countUpgrade(stack, Ic2Items.OVERCLOCKER_UPGRADE) >= 4
        && (countUpgrade(stack, Ic2Items.ENERGY_CRYSTAL) > 0
            || countUpgrade(stack, Ic2Items.LAPOTRON_CRYSTAL) > 0);
  }

  public static boolean hasVacuumBoreCombo(ItemStack stack) {
    return hasPullingUpgrade(stack) && countUpgrade(stack, Ic2Items.OVERCLOCKER_UPGRADE) >= 3;
  }

  public static boolean hasSupercapacitorCombo(ItemStack stack) {
    return countUpgrade(stack, Ic2Items.TRANSFORMER_UPGRADE) >= 2
        && (countUpgrade(stack, Ic2Items.ENERGY_CRYSTAL) > 0
            || countUpgrade(stack, Ic2Items.LAPOTRON_CRYSTAL) > 0);
  }

  public static boolean hasPhotonBeamCombo(ItemStack stack) {
    return countUpgrade(stack, Ic2Items.MINING_LASER) > 0;
  }

  public static boolean hasPlasmaBoreCombo(ItemStack stack) {
    return hasPhotonBeamCombo(stack) && countUpgrade(stack, Ic2Items.OVERCLOCKER_UPGRADE) >= 4;
  }

  public static boolean hasPrismScatterCombo(ItemStack stack) {
    return hasPhotonBeamCombo(stack)
        && hasPullingUpgrade(stack)
        && countUpgrade(stack, Ic2Items.LAPOTRON_CRYSTAL) > 0;
  }

  @Override
  public double getMaxCharge(ItemStack stack) {
    double total = super.getMaxCharge(stack);
    for (Item item : getInstalledUpgrades(stack)) {
      total += getStorageBonus(item);
    }
    return total;
  }

  @Override
  public int getTier(ItemStack stack) {
    return Math.min(4, super.getTier(stack) + countUpgrade(stack, Ic2Items.TRANSFORMER_UPGRADE));
  }

  @Override
  public double getTransferLimit(ItemStack stack) {
    int transformers = countUpgrade(stack, Ic2Items.TRANSFORMER_UPGRADE);
    return super.getTransferLimit(stack) * Math.pow(4.0, transformers);
  }

  @Override
  public double getOperationEnergyCost(ItemStack stack) {
    int overclockers = countUpgrade(stack, Ic2Items.OVERCLOCKER_UPGRADE);
    double cost = super.getOperationEnergyCost(stack) * Math.pow(1.2, overclockers);
    return hasSupercapacitorCombo(stack) ? cost * 0.75 : cost;
  }

  @Override
  public float getDestroySpeed(ItemStack stack, BlockState state) {
    float base = super.getDestroySpeed(stack, state);
    if (base <= 1.0F) {
      return base;
    }
    int overclockers = countUpgrade(stack, Ic2Items.OVERCLOCKER_UPGRADE);
    float speed = overclockers > 0 ? base * (float) Math.pow(1.35, overclockers) : base;
    if (hasVacuumBoreCombo(stack)) {
      speed *= 1.15F;
    }
    if (hasPlasmaBoreCombo(stack)) {
      speed *= 1.25F;
    }
    return speed;
  }

  @Override
  public boolean mineBlock(
      ItemStack stack, Level world, BlockState state, BlockPos pos, LivingEntity user) {
    boolean result = super.mineBlock(stack, world, state, pos, user);
    if (!world.isClientSide
        && user instanceof ServerPlayer player
        && !BREAKING_AREA.get()
        && hasTunnelBoreCombo(stack)
        && !player.isShiftKeyDown()
        && state.getDestroySpeed(world, pos) != 0.0F) {
      HitResult hit = player.pick(player.blockInteractionRange(), 0.0F, false);
      Direction face =
          hit instanceof BlockHitResult bhr ? bhr.getDirection() : player.getDirection();
      Direction.Axis axis = face.getAxis();
      double cost = this.getOperationEnergyCost(stack);

      BREAKING_AREA.set(true);
      try {
        for (int a = -1; a <= 1; a++) {
          for (int b = -1; b <= 1; b++) {
            if (a == 0 && b == 0) {
              continue;
            }
            BlockPos targetPos =
                switch (axis) {
                  case Y -> pos.offset(a, 0, b);
                  case X -> pos.offset(0, a, b);
                  case Z -> pos.offset(a, b, 0);
                };
            BlockState targetState = world.getBlockState(targetPos);
            if (targetState.isAir()
                || targetState.getDestroySpeed(world, targetPos) < 0.0F
                || !this.isCorrectToolForDrops(stack, targetState)) {
              continue;
            }
            if (!ElectricItem.manager.canUse(stack, cost)) {
              break;
            }
            player.gameMode.destroyBlock(targetPos);
          }
        }
      } finally {
        BREAKING_AREA.set(false);
      }
    }
    return result;
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {
    Player player = context.getPlayer();
    if (player != null
        && context.getHand() == InteractionHand.MAIN_HAND
        && !player.isShiftKeyDown()
        && this.isSupportedUpgrade(player.getOffhandItem().getItem())) {
      if (this.tryApplyOffhandUpgrade(context.getLevel(), player, context.getItemInHand())) {
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
      }
    }
    return super.useOn(context);
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
    ItemStack mainStack = player.getItemInHand(hand);
    if (hand == InteractionHand.MAIN_HAND) {
      if (player.isShiftKeyDown()) {
        if (this.tryRemoveLastUpgrade(world, player, mainStack)) {
          return InteractionResultHolder.sidedSuccess(mainStack, world.isClientSide);
        }
      } else if (this.isSupportedUpgrade(player.getOffhandItem().getItem())) {
        if (this.tryApplyOffhandUpgrade(world, player, mainStack)) {
          return InteractionResultHolder.sidedSuccess(mainStack, world.isClientSide);
        }
      } else if (hasPhotonBeamCombo(mainStack)) {
        if (this.tryFireLaserCombo(world, player, mainStack)) {
          return InteractionResultHolder.sidedSuccess(mainStack, world.isClientSide);
        }
      }
    }
    return super.use(world, player, hand);
  }

  protected boolean tryFireLaserCombo(Level world, Player player, ItemStack drillStack) {
    if (!(Ic2Items.MINING_LASER instanceof ItemToolMiningLaser laser)) {
      return false;
    }
    double cost = hasPrismScatterCombo(drillStack) ? 3000.0 : 1250.0;
    if (!ElectricItem.manager.canUse(drillStack, cost)) {
      return false;
    }
    if (!world.isClientSide) {
      if (!this.consumeEnergy(drillStack, cost, player)) {
        return false;
      }
      boolean smelt = hasPlasmaBoreCombo(drillStack);
      float power = smelt ? 16.0F : 8.0F;
      if (hasPrismScatterCombo(drillStack)) {
        var look = ic2.core.util.Util.getLook(player);
        var right = look.copy().cross(ic2.core.util.Vector3.UP);
        if (right.lengthSquared() < 1.0E-4) {
          double angle = Math.toRadians(player.getYRot()) - (Math.PI / 2);
          right.set(Math.sin(angle), 0.0, -Math.cos(angle));
        } else {
          right.normalize();
        }
        var up = right.copy().cross(look).normalize();
        look.scale(10.0);
        for (int r = -1; r <= 1; r++) {
          for (int u = -1; u <= 1; u++) {
            var dir = look.copy().addScaled(right, r).addScaled(up, u).normalize();
            laser.shootLaser(
                world,
                dir,
                player,
                Float.POSITIVE_INFINITY,
                power,
                Integer.MAX_VALUE,
                false,
                smelt);
          }
        }
      } else {
        laser.shootLaser(
            world, player, Float.POSITIVE_INFINITY, power, Integer.MAX_VALUE, false, smelt);
      }
      world.playSound(
          null,
          player.getX(),
          player.getY(),
          player.getZ(),
          ic2.core.ref.Ic2SoundEvents.ITEM_LASER_SHOOT,
          SoundSource.PLAYERS,
          0.9F,
          1.1F);
    }
    return true;
  }

  protected boolean tryApplyOffhandUpgrade(Level world, Player player, ItemStack drillStack) {
    ItemStack offhand = player.getOffhandItem();
    if (!this.isSupportedUpgrade(offhand.getItem())) {
      return false;
    }
    if (!world.isClientSide) {
      List<Item> upgrades = getInstalledUpgrades(drillStack);
      upgrades.add(offhand.getItem());
      setInstalledUpgrades(drillStack, upgrades);

      if (offhand.getItem() instanceof IElectricItem) {
        double stored = ElectricItem.manager.getCharge(offhand);
        if (stored > 0.0) {
          ElectricItem.manager.charge(drillStack, stored, Integer.MAX_VALUE, true, false);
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

  protected boolean tryRemoveLastUpgrade(Level world, Player player, ItemStack drillStack) {
    List<Item> upgrades = getInstalledUpgrades(drillStack);
    if (upgrades.isEmpty()) {
      return false;
    }
    if (!world.isClientSide) {
      Item removed = upgrades.remove(upgrades.size() - 1);
      setInstalledUpgrades(drillStack, upgrades);

      double newMax = this.getMaxCharge(drillStack);
      double currentCharge = ElectricItem.manager.getCharge(drillStack);
      if (currentCharge > newMax) {
        ElectricItem.manager.discharge(
            drillStack, currentCharge - newMax, Integer.MAX_VALUE, true, false, false);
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

  @Override
  public void appendHoverText(
      ItemStack stack, Item.TooltipContext world, List<Component> tooltip, TooltipFlag context) {
    super.appendHoverText(stack, world, tooltip, context);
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
        tooltip.add(Component.literal(indent).append(name).withStyle(ChatFormatting.DARK_AQUA));
      }
    }

    List<Component> combos = new ArrayList<>();
    if (hasTunnelBoreCombo(stack)) {
      combos.add(Component.translatable("ic2.item.netherite_drill.combo.tunnel_bore"));
    }
    if (hasThermalCoreCombo(stack)) {
      combos.add(Component.translatable("ic2.item.netherite_drill.combo.thermal_core"));
    }
    if (hasVacuumBoreCombo(stack)) {
      combos.add(Component.translatable("ic2.item.netherite_drill.combo.vacuum_bore"));
    }
    if (hasSupercapacitorCombo(stack)) {
      combos.add(Component.translatable("ic2.item.netherite_drill.combo.supercapacitor"));
    }
    if (hasPhotonBeamCombo(stack)) {
      combos.add(Component.translatable("ic2.item.netherite_drill.combo.photon_beam"));
    }
    if (hasPlasmaBoreCombo(stack)) {
      combos.add(Component.translatable("ic2.item.netherite_drill.combo.plasma_bore"));
    }
    if (hasPrismScatterCombo(stack)) {
      combos.add(Component.translatable("ic2.item.netherite_drill.combo.prism_scatter"));
    }
    if (!combos.isEmpty()) {
      tooltip.add(
          Component.translatable("ic2.item.netherite_drill.tooltip.combos")
              .withStyle(ChatFormatting.GOLD));
      for (Component combo : combos) {
        tooltip.add(Component.literal(" \u2726 ").append(combo).withStyle(ChatFormatting.YELLOW));
      }
    }
  }

  public static final class DropPullHandler {
    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
      if (!(event.getBreaker() instanceof Player player)) {
        return;
      }
      ItemStack tool = event.getTool();
      if (!(tool.getItem() instanceof ItemUpgradableDrill)) {
        return;
      }

      boolean thermal = hasThermalCoreCombo(tool);
      boolean pull = hasPullingUpgrade(tool);
      if (!thermal && !pull) {
        return;
      }

      var level = event.getLevel();
      var recipeManager = level.getRecipeManager();
      var it = event.getDrops().iterator();
      while (it.hasNext()) {
        ItemEntity drop = it.next();
        ItemStack dropStack = drop.getItem();
        if (dropStack.isEmpty()) {
          continue;
        }
        if (thermal) {
          var smeltOpt =
              recipeManager.getRecipeFor(
                  RecipeType.SMELTING, new SingleRecipeInput(dropStack), level);
          if (smeltOpt.isPresent()) {
            ItemStack smelted =
                smeltOpt
                    .get()
                    .value()
                    .assemble(new SingleRecipeInput(dropStack), level.registryAccess());
            if (!smelted.isEmpty()) {
              smelted.setCount(smelted.getCount() * dropStack.getCount());
              drop.setItem(smelted);
              dropStack = drop.getItem();
            }
          }
        }
        if (pull && player.getInventory().add(dropStack)) {
          if (dropStack.isEmpty()) {
            it.remove();
          }
        }
      }
    }
  }
}
