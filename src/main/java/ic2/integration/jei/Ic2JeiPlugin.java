package ic2.integration.jei;

import ic2.api.item.IElectricItem;
import ic2.api.recipe.IElectrolyzerRecipeManager;
import ic2.api.recipe.IRecipeInput;
import ic2.api.recipe.Recipes;
import ic2.api.util.FluidContainerOutputMode;
import ic2.core.ContainerBase;
import ic2.core.IC2;
import ic2.core.block.machine.container.ContainerBatchCrafter;
import ic2.core.block.machine.container.ContainerCanner;
import ic2.core.block.machine.container.ContainerIndustrialWorkbench;
import ic2.core.block.machine.container.ContainerMetalFormer;
import ic2.core.block.machine.tileentity.TileEntityCanner;
import ic2.core.block.machine.tileentity.TileEntityElectrolyzer;
import ic2.core.block.tileentity.TileEntityInventory;
import ic2.core.fluid.FluidHandler;
import ic2.core.fluid.Ic2FluidStack;
import ic2.core.gui.RecipeButton;
import ic2.core.gui.dynamic.DynamicContainer;
import ic2.core.item.armor.jetpack.JetpackAttachmentRecipe;
import ic2.core.recipe.AdvRecipe;
import ic2.core.recipe.v2.RecipeHolder;
import ic2.core.ref.Ic2Blocks;
import ic2.core.ref.Ic2Fluids;
import ic2.core.ref.Ic2ItemTags;
import ic2.core.ref.Ic2Items;
import ic2.core.ref.Ic2RecipeTypes;
import ic2.core.ref.Ic2ScreenHandlers;
import ic2.core.util.LiquidUtil;
import ic2.core.util.StackUtil;
import ic2.integration.jei.recipe.machine.BoozeBarrelCategory;
import ic2.integration.jei.recipe.machine.BoozeBarrelRecipeWrapper;
import ic2.integration.jei.recipe.machine.CannerBottleCategory;
import ic2.integration.jei.recipe.machine.CannerBottleLiquidCategory;
import ic2.integration.jei.recipe.machine.CannerBottleLiquidRecipeWrapper;
import ic2.integration.jei.recipe.machine.CannerBottleRecipeWrapper;
import ic2.integration.jei.recipe.machine.CannerEmptyLiquidCategory;
import ic2.integration.jei.recipe.machine.CannerEmptyLiquidRecipeWrapper;
import ic2.integration.jei.recipe.machine.CannerEnrichCategory;
import ic2.integration.jei.recipe.machine.CannerEnrichRecipeWrapper;
import ic2.integration.jei.recipe.machine.CropBreedingCategory;
import ic2.integration.jei.recipe.machine.DynamicCategory;
import ic2.integration.jei.recipe.machine.ElectrolyzerCategory;
import ic2.integration.jei.recipe.machine.ElectrolyzerRecipeWrapper;
import ic2.integration.jei.recipe.machine.IORecipeWrapper;
import ic2.integration.jei.recipe.machine.MatterFabricatorCategory;
import ic2.integration.jei.recipe.machine.MatterFabricatorRecipeWrapper;
import ic2.integration.jei.recipe.machine.MetalFormerCategory;
import ic2.integration.jeirei.CropBreedingHelper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.transfer.IRecipeTransferInfo;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.runtime.IRecipesGui;
import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@JeiPlugin
public class Ic2JeiPlugin implements IModPlugin {
  private final RecipeType<CropBreedingHelper.BreedingRecipe> CROP_BREEDING =
      RecipeType.create("ic2", "crop_breeding", CropBreedingHelper.BreedingRecipe.class);
  private final RecipeType<IORecipeWrapper> BLAST_FURNACE =
      RecipeType.create("ic2", "blast_furnace", IORecipeWrapper.class);
  private final RecipeType<IORecipeWrapper> BLOCK_CUTTER =
      RecipeType.create("ic2", "block_cutter", IORecipeWrapper.class);
  private final RecipeType<IORecipeWrapper> CENTRIFUGE =
      RecipeType.create("ic2", "centrifuge", IORecipeWrapper.class);
  private final RecipeType<IORecipeWrapper> COMPRESSOR =
      RecipeType.create("ic2", "compressor", IORecipeWrapper.class);
  private final RecipeType<IORecipeWrapper> EXTRACTOR =
      RecipeType.create("ic2", "extractor", IORecipeWrapper.class);
  private final RecipeType<IORecipeWrapper> MACERATOR =
      RecipeType.create("ic2", "macerator", IORecipeWrapper.class);
  private final RecipeType<IORecipeWrapper> METAL_FORMER_EXTRUDING =
      RecipeType.create("ic2", "metal_former_extruding", IORecipeWrapper.class);
  private final RecipeType<IORecipeWrapper> METAL_FORMER_ROLLING =
      RecipeType.create("ic2", "metal_former_rolling", IORecipeWrapper.class);
  private final RecipeType<IORecipeWrapper> METAL_FORMER_CUTTING =
      RecipeType.create("ic2", "metal_former_cutting", IORecipeWrapper.class);
  private final RecipeType<IORecipeWrapper> ORE_WASHER =
      RecipeType.create("ic2", "ore_washer", IORecipeWrapper.class);
  private final RecipeType<CannerBottleRecipeWrapper> CANNER_BOTTLE =
      RecipeType.create("ic2", "canner_bottle", CannerBottleRecipeWrapper.class);
  private final RecipeType<CannerEnrichRecipeWrapper> CANNER_ENRICH =
      RecipeType.create("ic2", "canner_enrich", CannerEnrichRecipeWrapper.class);
  private final RecipeType<CannerBottleLiquidRecipeWrapper> CANNER_BOTTLE_LIQUID =
      RecipeType.create("ic2", "canner_bottle_liquid", CannerBottleLiquidRecipeWrapper.class);
  private final RecipeType<CannerEmptyLiquidRecipeWrapper> CANNER_EMPTY_LIQUID =
      RecipeType.create("ic2", "canner_empty_liquid", CannerEmptyLiquidRecipeWrapper.class);
  private final RecipeType<BoozeBarrelRecipeWrapper> BOOZE_BARREL =
      RecipeType.create("ic2", "barrel_fermenting", BoozeBarrelRecipeWrapper.class);
  private final RecipeType<MatterFabricatorRecipeWrapper> MATTER_FABRICATOR =
      RecipeType.create("ic2", "matter_fabricator", MatterFabricatorRecipeWrapper.class);
  private final RecipeType<ElectrolyzerRecipeWrapper> ELECTROLYZER =
      RecipeType.create("ic2", "electrolyzer", ElectrolyzerRecipeWrapper.class);

  private static void generateCannerFluidContainerRecipes(
      List<CannerEmptyLiquidRecipeWrapper> emptyLiquidRecipes,
      List<CannerBottleLiquidRecipeWrapper> bottleLiquidRecipes,
      Map<String, CannerBottleLiquidRecipeWrapper> bottleLiquidDedup) {
    for (Item item : BuiltInRegistries.ITEM) {
      try {
        ItemStack stack = new ItemStack(item);
        if (!LiquidUtil.isDrainableFluidContainer(stack)) {
          continue;
        }

        ItemStack filledStack = stack.copy();
        LiquidUtil.FluidOperationResult result =
            LiquidUtil.drainContainer(
                filledStack, null, Integer.MAX_VALUE, FluidContainerOutputMode.EmptyFullToOutput);
        if (result == null) {
          continue;
        }

        List<ItemStack> drainedContainers = new ArrayList<>();
        if (!StackUtil.isEmpty(result.inPlaceOutput)) {
          drainedContainers.add(result.inPlaceOutput.copy());
        }
        if (result.extraOutput != null && !StackUtil.isEmpty(result.extraOutput)) {
          drainedContainers.add(result.extraOutput.copy());
        }

        Ic2FluidStack fluid = result.fluidChange;
        if (fluid == null || fluid.isEmpty()) {
          continue;
        }

        emptyLiquidRecipes.add(
            new CannerEmptyLiquidRecipeWrapper(stack.copy(), drainedContainers, fluid.copy()));

        for (ItemStack drainedContainer : drainedContainers) {
          String dedupKey =
              BuiltInRegistries.ITEM.getKey(drainedContainer.getItem())
                  + "|"
                  + BuiltInRegistries.FLUID.getKey(fluid.getFluid());
          if (!bottleLiquidDedup.containsKey(dedupKey)) {
            List<ItemStack> emptyInputs = List.of(drainedContainer.copy());
            CannerBottleLiquidRecipeWrapper wrapper =
                new CannerBottleLiquidRecipeWrapper(emptyInputs, fluid.copy(), stack.copy());
            bottleLiquidRecipes.add(wrapper);
            bottleLiquidDedup.put(dedupKey, wrapper);
          }
        }
      } catch (Exception ignored) {
        // Ignore third-party fluid container items that throw on simulated drain.
      }
    }

    // CF Backpack is empty by default, so register its Construction Foam filling recipe explicitly.
    try {
      ItemStack emptyCfPack = new ItemStack(Ic2Items.CF_PACK);
      ItemStack filledCfPack = emptyCfPack.copy();
      int filledMb =
          FluidHandler.fillMb(
              filledCfPack,
              Ic2FluidStack.create(Ic2Fluids.CONSTRUCTION_FOAM.still(), Integer.MAX_VALUE),
              false,
              null);
      if (filledMb > 0) {
        Ic2FluidStack cfFluid = Ic2FluidStack.create(Ic2Fluids.CONSTRUCTION_FOAM.still(), filledMb);
        String dedupKey =
            BuiltInRegistries.ITEM.getKey(Ic2Items.CF_PACK)
                + "|"
                + BuiltInRegistries.FLUID.getKey(Ic2Fluids.CONSTRUCTION_FOAM.still());
        if (!bottleLiquidDedup.containsKey(dedupKey)) {
          CannerBottleLiquidRecipeWrapper wrapper =
              new CannerBottleLiquidRecipeWrapper(List.of(emptyCfPack), cfFluid, filledCfPack);
          bottleLiquidRecipes.add(wrapper);
          bottleLiquidDedup.put(dedupKey, wrapper);
        }
      }
    } catch (Exception ignored) {
    }
  }

  public @NotNull ResourceLocation getPluginUid() {
    return IC2.getIdentifier("plugin");
  }

  public void registerCategories(IRecipeCategoryRegistration registration) {
    IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
    registration.addRecipeCategories(
        new DynamicCategory(Ic2Blocks.BLAST_FURNACE, this.BLAST_FURNACE, guiHelper));
    registration.addRecipeCategories(
        new DynamicCategory(Ic2Blocks.BLOCK_CUTTER, this.BLOCK_CUTTER, guiHelper));
    registration.addRecipeCategories(
        new DynamicCategory(Ic2Blocks.CENTRIFUGE, this.CENTRIFUGE, guiHelper));
    registration.addRecipeCategories(
        new DynamicCategory(Ic2Blocks.COMPRESSOR, this.COMPRESSOR, guiHelper));
    registration.addRecipeCategories(
        new DynamicCategory(Ic2Blocks.EXTRACTOR, this.EXTRACTOR, guiHelper));
    registration.addRecipeCategories(
        new DynamicCategory(Ic2Blocks.MACERATOR, this.MACERATOR, guiHelper));
    registration.addRecipeCategories(
        new MetalFormerCategory(this.METAL_FORMER_EXTRUDING, 0, guiHelper));
    registration.addRecipeCategories(
        new MetalFormerCategory(this.METAL_FORMER_ROLLING, 1, guiHelper));
    registration.addRecipeCategories(
        new MetalFormerCategory(this.METAL_FORMER_CUTTING, 2, guiHelper));
    registration.addRecipeCategories(
        new DynamicCategory(Ic2Blocks.ORE_WASHING_PLANT, this.ORE_WASHER, guiHelper));
    registration.addRecipeCategories(new CannerBottleCategory(this.CANNER_BOTTLE, guiHelper));
    registration.addRecipeCategories(new CannerEnrichCategory(this.CANNER_ENRICH, guiHelper));
    registration.addRecipeCategories(
        new CannerBottleLiquidCategory(this.CANNER_BOTTLE_LIQUID, guiHelper));
    registration.addRecipeCategories(
        new CannerEmptyLiquidCategory(this.CANNER_EMPTY_LIQUID, guiHelper));
    registration.addRecipeCategories(new BoozeBarrelCategory(this.BOOZE_BARREL, guiHelper));
    registration.addRecipeCategories(
        new MatterFabricatorCategory(this.MATTER_FABRICATOR, guiHelper));
    registration.addRecipeCategories(new ElectrolyzerCategory(this.ELECTROLYZER, guiHelper));
    registration.addRecipeCategories(new CropBreedingCategory(this.CROP_BREEDING, guiHelper));
  }

  @Override
  public void registerVanillaCategoryExtensions(
      IVanillaCategoryExtensionRegistration registration) {
    var craftingCategory = registration.getCraftingCategory();
    craftingCategory.addExtension(
        JetpackAttachmentRecipe.class,
        new JetpackAttachmentCategoryExtension(
            registration.getJeiHelpers().getIngredientManager()));
    craftingCategory.addExtension(AdvRecipe.class, new AdvRecipeCategoryExtension());
  }

  @Override
  public void registerItemSubtypes(ISubtypeRegistration registration) {
    ISubtypeInterpreter<ItemStack> electricInterpreter =
        new ISubtypeInterpreter<>() {
          @Override
          public @Nullable Object getSubtypeData(ItemStack ingredient, UidContext context) {
            return null;
          }

          @Override
          public String getLegacyStringSubtypeInfo(ItemStack ingredient, UidContext context) {
            return "";
          }
        };

    for (Item item : BuiltInRegistries.ITEM) {
      if (item instanceof IElectricItem) {
        registration.registerSubtypeInterpreter(item, electricInterpreter);
      }
    }

    registration.registerSubtypeInterpreter(
        Ic2Items.CROP_SEED_BACK,
        new ISubtypeInterpreter<>() {
          @Override
          public @Nullable Object getSubtypeData(ItemStack ingredient, UidContext context) {
            var crop = ic2.api.crops.Crops.instance.getCropCard(ingredient);
            return crop != null ? crop.getOwner() + ":" + crop.getId() : null;
          }

          @Override
          public String getLegacyStringSubtypeInfo(ItemStack ingredient, UidContext context) {
            var crop = ic2.api.crops.Crops.instance.getCropCard(ingredient);
            return crop != null ? crop.getOwner() + ":" + crop.getId() : "";
          }
        });
  }

  public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
    registration.addRecipeCatalyst(new ItemStack(Ic2Blocks.BLAST_FURNACE), this.BLAST_FURNACE);
    registration.addRecipeCatalyst(new ItemStack(Ic2Blocks.BLOCK_CUTTER), this.BLOCK_CUTTER);
    registration.addRecipeCatalyst(new ItemStack(Ic2Blocks.CENTRIFUGE), this.CENTRIFUGE);
    registration.addRecipeCatalyst(new ItemStack(Ic2Blocks.COMPRESSOR), this.COMPRESSOR);
    registration.addRecipeCatalyst(new ItemStack(Ic2Blocks.EXTRACTOR), this.EXTRACTOR);
    registration.addRecipeCatalyst(new ItemStack(Ic2Blocks.MACERATOR), this.MACERATOR);
    registration.addRecipeCatalyst(
        new ItemStack(Ic2Blocks.METAL_FORMER),
        this.METAL_FORMER_CUTTING,
        this.METAL_FORMER_EXTRUDING,
        this.METAL_FORMER_ROLLING);
    registration.addRecipeCatalyst(new ItemStack(Ic2Blocks.ORE_WASHING_PLANT), this.ORE_WASHER);
    registration.addRecipeCatalyst(new ItemStack(Ic2Blocks.SOLID_CANNER), this.CANNER_BOTTLE);
    registration.addRecipeCatalyst(
        new ItemStack(Ic2Blocks.CANNER),
        this.CANNER_BOTTLE,
        this.CANNER_ENRICH,
        this.CANNER_BOTTLE_LIQUID,
        this.CANNER_EMPTY_LIQUID);
    registration.addRecipeCatalyst(
        new ItemStack(Ic2Blocks.INDUSTRIAL_WORKBENCH), RecipeTypes.CRAFTING);
    registration.addRecipeCatalyst(new ItemStack(Ic2Blocks.BATCH_CRAFTER), RecipeTypes.CRAFTING);

    registration.addRecipeCatalyst(
        new ItemStack(Ic2Blocks.IRON_FURNACE), RecipeTypes.SMELTING, RecipeTypes.FUELING);
    registration.addRecipeCatalyst(new ItemStack(Ic2Blocks.ELECTRIC_FURNACE), RecipeTypes.SMELTING);
    registration.addRecipeCatalyst(
        new ItemStack(Ic2Blocks.INDUCTION_FURNACE), RecipeTypes.SMELTING);
    registration.addRecipeCatalyst(new ItemStack(Ic2Blocks.BARREL), this.BOOZE_BARREL);
    registration.addRecipeCatalyst(
        new ItemStack(Ic2Blocks.MATTER_GENERATOR), this.MATTER_FABRICATOR);
    registration.addRecipeCatalyst(new ItemStack(Ic2Blocks.ELECTROLYZER), this.ELECTROLYZER);
    registration.addRecipeCatalyst(new ItemStack(Ic2Items.CROP_STICK), this.CROP_BREEDING);
  }

  @Override
  public void onRuntimeAvailable(@NotNull IJeiRuntime jeiRuntime) {
    IRecipesGui recipesGui = jeiRuntime.getRecipesGui();
    Map<String, RecipeType<?>> aliases = this.createRecipeButtonAliases();

    RecipeButton.jeiRecipeListOpener =
        categories ->
            button -> {
              if (categories == null || categories.length == 0) {
                return;
              }

              Set<RecipeType<?>> types = new LinkedHashSet<>();
              for (String key : categories) {
                RecipeType<?> type = resolveRecipeButtonKey(key, aliases);
                if (type != null) {
                  types.add(type);
                }
              }

              if (!types.isEmpty()) {
                recipesGui.showTypes(List.copyOf(types));
              }
            };
  }

  @Override
  public void onRuntimeUnavailable() {
    RecipeButton.jeiRecipeListOpener = null;
  }

  private Map<String, RecipeType<?>> createRecipeButtonAliases() {
    Map<String, RecipeType<?>> aliases = new HashMap<>();

    aliases.put("macerator", this.MACERATOR);
    aliases.put("compressor", this.COMPRESSOR);
    aliases.put("extractor", this.EXTRACTOR);
    aliases.put("centrifuge", this.CENTRIFUGE);
    aliases.put("blast_furnace", this.BLAST_FURNACE);
    aliases.put("block_cutter", this.BLOCK_CUTTER);
    aliases.put("ore_washing_plant", this.ORE_WASHER);
    aliases.put("ore_washer", this.ORE_WASHER);
    aliases.put("solid_canner", this.CANNER_BOTTLE);

    aliases.put("metal_former0", this.METAL_FORMER_EXTRUDING);
    aliases.put("metal_former1", this.METAL_FORMER_ROLLING);
    aliases.put("metal_former2", this.METAL_FORMER_CUTTING);
    aliases.put("metal_former_extruding", this.METAL_FORMER_EXTRUDING);
    aliases.put("metal_former_rolling", this.METAL_FORMER_ROLLING);
    aliases.put("metal_former_cutting", this.METAL_FORMER_CUTTING);

    aliases.put("canner_BottleSolid", this.CANNER_BOTTLE);
    aliases.put("canner_EmptyLiquid", this.CANNER_EMPTY_LIQUID);
    aliases.put("canner_BottleLiquid", this.CANNER_BOTTLE_LIQUID);
    aliases.put("canner_EnrichLiquid", this.CANNER_ENRICH);
    aliases.put("canner_bottle", this.CANNER_BOTTLE);
    aliases.put("canner_empty_liquid", this.CANNER_EMPTY_LIQUID);
    aliases.put("canner_bottle_liquid", this.CANNER_BOTTLE_LIQUID);
    aliases.put("canner_enrich", this.CANNER_ENRICH);
    aliases.put("electrolyzer", this.ELECTROLYZER);
    aliases.put("matter_fabricator", this.MATTER_FABRICATOR);

    aliases.put("minecraft.smelting", RecipeTypes.SMELTING);
    aliases.put("minecraft.fuel", RecipeTypes.FUELING);
    aliases.put("minecraft:smelting", RecipeTypes.SMELTING);
    aliases.put("minecraft:furnace", RecipeTypes.SMELTING);
    aliases.put("minecraft:fuel", RecipeTypes.FUELING);
    aliases.put("smelting", RecipeTypes.SMELTING);
    aliases.put("fuel", RecipeTypes.FUELING);

    putUidAliases(aliases, this.MACERATOR);
    putUidAliases(aliases, this.COMPRESSOR);
    putUidAliases(aliases, this.EXTRACTOR);
    putUidAliases(aliases, this.CENTRIFUGE);
    putUidAliases(aliases, this.BLAST_FURNACE);
    putUidAliases(aliases, this.BLOCK_CUTTER);
    putUidAliases(aliases, this.ORE_WASHER);
    putUidAliases(aliases, this.METAL_FORMER_EXTRUDING);
    putUidAliases(aliases, this.METAL_FORMER_ROLLING);
    putUidAliases(aliases, this.METAL_FORMER_CUTTING);
    putUidAliases(aliases, this.CANNER_BOTTLE);
    putUidAliases(aliases, this.CANNER_ENRICH);
    putUidAliases(aliases, this.CANNER_BOTTLE_LIQUID);
    putUidAliases(aliases, this.CANNER_EMPTY_LIQUID);
    putUidAliases(aliases, this.ELECTROLYZER);
    putUidAliases(aliases, this.MATTER_FABRICATOR);

    return aliases;
  }

  private static void putUidAliases(Map<String, RecipeType<?>> aliases, RecipeType<?> type) {
    ResourceLocation uid = type.getUid();
    aliases.put(uid.toString(), type);
    aliases.put(uid.getPath(), type);
  }

  @Nullable private static RecipeType<?> resolveRecipeButtonKey(
      String key, Map<String, RecipeType<?>> aliases) {
    if (key == null || key.isEmpty()) {
      return null;
    }

    RecipeType<?> direct = aliases.get(key);
    if (direct != null) {
      return direct;
    }

    String normalized = key.indexOf('.') >= 0 && key.indexOf(':') < 0 ? key.replace('.', ':') : key;
    direct = aliases.get(normalized);
    if (direct != null) {
      return direct;
    }

    if (normalized.indexOf(':') >= 0) {
      ResourceLocation id = ResourceLocation.tryParse(normalized);
      if (id != null) {
        direct = aliases.get(id.toString());
        if (direct != null) {
          return direct;
        }
        return aliases.get(id.getPath());
      }
    }

    return aliases.get("ic2:" + key);
  }

  public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
    // Industrial workbench: 3x3 grid + 2x9 buffer + forge-hammer / wire-cutter dedicated rows.
    registration.addRecipeTransferHandler(new IndustrialWorkbenchTransferInfo());
    // Batch crafter: recipe slots are inputs only (JEI maps by index to recipe INPUT views).
    registration.addRecipeTransferHandler(
        new CraftingTransferInfo<>(
            ContainerBatchCrafter.class, Ic2ScreenHandlers.BATCH_CRAFTER, 37, 45, 0, 36));

    registration.addRecipeTransferHandler(
        new IOTransferInfo<>(
            ContainerMetalFormer.class,
            Ic2ScreenHandlers.METAL_FORMER,
            this.METAL_FORMER_EXTRUDING,
            Ic2Blocks.METAL_FORMER,
            List.of(37),
            0,
            36));
    registration.addRecipeTransferHandler(
        new IOTransferInfo<>(
            ContainerMetalFormer.class,
            Ic2ScreenHandlers.METAL_FORMER,
            this.METAL_FORMER_ROLLING,
            Ic2Blocks.METAL_FORMER,
            List.of(37),
            0,
            36));
    registration.addRecipeTransferHandler(
        new IOTransferInfo<>(
            ContainerMetalFormer.class,
            Ic2ScreenHandlers.METAL_FORMER,
            this.METAL_FORMER_CUTTING,
            Ic2Blocks.METAL_FORMER,
            List.of(37),
            0,
            36));

    registration.addRecipeTransferHandler(
        new IOTransferInfo<>(
            DynamicContainer.class,
            Ic2ScreenHandlers.DYNAMIC_BE,
            this.MACERATOR,
            Ic2Blocks.MACERATOR,
            List.of(0),
            7,
            36));
    registration.addRecipeTransferHandler(
        new IOTransferInfo<>(
            DynamicContainer.class,
            Ic2ScreenHandlers.DYNAMIC_BE,
            this.COMPRESSOR,
            Ic2Blocks.COMPRESSOR,
            List.of(0),
            7,
            36));
    registration.addRecipeTransferHandler(
        new IOTransferInfo<>(
            DynamicContainer.class,
            Ic2ScreenHandlers.DYNAMIC_BE,
            this.EXTRACTOR,
            Ic2Blocks.EXTRACTOR,
            List.of(0),
            7,
            36));
    registration.addRecipeTransferHandler(
        new IOTransferInfo<>(
            DynamicContainer.class,
            Ic2ScreenHandlers.DYNAMIC_BE,
            this.CENTRIFUGE,
            Ic2Blocks.CENTRIFUGE,
            List.of(0),
            9,
            36));
    registration.addRecipeTransferHandler(
        new IOTransferInfo<>(
            DynamicContainer.class,
            Ic2ScreenHandlers.DYNAMIC_BE,
            this.BLOCK_CUTTER,
            Ic2Blocks.BLOCK_CUTTER,
            List.of(0),
            8,
            36));
    registration.addRecipeTransferHandler(
        new IOTransferInfo<>(
            DynamicContainer.class,
            Ic2ScreenHandlers.DYNAMIC_BE,
            this.BLAST_FURNACE,
            Ic2Blocks.BLAST_FURNACE,
            List.of(0),
            7,
            36));
    registration.addRecipeTransferHandler(
        new IOTransferInfo<>(
            DynamicContainer.class,
            Ic2ScreenHandlers.DYNAMIC_BE,
            this.ORE_WASHER,
            Ic2Blocks.ORE_WASHING_PLANT,
            List.of(0),
            11,
            36));

    registration.addRecipeTransferHandler(
        new IOTransferInfo<>(
            ContainerCanner.class,
            Ic2ScreenHandlers.CANNER,
            this.CANNER_BOTTLE,
            null,
            List.of(37, 43),
            0,
            36));

    IRecipeTransferHandlerHelper transferHelper = registration.getTransferHelper();
    registration.addRecipeTransferHandler(
        new EnrichLiquidTransferHandler(this.CANNER_ENRICH, transferHelper), this.CANNER_ENRICH);
    registration.addRecipeTransferHandler(
        new BottleLiquidTransferHandler(this.CANNER_BOTTLE_LIQUID, transferHelper),
        this.CANNER_BOTTLE_LIQUID);
    registration.addRecipeTransferHandler(
        new EmptyLiquidTransferHandler(this.CANNER_EMPTY_LIQUID, transferHelper),
        this.CANNER_EMPTY_LIQUID);
  }

  public void registerRecipes(@NotNull IRecipeRegistration registration) {
    var level = Minecraft.getInstance().level;
    if (level == null) {
      return;
    }
    RecipeManager recipeManager = level.getRecipeManager();
    BiConsumer<
            RecipeType<IORecipeWrapper>,
            net.minecraft.world.item.crafting.RecipeType<
                RecipeHolder<IRecipeInput, Collection<ItemStack>>>>
        registerBasic =
            (id, type) -> {
              List<IORecipeWrapper> recipeList =
                  recipeManager.getAllRecipesFor(type).stream()
                      .map(r -> new IORecipeWrapper(r.value().recipe()))
                      .toList();
              registration.addRecipes(id, recipeList);
            };
    registerBasic.accept(this.BLAST_FURNACE, Ic2RecipeTypes.BLAST_FURNACE);
    registerBasic.accept(this.BLOCK_CUTTER, Ic2RecipeTypes.BLOCK_CUTTER);
    registerBasic.accept(this.CENTRIFUGE, Ic2RecipeTypes.CENTRIFUGE);
    registerBasic.accept(this.COMPRESSOR, Ic2RecipeTypes.COMPRESSOR);
    registerBasic.accept(this.EXTRACTOR, Ic2RecipeTypes.EXTRACTOR);
    registerBasic.accept(this.MACERATOR, Ic2RecipeTypes.MACERATOR);
    registerBasic.accept(this.METAL_FORMER_CUTTING, Ic2RecipeTypes.METAL_FORMER_CUTTING);
    registerBasic.accept(this.METAL_FORMER_EXTRUDING, Ic2RecipeTypes.METAL_FORMER_EXTRUDING);
    registerBasic.accept(this.METAL_FORMER_ROLLING, Ic2RecipeTypes.METAL_FORMER_ROLLING);
    registerBasic.accept(this.ORE_WASHER, Ic2RecipeTypes.ORE_WASHER);

    List<CannerBottleRecipeWrapper> cannerBottleRecipes =
        recipeManager.getAllRecipesFor(Ic2RecipeTypes.CANNER_BOTTLE).stream()
            .map(r -> new CannerBottleRecipeWrapper(r.value().recipe()))
            .toList();
    registration.addRecipes(this.CANNER_BOTTLE, cannerBottleRecipes);

    List<CannerEnrichRecipeWrapper> cannerEnrichRecipes =
        recipeManager.getAllRecipesFor(Ic2RecipeTypes.CANNER_ENRICH).stream()
            .map(r -> new CannerEnrichRecipeWrapper(r.value().recipe()))
            .toList();
    registration.addRecipes(this.CANNER_ENRICH, cannerEnrichRecipes);

    List<CannerEmptyLiquidRecipeWrapper> emptyLiquidRecipes = new ArrayList<>();
    List<CannerBottleLiquidRecipeWrapper> bottleLiquidRecipes = new ArrayList<>();
    Map<String, CannerBottleLiquidRecipeWrapper> bottleLiquidDedup = new HashMap<>();
    generateCannerFluidContainerRecipes(emptyLiquidRecipes, bottleLiquidRecipes, bottleLiquidDedup);
    registration.addRecipes(this.CANNER_EMPTY_LIQUID, emptyLiquidRecipes);
    registration.addRecipes(this.CANNER_BOTTLE_LIQUID, bottleLiquidRecipes);

    List<ItemStack> waterContainers =
        List.of(new ItemStack(Items.WATER_BUCKET), new ItemStack(Ic2Items.WATER_CELL));
    List<ItemStack> taps =
        List.of(new ItemStack(Ic2Items.TREETAP), new ItemStack(Ic2Items.ELECTRIC_TREETAP));
    ItemStack emptyMug = new ItemStack(Ic2Items.EMPTY_MUG);

    List<BoozeBarrelRecipeWrapper> barrelRecipes = new ArrayList<>();
    barrelRecipes.add(
        new BoozeBarrelRecipeWrapper(
            waterContainers,
            List.of(new ItemStack(Items.WHEAT, 1), new ItemStack(Items.WHEAT, 2)),
            List.of(new ItemStack(Ic2Items.HOPS, 1), new ItemStack(Ic2Items.HOPS, 2)),
            taps,
            emptyMug,
            new ItemStack(Ic2Items.BEER_MUG),
            Component.translatable("jei.ic2.barrel.recipe.beer.duration"),
            Component.translatable("jei.ic2.barrel.recipe.beer.ratio")));
    barrelRecipes.add(
        new BoozeBarrelRecipeWrapper(
            waterContainers,
            List.of(new ItemStack(Items.WHEAT, 2), new ItemStack(Items.WHEAT, 3)),
            List.of(new ItemStack(Ic2Items.HOPS, 1)),
            taps,
            emptyMug,
            new ItemStack(Ic2Items.ALE_MUG),
            Component.translatable("jei.ic2.barrel.recipe.ale.duration"),
            Component.translatable("jei.ic2.barrel.recipe.ale.ratio")));
    barrelRecipes.add(
        new BoozeBarrelRecipeWrapper(
            waterContainers,
            List.of(new ItemStack(Items.WHEAT, 2), new ItemStack(Items.WHEAT, 4)),
            List.of(new ItemStack(Ic2Items.HOPS, 2), new ItemStack(Ic2Items.HOPS, 4)),
            taps,
            emptyMug,
            new ItemStack(Ic2Items.DRAGON_BLOOD_MUG),
            Component.translatable("jei.ic2.barrel.recipe.dragon_blood.duration"),
            Component.translatable("jei.ic2.barrel.recipe.dragon_blood.ratio")));
    barrelRecipes.add(
        new BoozeBarrelRecipeWrapper(
            waterContainers,
            List.of(new ItemStack(Items.SUGAR_CANE, 2), new ItemStack(Items.SUGAR, 2)),
            List.of(),
            taps,
            emptyMug,
            new ItemStack(Ic2Items.RUM_MUG),
            Component.translatable("jei.ic2.barrel.recipe.rum.duration"),
            Component.translatable("jei.ic2.barrel.recipe.rum.ratio")));
    barrelRecipes.add(
        new BoozeBarrelRecipeWrapper(
            waterContainers,
            List.of(new ItemStack(Items.WHEAT, 1)),
            List.of(new ItemStack(Ic2Items.HOPS, 1)),
            taps,
            emptyMug,
            new ItemStack(Ic2Items.YOUNGSTER_MUG),
            Component.translatable("jei.ic2.barrel.recipe.youngster.duration"),
            Component.translatable("jei.ic2.barrel.recipe.youngster.ratio")));
    barrelRecipes.add(
        new BoozeBarrelRecipeWrapper(
            waterContainers,
            List.of(new ItemStack(Items.WHEAT, 1), new ItemStack(Items.SUGAR_CANE, 1)),
            List.of(new ItemStack(Ic2Items.HOPS, 1)),
            taps,
            emptyMug,
            new ItemStack(Ic2Items.BREW_MUG),
            Component.translatable("jei.ic2.barrel.recipe.brew.duration"),
            Component.translatable("jei.ic2.barrel.recipe.brew.ratio")));
    barrelRecipes.add(
        new BoozeBarrelRecipeWrapper(
            waterContainers,
            List.of(new ItemStack(Items.WHEAT, 1)),
            List.of(new ItemStack(Ic2Items.HOPS, 3), new ItemStack(Ic2Items.HOPS, 4)),
            taps,
            emptyMug,
            new ItemStack(Ic2Items.BLACK_STUFF_MUG),
            Component.translatable("jei.ic2.barrel.recipe.black_stuff.duration"),
            Component.translatable("jei.ic2.barrel.recipe.black_stuff.ratio")));

    registration.addRecipes(this.BOOZE_BARREL, barrelRecipes);

    List<MatterFabricatorRecipeWrapper> matterRecipes = new ArrayList<>();
    ItemStack uuItem = new ItemStack(Ic2Items.UU_MATTER);
    ItemStack uuCell = new ItemStack(Ic2Items.UU_MATTER_CELL);
    ItemStack emptyCell = new ItemStack(Ic2Items.EMPTY_CELL);
    FluidStack uuFluid = new FluidStack(Ic2Fluids.UU_MATTER.still(), 1000);
    List<ItemStack> outputs = List.of(uuItem, uuCell);

    matterRecipes.add(
        new MatterFabricatorRecipeWrapper(
            List.of(), emptyCell, outputs, uuFluid, "0", "1,000,000 EU"));
    matterRecipes.add(
        new MatterFabricatorRecipeWrapper(
            List.of(new ItemStack(Ic2Items.SCRAP)),
            emptyCell,
            outputs,
            uuFluid,
            "+5,000",
            "200,000 EU"));
    matterRecipes.add(
        new MatterFabricatorRecipeWrapper(
            List.of(new ItemStack(Ic2Items.SCRAP_BOX)),
            emptyCell,
            outputs,
            uuFluid,
            "+45,000",
            "200,000 EU"));

    for (var holder : recipeManager.getAllRecipesFor(Ic2RecipeTypes.MATTER_FABRICATOR)) {
      List<ItemStack> matching = holder.value().recipe().getInput().getInputs();
      if (!matching.isEmpty()) {
        ItemStack first = matching.get(0);
        if (!first.is(Ic2Items.SCRAP) && !first.is(Ic2Items.SCRAP_BOX)) {
          int amp = holder.value().recipe().getOutput();
          matterRecipes.add(
              new MatterFabricatorRecipeWrapper(
                  matching,
                  emptyCell,
                  outputs,
                  uuFluid,
                  "+" + String.format(java.util.Locale.US, "%,d", amp),
                  "200,000 EU"));
        }
      }
    }
    registration.addRecipes(this.MATTER_FABRICATOR, matterRecipes);

    if (Recipes.electrolyzer == null) {
      TileEntityElectrolyzer.init();
    }
    List<ElectrolyzerRecipeWrapper> electrolyzerRecipes = new ArrayList<>();
    if (Recipes.electrolyzer != null) {
      for (Map.Entry<
              net.minecraft.world.level.material.Fluid,
              IElectrolyzerRecipeManager.ElectrolyzerRecipe>
          entry : Recipes.electrolyzer.getRecipeMap().entrySet()) {
        IElectrolyzerRecipeManager.ElectrolyzerRecipe rec = entry.getValue();
        electrolyzerRecipes.add(
            new ElectrolyzerRecipeWrapper(
                entry.getKey(),
                rec.inputAmount(),
                rec.EUaTick(),
                rec.ticksNeeded(),
                rec.outputs()));
      }
    }
    registration.addRecipes(this.ELECTROLYZER, electrolyzerRecipes);
    registration.addRecipes(this.CROP_BREEDING, CropBreedingHelper.getBreedingRecipes());
    registration.addItemStackInfo(
        List.of(uuItem, uuCell, new ItemStack(Ic2Blocks.MATTER_GENERATOR)),
        Component.translatable("jei.ic2.matter_generator.desc"));
    registration.addItemStackInfo(
        new ItemStack(Ic2Items.HOPS), Component.translatable("jei.ic2.hops.desc"));
    registration.addItemStackInfo(
        new ItemStack(Ic2Blocks.BARREL), Component.translatable("jei.ic2.barrel.desc"));
    registration.addItemStackInfo(
        List.of(
            new ItemStack(Ic2Items.BEER_MUG),
            new ItemStack(Ic2Items.ALE_MUG),
            new ItemStack(Ic2Items.DRAGON_BLOOD_MUG),
            new ItemStack(Ic2Items.YOUNGSTER_MUG),
            new ItemStack(Ic2Items.BREW_MUG),
            new ItemStack(Ic2Items.BLACK_STUFF_MUG),
            new ItemStack(Ic2Items.RUM_MUG)),
        Component.translatable("jei.ic2.booze_mugs.desc"));
    registration.addItemStackInfo(
        List.of(
            new ItemStack(Ic2Items.CROP_STICK),
            new ItemStack(Ic2Items.CROP_SEED_BACK),
            new ItemStack(Ic2Items.CROPNALYZER),
            new ItemStack(Ic2Items.WEEDING_TROWEL),
            new ItemStack(Ic2Items.COFFEE_BEANS),
            new ItemStack(Ic2Items.TERRA_WART),
            new ItemStack(Ic2Items.WEED)),
        Component.translatable("ic2.jei.crops.desc"));
  }

  /**
   * JEI pairs recipe INPUT views with {@link #getRecipeSlots} by index. Do not include the result
   * slot -- only crafting inputs.
   */
  private record CraftingTransferInfo<C extends AbstractContainerMenu>(
      Class<C> containerClass,
      MenuType<C> menuType,
      int inputStart,
      int inputEndInclusive,
      int inventoryStart,
      int inventoryCount)
      implements IRecipeTransferInfo<
          C, net.minecraft.world.item.crafting.RecipeHolder<CraftingRecipe>> {

    @Override
    public @NotNull Class<? extends C> getContainerClass() {
      return this.containerClass;
    }

    @Override
    public @NotNull Optional<MenuType<C>> getMenuType() {
      return Optional.of(this.menuType);
    }

    @Override
    public @NotNull RecipeType<net.minecraft.world.item.crafting.RecipeHolder<CraftingRecipe>>
        getRecipeType() {
      return RecipeTypes.CRAFTING;
    }

    @Override
    public boolean canHandle(
        @NotNull C container,
        @NotNull net.minecraft.world.item.crafting.RecipeHolder<CraftingRecipe> recipe) {
      return true;
    }

    @Override
    public @NotNull List<Slot> getRecipeSlots(
        C container,
        @NotNull net.minecraft.world.item.crafting.RecipeHolder<CraftingRecipe> recipe) {
      List<Slot> slots = new ArrayList<>(this.inputEndInclusive - this.inputStart + 1);
      for (int i = this.inputStart; i <= this.inputEndInclusive; i++) {
        slots.add(container.getSlot(i));
      }
      return slots;
    }

    @Override
    public @NotNull List<Slot> getInventorySlots(
        @NotNull C container,
        @NotNull net.minecraft.world.item.crafting.RecipeHolder<CraftingRecipe> recipe) {
      List<Slot> slots = new ArrayList<>(this.inventoryCount);
      for (int i = 0; i < this.inventoryCount; i++) {
        slots.add(container.getSlot(this.inventoryStart + i));
      }
      return slots;
    }
  }

  /**
   * Industrial workbench transfer:
   *
   * <ul>
   *   <li>3x3 grid slots map 1:1 to JEI crafting inputs (no result slot)
   *   <li>2x9 buffer is treated as extra inventory for pull/stow
   *   <li>2-ingredient forge-hammer / wire-cutter recipes target dedicated tool rows
   * </ul>
   *
   * Slot layout (player inv first via {@link ic2.core.ContainerFullInv}): 0-35 player, 36 craft
   * result, 37-45 grid, 46-63 buffer, 64 left tool, 65 left input, 66 left result, 67 right tool,
   * 68 right input, 69 right result.
   */
  private static final class IndustrialWorkbenchTransferInfo
      implements IRecipeTransferInfo<
          ContainerIndustrialWorkbench,
          net.minecraft.world.item.crafting.RecipeHolder<CraftingRecipe>> {
    private record ToolCombo(boolean hammer, int toolIngredientIndex) {
      boolean isHammer() {
        return this.hammer;
      }
    }

    @Override
    public @NotNull Class<? extends ContainerIndustrialWorkbench> getContainerClass() {
      return ContainerIndustrialWorkbench.class;
    }

    @Override
    public @NotNull Optional<MenuType<ContainerIndustrialWorkbench>> getMenuType() {
      return Optional.of(Ic2ScreenHandlers.INDUSTRIAL_WORKBENCH);
    }

    @Override
    public @NotNull RecipeType<net.minecraft.world.item.crafting.RecipeHolder<CraftingRecipe>>
        getRecipeType() {
      return RecipeTypes.CRAFTING;
    }

    @Override
    public boolean canHandle(
        @NotNull ContainerIndustrialWorkbench container,
        @NotNull net.minecraft.world.item.crafting.RecipeHolder<CraftingRecipe> recipe) {
      return true;
    }

    @Override
    public @NotNull List<Slot> getRecipeSlots(
        @NotNull ContainerIndustrialWorkbench container,
        @NotNull net.minecraft.world.item.crafting.RecipeHolder<CraftingRecipe> recipe) {
      ToolCombo combo = detectToolCombo(recipe.value());
      if (combo != null) {
        return getToolComboRecipeSlots(container, combo);
      }
      return getGridRecipeSlots(container);
    }

    @Override
    public @NotNull List<Slot> getInventorySlots(
        @NotNull ContainerIndustrialWorkbench container,
        @NotNull net.minecraft.world.item.crafting.RecipeHolder<CraftingRecipe> recipe) {
      List<Slot> slots = new ArrayList<>(36 + 18 + 4);
      for (int i = 0; i < 36; i++) {
        slots.add(container.getSlot(i));
      }
      for (int i = container.indexBufferStart; i < container.indexBufferEnd; i++) {
        slots.add(container.getSlot(i));
      }

      ToolCombo combo = detectToolCombo(recipe.value());
      if (combo == null) {
        addToolRowInventorySlots(container, slots, true, true);
      } else if (combo.isHammer()) {
        addToolRowInventorySlots(container, slots, false, true);
      } else {
        addToolRowInventorySlots(container, slots, true, false);
      }
      return slots;
    }

    private static List<Slot> getGridRecipeSlots(ContainerIndustrialWorkbench container) {
      List<Slot> slots = new ArrayList<>(9);
      for (int i = container.indexGridStart; i < container.indexGridEnd; i++) {
        slots.add(container.getSlot(i));
      }
      return slots;
    }

    /**
     * JEI always exposes 9 crafting input views. Two-ingredient shapeless recipes only fill views 0
     * and 1 (via CraftingGridHelper); remaining views are empty and skipped. Extra grid slots are
     * included so transfer also clears leftover items from the 3x3.
     */
    private static List<Slot> getToolComboRecipeSlots(
        ContainerIndustrialWorkbench container, ToolCombo combo) {
      Slot toolSlot =
          container.getSlot(
              combo.isHammer() ? container.indexToolHammer : container.indexToolCutter);
      Slot inputSlot =
          container.getSlot(
              combo.isHammer() ? container.indexInputHammer : container.indexInputCutter);

      List<Slot> slots = new ArrayList<>(11);
      if (combo.toolIngredientIndex() == 0) {
        slots.add(toolSlot);
        slots.add(inputSlot);
      } else {
        slots.add(inputSlot);
        slots.add(toolSlot);
      }
      for (int i = container.indexGridStart; i < container.indexGridEnd; i++) {
        slots.add(container.getSlot(i));
      }
      return slots;
    }

    private static void addToolRowInventorySlots(
        ContainerIndustrialWorkbench container,
        List<Slot> slots,
        boolean includeHammerRow,
        boolean includeCutterRow) {
      if (includeHammerRow) {
        slots.add(container.getSlot(container.indexToolHammer));
        slots.add(container.getSlot(container.indexInputHammer));
      }
      if (includeCutterRow) {
        slots.add(container.getSlot(container.indexToolCutter));
        slots.add(container.getSlot(container.indexInputCutter));
      }
    }

    @Nullable private static ToolCombo detectToolCombo(CraftingRecipe recipe) {
      NonNullList<Ingredient> ingredients = recipe.getIngredients();
      if (ingredients.size() != 2) {
        return null;
      }

      int hammerIndex = -1;
      int cutterIndex = -1;
      for (int i = 0; i < ingredients.size(); i++) {
        Ingredient ingredient = ingredients.get(i);
        if (ingredient.isEmpty()) {
          continue;
        }
        if (ingredientMatchesTag(ingredient, Ic2ItemTags.FORGE_HAMMERS)) {
          hammerIndex = i;
        } else if (ingredientMatchesTag(ingredient, Ic2ItemTags.WIRE_CUTTERS)) {
          cutterIndex = i;
        }
      }

      if (hammerIndex >= 0 && cutterIndex < 0) {
        return new ToolCombo(true, hammerIndex);
      }
      if (cutterIndex >= 0 && hammerIndex < 0) {
        return new ToolCombo(false, cutterIndex);
      }
      return null;
    }

    private static boolean ingredientMatchesTag(Ingredient ingredient, TagKey<Item> tag) {
      for (ItemStack stack : ingredient.getItems()) {
        if (!stack.isEmpty() && stack.is(tag)) {
          return true;
        }
      }
      return false;
    }
  }

  private record IOTransferInfo<R>(
      Class<? extends AbstractContainerMenu> containerClass,
      MenuType<?> menuType,
      RecipeType<R> recipeType,
      @Nullable Block expectedBlock,
      List<Integer> inputSlots,
      int inventoryStart,
      int inventoryCount)
      implements IRecipeTransferInfo<AbstractContainerMenu, R> {

    @Override
    public @NotNull Class<? extends AbstractContainerMenu> getContainerClass() {
      return this.containerClass;
    }

    @Override
    public @NotNull Optional<MenuType<AbstractContainerMenu>> getMenuType() {
      return Optional.of((MenuType<AbstractContainerMenu>) this.menuType);
    }

    @Override
    public @NotNull RecipeType<R> getRecipeType() {
      return this.recipeType;
    }

    @Override
    public boolean canHandle(@NotNull AbstractContainerMenu container, @NotNull R recipe) {
      if (this.expectedBlock != null) {
        if (!(container instanceof ContainerBase<?> cb)
            || !(cb.base instanceof TileEntityInventory te)
            || te.getBlockType() != this.expectedBlock) {
          return false;
        }
      }
      int slotCount = container.slots.size();
      if (slotCount < this.inventoryStart + this.inventoryCount) {
        return false;
      }
      for (int idx : this.inputSlots) {
        if (idx < 0 || idx >= slotCount) {
          return false;
        }
      }
      return true;
    }

    @Override
    public @NotNull List<Slot> getRecipeSlots(
        @NotNull AbstractContainerMenu container, @NotNull R recipe) {
      List<Slot> slots = new ArrayList<>(this.inputSlots.size());
      for (int idx : this.inputSlots) {
        slots.add(container.getSlot(idx));
      }
      return slots;
    }

    @Override
    public @NotNull List<Slot> getInventorySlots(
        @NotNull AbstractContainerMenu container, @NotNull R recipe) {
      List<Slot> slots = new ArrayList<>(this.inventoryCount);
      for (int i = this.inventoryStart; i < this.inventoryStart + this.inventoryCount; i++) {
        slots.add(container.getSlot(i));
      }
      return slots;
    }
  }

  private abstract static class CannerTransferHandler<R>
      implements IRecipeTransferHandler<AbstractContainerMenu, R> {
    protected final RecipeType<R> recipeType;
    protected final IRecipeTransferHandlerHelper transferHelper;

    CannerTransferHandler(RecipeType<R> recipeType, IRecipeTransferHandlerHelper transferHelper) {
      this.recipeType = recipeType;
      this.transferHelper = transferHelper;
    }

    @Override
    public @NotNull Class<? extends AbstractContainerMenu> getContainerClass() {
      return ContainerCanner.class;
    }

    @Override
    public @NotNull Optional<MenuType<AbstractContainerMenu>> getMenuType() {
      return Optional.of((MenuType<AbstractContainerMenu>) (MenuType<?>) Ic2ScreenHandlers.CANNER);
    }

    @Override
    public @NotNull RecipeType<R> getRecipeType() {
      return this.recipeType;
    }

    protected TileEntityCanner getCanner(AbstractContainerMenu container) {
      return (TileEntityCanner) ((ic2.core.ContainerBase<?>) container).base;
    }

    protected boolean transferItemToSlotIfNot(
        AbstractContainerMenu container,
        IRecipeSlotView slotView,
        int targetSlotIndex,
        boolean doTransfer) {
      Slot targetSlot = container.getSlot(targetSlotIndex);
      if (!targetSlot.getItem().isEmpty()) {
        return false;
      }
      List<ItemStack> possibleStacks = slotView.getItemStacks().toList();

      // Find matching item in player inventory
      for (int invIdx = 0; invIdx < 36; invIdx++) {
        ItemStack invStack = container.getSlot(invIdx).getItem();
        for (ItemStack needed : possibleStacks) {
          if (isMatchingForTransfer(invStack, needed)) {
            if (doTransfer) {
              ItemStack toMove = invStack.copyWithCount(1);
              container.getSlot(invIdx).remove(1);
              targetSlot.set(toMove);
            }
            return false;
          }
        }
      }
      return true;
    }

    private static boolean isMatchingForTransfer(ItemStack playerStack, ItemStack recipeNeeded) {
      if (playerStack.isEmpty() || recipeNeeded.isEmpty()) return false;
      if (!playerStack.is(recipeNeeded.getItem())) return false;
      if (playerStack.getItem() instanceof IElectricItem) return true;
      return ItemStack.isSameItemSameComponents(playerStack, recipeNeeded);
    }
  }

  private static final class EnrichLiquidTransferHandler
      extends CannerTransferHandler<CannerEnrichRecipeWrapper> {
    EnrichLiquidTransferHandler(
        RecipeType<CannerEnrichRecipeWrapper> recipeType,
        IRecipeTransferHandlerHelper transferHelper) {
      super(recipeType, transferHelper);
    }

    @Override
    public IRecipeTransferError transferRecipe(
        @NotNull AbstractContainerMenu container,
        @NotNull CannerEnrichRecipeWrapper recipe,
        @NotNull IRecipeSlotsView recipeSlots,
        @NotNull Player player,
        boolean maxTransfer,
        boolean doTransfer) {
      if (!(container instanceof ContainerCanner)) {
        return this.transferHelper.createInternalError();
      }

      TileEntityCanner canner = this.getCanner(container);
      List<IRecipeSlotView> slotViews = recipeSlots.getSlotViews();

      // Slot 0: fluid input — validate tank has matching fluid
      IRecipeSlotView fluidInView = slotViews.get(0);
      FluidStack neededFluid =
          fluidInView.getDisplayedIngredient(NeoForgeTypes.FLUID_STACK).orElse(null);
      if (neededFluid != null && !canner.inputTank.isEmpty()) {
        Ic2FluidStack tankFluid = canner.inputTank.getFluidStack();
        if (tankFluid != null && tankFluid.getFluid() != neededFluid.getFluid()) {
          return this.transferHelper.createUserErrorWithTooltip(
              Component.translatable(
                  "ic2.jei.transfer.error.fluid_mismatch", neededFluid.getHoverName()));
        }
      }

      // Slot 1: additive item → inputSlot (37)
      if (this.transferItemToSlotIfNot(container, slotViews.get(1), 37, doTransfer)) {
        return this.transferHelper.createUserErrorForMissingSlots(
            Component.translatable("ic2.jei.transfer.error.missing_additive"),
            List.of(slotViews.get(1)));
      }

      return null;
    }
  }

  private static final class BottleLiquidTransferHandler
      extends CannerTransferHandler<CannerBottleLiquidRecipeWrapper> {
    BottleLiquidTransferHandler(
        RecipeType<CannerBottleLiquidRecipeWrapper> recipeType,
        IRecipeTransferHandlerHelper transferHelper) {
      super(recipeType, transferHelper);
    }

    @Override
    public IRecipeTransferError transferRecipe(
        @NotNull AbstractContainerMenu container,
        @NotNull CannerBottleLiquidRecipeWrapper recipe,
        @NotNull IRecipeSlotsView recipeSlots,
        @NotNull Player player,
        boolean maxTransfer,
        boolean doTransfer) {
      if (!(container instanceof ContainerCanner)) {
        return this.transferHelper.createInternalError();
      }

      List<IRecipeSlotView> slotViews = recipeSlots.getSlotViews();

      // Slot 0: fluid input — handled by machine's inputTank
      // Slot 1: empty container → canInputSlot (43)
      if (this.transferItemToSlotIfNot(container, slotViews.get(1), 43, doTransfer)) {
        return this.transferHelper.createUserErrorForMissingSlots(
            Component.translatable("ic2.jei.transfer.error.missing_container"),
            List.of(slotViews.get(1)));
      }

      return null;
    }
  }

  private static final class EmptyLiquidTransferHandler
      extends CannerTransferHandler<CannerEmptyLiquidRecipeWrapper> {
    EmptyLiquidTransferHandler(
        RecipeType<CannerEmptyLiquidRecipeWrapper> recipeType,
        IRecipeTransferHandlerHelper transferHelper) {
      super(recipeType, transferHelper);
    }

    @Override
    public IRecipeTransferError transferRecipe(
        @NotNull AbstractContainerMenu container,
        @NotNull CannerEmptyLiquidRecipeWrapper recipe,
        @NotNull IRecipeSlotsView recipeSlots,
        @NotNull Player player,
        boolean maxTransfer,
        boolean doTransfer) {
      if (!(container instanceof ContainerCanner)) {
        return this.transferHelper.createInternalError();
      }

      List<IRecipeSlotView> slotViews = recipeSlots.getSlotViews();

      // Slot 0: filled container → canInputSlot (43)
      if (this.transferItemToSlotIfNot(container, slotViews.get(0), 43, doTransfer)) {
        return this.transferHelper.createUserErrorForMissingSlots(
            Component.translatable("ic2.jei.transfer.error.missing_filled_container"),
            List.of(slotViews.get(0)));
      }

      return null;
    }
  }
}
