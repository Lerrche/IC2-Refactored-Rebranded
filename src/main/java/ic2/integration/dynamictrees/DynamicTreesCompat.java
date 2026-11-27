package ic2.integration.dynamictrees;

import ic2.core.IC2;
import ic2.core.util.LogCategory;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.ModList;

/**
 * Optional Dynamic Trees integration. Registers IC2's {@code trees/ic2} TreePack namespace with
 * Dynamic Trees' {@code RegistryHandler.setup("ic2")} when {@code dynamictrees} is loaded.
 */
public final class DynamicTreesCompat {
  private static final String MOD_ID = "dynamictrees";
  private static final String REGISTRY_HANDLER_CLASS =
      "com.ferreusveritas.dynamictrees.api.registry.RegistryHandler";
  private static final ResourceLocation DYNAMIC_RUBBER_BRANCH =
      ResourceLocation.fromNamespaceAndPath(MOD_ID, "rubber_branch");
  private static final ResourceLocation IC2_RUBBER_BRANCH =
      ResourceLocation.fromNamespaceAndPath("ic2", "rubber_branch");
  private static final long RESIN_COOLDOWN_TICKS = 1200L; // 60 seconds per branch block
  private static final Map<ResourceLocation, Map<Long, Long>> tappedBranches = new HashMap<>();

  private DynamicTreesCompat() {}

  public static void init() {
    if (!ModList.get().isLoaded(MOD_ID)) {
      return;
    }

    try {
      Class<?> handlerClass = Class.forName(REGISTRY_HANDLER_CLASS);
      Method setup = handlerClass.getMethod("setup", String.class);
      setup.invoke(null, "ic2");
      IC2.log.info(
          LogCategory.General, "Registered Dynamic Trees TreePack compatibility for IC2.");
    } catch (ReflectiveOperationException e) {
      IC2.log.warn(
          LogCategory.General,
          "Dynamic Trees is loaded, but RegistryHandler.setup(\"ic2\") could not be invoked: {}",
          e.toString());
    }
  }

  public static boolean isDynamicRubberBranch(Block block) {
    if (!ModList.get().isLoaded(MOD_ID)) {
      return false;
    }
    ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
    return DYNAMIC_RUBBER_BRANCH.equals(id) || IC2_RUBBER_BRANCH.equals(id);
  }

  /**
   * Checks and records a per-branch resin extraction cooldown so Dynamic Rubber Trees can be
   * tapped for Sticky Resin without infinite spam on the same block.
   */
  public static boolean tryConsumeResinCooldown(Level world, BlockPos pos) {
    if (world.isClientSide) {
      return true;
    }
    long now = world.getGameTime();
    ResourceLocation dim = world.dimension().location();
    Map<Long, Long> dimMap = tappedBranches.computeIfAbsent(dim, k -> new HashMap<>());
    long packed = pos.asLong();
    Long readyAt = dimMap.get(packed);
    if (readyAt != null && now < readyAt) {
      return false;
    }
    if (dimMap.size() > 256) {
      dimMap.entrySet().removeIf(entry -> now >= entry.getValue());
    }
    dimMap.put(packed, now + RESIN_COOLDOWN_TICKS);
    return true;
  }
}
