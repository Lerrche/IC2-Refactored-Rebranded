package ic2.integration.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.neoforge.NeoForgeEmiStack;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.render.EmiRenderable;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import ic2.api.crops.CropCard;
import ic2.api.crops.Crops;
import ic2.api.recipe.ICannerBottleRecipeManager;
import ic2.api.recipe.ICannerEnrichRecipeManager;
import ic2.api.recipe.IElectrolyzerRecipeManager;
import ic2.api.recipe.IRecipeInput;
import ic2.api.recipe.Recipes;
import ic2.api.util.FluidContainerOutputMode;
import ic2.core.block.machine.tileentity.TileEntityElectrolyzer;
import ic2.core.fluid.FluidHandler;
import ic2.core.fluid.Ic2FluidStack;
import ic2.core.item.ItemCropSeed;
import ic2.core.recipe.v2.RecipeHolder;
import ic2.core.ref.Ic2Blocks;
import ic2.core.ref.Ic2Fluids;
import ic2.core.ref.Ic2Items;
import ic2.core.ref.Ic2RecipeTypes;
import ic2.core.util.LiquidUtil;
import ic2.core.util.StackUtil;
import ic2.integration.jeirei.CropBreedingHelper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

@EmiEntrypoint
public class Ic2EmiPlugin implements EmiPlugin {

  public static final EmiRecipeCategory MACERATOR = blockCategory("macerator", Ic2Blocks.MACERATOR);
  public static final EmiRecipeCategory COMPRESSOR =
      blockCategory("compressor", Ic2Blocks.COMPRESSOR);
  public static final EmiRecipeCategory EXTRACTOR = blockCategory("extractor", Ic2Blocks.EXTRACTOR);
  public static final EmiRecipeCategory CENTRIFUGE =
      blockCategory("centrifuge", Ic2Blocks.CENTRIFUGE);
  public static final EmiRecipeCategory BLAST_FURNACE =
      blockCategory("blast_furnace", Ic2Blocks.BLAST_FURNACE);
  public static final EmiRecipeCategory BLOCK_CUTTER =
      blockCategory("block_cutter", Ic2Blocks.BLOCK_CUTTER);
  public static final EmiRecipeCategory ORE_WASHER =
      blockCategory("ore_washer", Ic2Blocks.ORE_WASHING_PLANT);
  public static final EmiRecipeCategory METAL_FORMER_CUTTING =
      namedCategory(
          "metal_former_cutting",
          Ic2Blocks.METAL_FORMER,
          Component.translatable("block.ic2.metal_former")
              .append(": ")
              .append(Component.translatable("jei.ic2.metal_former.cutting")));
  public static final EmiRecipeCategory METAL_FORMER_EXTRUDING =
      namedCategory(
          "metal_former_extruding",
          Ic2Blocks.METAL_FORMER,
          Component.translatable("block.ic2.metal_former")
              .append(": ")
              .append(Component.translatable("jei.ic2.metal_former.extruding")));
  public static final EmiRecipeCategory METAL_FORMER_ROLLING =
      namedCategory(
          "metal_former_rolling",
          Ic2Blocks.METAL_FORMER,
          Component.translatable("block.ic2.metal_former")
              .append(": ")
              .append(Component.translatable("jei.ic2.metal_former.rolling")));
  public static final EmiRecipeCategory CANNER_BOTTLE =
      namedCategory(
          "canner_bottle", Ic2Blocks.SOLID_CANNER, Component.translatable("ic2.canner.jei.bottle"));
  public static final EmiRecipeCategory CANNER_ENRICH =
      namedCategory(
          "canner_enrich", Ic2Blocks.CANNER, Component.translatable("ic2.canner.jei.enrich"));
  public static final EmiRecipeCategory CANNER_BOTTLE_LIQUID =
      namedCategory(
          "canner_bottle_liquid",
          Ic2Blocks.CANNER,
          Component.translatable("ic2.canner.jei.bottle_liquid"));
  public static final EmiRecipeCategory CANNER_EMPTY_LIQUID =
      namedCategory(
          "canner_empty_liquid",
          Ic2Blocks.CANNER,
          Component.translatable("ic2.canner.jei.empty_liquid"));
  public static final EmiRecipeCategory BOOZE_BARREL =
      blockCategory("booze_barrel", Ic2Blocks.BARREL);
  public static final EmiRecipeCategory MATTER_FABRICATOR =
      blockCategory("matter_fabricator", Ic2Blocks.MATTER_GENERATOR);
  public static final EmiRecipeCategory ELECTROLYZER =
      blockCategory("electrolyzer", Ic2Blocks.ELECTROLYZER);
  public static final EmiRecipeCategory CROP_BREEDING =
      new EmiRecipeCategory(
          ResourceLocation.fromNamespaceAndPath("ic2", "crop_breeding"),
          EmiStack.of(Ic2Items.CROP_STICK)) {
        @Override
        public Component getName() {
          return Component.translatable("jei.ic2.crop_breeding");
        }
      };

  @Override
  public void register(EmiRegistry registry) {
    registerCategoriesAndWorkstations(registry);

    RecipeManager recipeManager = registry.getRecipeManager();
    registerBasicMachine(registry, recipeManager, MACERATOR, Ic2RecipeTypes.MACERATOR);
    registerBasicMachine(registry, recipeManager, COMPRESSOR, Ic2RecipeTypes.COMPRESSOR);
    registerBasicMachine(registry, recipeManager, EXTRACTOR, Ic2RecipeTypes.EXTRACTOR);
    registerBasicMachine(registry, recipeManager, CENTRIFUGE, Ic2RecipeTypes.CENTRIFUGE);
    registerBasicMachine(registry, recipeManager, BLAST_FURNACE, Ic2RecipeTypes.BLAST_FURNACE);
    registerBasicMachine(registry, recipeManager, BLOCK_CUTTER, Ic2RecipeTypes.BLOCK_CUTTER);
    registerBasicMachine(registry, recipeManager, ORE_WASHER, Ic2RecipeTypes.ORE_WASHER);
    registerBasicMachine(
        registry, recipeManager, METAL_FORMER_CUTTING, Ic2RecipeTypes.METAL_FORMER_CUTTING);
    registerBasicMachine(
        registry, recipeManager, METAL_FORMER_EXTRUDING, Ic2RecipeTypes.METAL_FORMER_EXTRUDING);
    registerBasicMachine(
        registry, recipeManager, METAL_FORMER_ROLLING, Ic2RecipeTypes.METAL_FORMER_ROLLING);

    registerCannerBottle(registry, recipeManager);
    registerCannerEnrich(registry, recipeManager);
    registerCannerFluidContainers(registry);
    registerBoozeBarrel(registry);
    registerMatterFabricator(registry, recipeManager);
    registerElectrolyzer(registry);
    registerInfoRecipes(registry);
    registerCropSeedBags(registry);
    registerCropBreeding(registry);
  }

  private static void registerCropBreeding(EmiRegistry registry) {
    int idx = 0;
    for (CropBreedingHelper.BreedingRecipe recipe : CropBreedingHelper.getBreedingRecipes()) {
      registry.addRecipe(
          new CropBreedingEmiRecipe(
              syntheticId(CROP_BREEDING, null, idx++), recipe));
    }
  }

  private static void registerCropSeedBags(EmiRegistry registry) {
    registry.setDefaultComparison(
        EmiStack.of(Ic2Items.CROP_SEED_BACK), Comparison.compareComponents());
    for (CropCard crop : Crops.instance.getCrops()) {
      registry.addEmiStack(
          EmiStack.of(ItemCropSeed.generateItemStackFromValues(crop, 1, 1, 1, 4)));
    }
  }

  private static void registerCategoriesAndWorkstations(EmiRegistry registry) {
    registry.addCategory(MACERATOR);
    registry.addWorkstation(MACERATOR, EmiStack.of(Ic2Blocks.MACERATOR));

    registry.addCategory(COMPRESSOR);
    registry.addWorkstation(COMPRESSOR, EmiStack.of(Ic2Blocks.COMPRESSOR));

    registry.addCategory(EXTRACTOR);
    registry.addWorkstation(EXTRACTOR, EmiStack.of(Ic2Blocks.EXTRACTOR));

    registry.addCategory(CENTRIFUGE);
    registry.addWorkstation(CENTRIFUGE, EmiStack.of(Ic2Blocks.CENTRIFUGE));

    registry.addCategory(BLAST_FURNACE);
    registry.addWorkstation(BLAST_FURNACE, EmiStack.of(Ic2Blocks.BLAST_FURNACE));

    registry.addCategory(BLOCK_CUTTER);
    registry.addWorkstation(BLOCK_CUTTER, EmiStack.of(Ic2Blocks.BLOCK_CUTTER));

    registry.addCategory(ORE_WASHER);
    registry.addWorkstation(ORE_WASHER, EmiStack.of(Ic2Blocks.ORE_WASHING_PLANT));

    registry.addCategory(METAL_FORMER_CUTTING);
    registry.addWorkstation(METAL_FORMER_CUTTING, EmiStack.of(Ic2Blocks.METAL_FORMER));

    registry.addCategory(METAL_FORMER_EXTRUDING);
    registry.addWorkstation(METAL_FORMER_EXTRUDING, EmiStack.of(Ic2Blocks.METAL_FORMER));

    registry.addCategory(METAL_FORMER_ROLLING);
    registry.addWorkstation(METAL_FORMER_ROLLING, EmiStack.of(Ic2Blocks.METAL_FORMER));

    registry.addCategory(CANNER_BOTTLE);
    registry.addWorkstation(CANNER_BOTTLE, EmiStack.of(Ic2Blocks.SOLID_CANNER));
    registry.addWorkstation(CANNER_BOTTLE, EmiStack.of(Ic2Blocks.CANNER));

    registry.addCategory(CANNER_ENRICH);
    registry.addWorkstation(CANNER_ENRICH, EmiStack.of(Ic2Blocks.CANNER));

    registry.addCategory(CANNER_BOTTLE_LIQUID);
    registry.addWorkstation(CANNER_BOTTLE_LIQUID, EmiStack.of(Ic2Blocks.CANNER));

    registry.addCategory(CANNER_EMPTY_LIQUID);
    registry.addWorkstation(CANNER_EMPTY_LIQUID, EmiStack.of(Ic2Blocks.CANNER));

    registry.addCategory(BOOZE_BARREL);
    registry.addWorkstation(BOOZE_BARREL, EmiStack.of(Ic2Blocks.BARREL));

    registry.addCategory(MATTER_FABRICATOR);
    registry.addWorkstation(MATTER_FABRICATOR, EmiStack.of(Ic2Blocks.MATTER_GENERATOR));

    registry.addCategory(ELECTROLYZER);
    registry.addWorkstation(ELECTROLYZER, EmiStack.of(Ic2Blocks.ELECTROLYZER));

    registry.addCategory(CROP_BREEDING);
    registry.addWorkstation(CROP_BREEDING, EmiStack.of(Ic2Items.CROP_STICK));

    registry.addWorkstation(
        VanillaEmiRecipeCategories.CRAFTING, EmiStack.of(Ic2Blocks.INDUSTRIAL_WORKBENCH));
    registry.addWorkstation(
        VanillaEmiRecipeCategories.CRAFTING, EmiStack.of(Ic2Blocks.BATCH_CRAFTER));
    registry.addWorkstation(
        VanillaEmiRecipeCategories.SMELTING, EmiStack.of(Ic2Blocks.IRON_FURNACE));
    registry.addWorkstation(
        VanillaEmiRecipeCategories.SMELTING, EmiStack.of(Ic2Blocks.ELECTRIC_FURNACE));
    registry.addWorkstation(
        VanillaEmiRecipeCategories.SMELTING, EmiStack.of(Ic2Blocks.INDUCTION_FURNACE));
    registry.addWorkstation(VanillaEmiRecipeCategories.FUEL, EmiStack.of(Ic2Blocks.IRON_FURNACE));
  }

  private static void registerBasicMachine(
      EmiRegistry registry,
      RecipeManager recipeManager,
      EmiRecipeCategory category,
      RecipeType<RecipeHolder<IRecipeInput, Collection<ItemStack>>> recipeType) {
    int idx = 0;
    for (var holder : recipeManager.getAllRecipesFor(recipeType)) {
      var recipe = holder.value().recipe();
      List<ItemStack> rawInputs = recipe.getInput().getInputs();
      List<ItemStack> rawOutputs = new ArrayList<>(recipe.getOutput());
      if (rawInputs.isEmpty() || rawOutputs.isEmpty()) {
        continue;
      }
      ResourceLocation id = syntheticId(category, holder.id(), idx++);
      registry.addRecipe(
          new BasicMachineEmiRecipe(category, id, toEmiIngredient(rawInputs), rawOutputs));
    }
  }

  private static void registerCannerBottle(EmiRegistry registry, RecipeManager recipeManager) {
    int idx = 0;
    for (var holder : recipeManager.getAllRecipesFor(Ic2RecipeTypes.CANNER_BOTTLE)) {
      var recipe = holder.value().recipe();
      ICannerBottleRecipeManager.Input input = recipe.getInput();
      List<ItemStack> containers = input.container().getInputs();
      List<ItemStack> fills = input.fill().getInputs();
      ItemStack output = recipe.getOutput();
      if (containers.isEmpty() || fills.isEmpty() || output.isEmpty()) {
        continue;
      }
      ResourceLocation id = syntheticId(CANNER_BOTTLE, holder.id(), idx++);
      registry.addRecipe(
          new CannerBottleEmiRecipe(
              id, toEmiIngredient(containers), toEmiIngredient(fills), output));
    }
  }

  private static void registerCannerEnrich(EmiRegistry registry, RecipeManager recipeManager) {
    int idx = 0;
    for (var holder : recipeManager.getAllRecipesFor(Ic2RecipeTypes.CANNER_ENRICH)) {
      var recipe = holder.value().recipe();
      ICannerEnrichRecipeManager.Input input = recipe.getInput();
      Ic2FluidStack fluidIn = input.fluid();
      Ic2FluidStack fluidOut = recipe.getOutput();
      List<ItemStack> additives = input.additive().getInputs();
      if (fluidIn == null || fluidOut == null || additives.isEmpty()) {
        continue;
      }
      ResourceLocation id = syntheticId(CANNER_ENRICH, holder.id(), idx++);
      registry.addRecipe(
          new CannerEnrichEmiRecipe(
              id, toFluidEmiStack(fluidIn), toEmiIngredient(additives), toFluidEmiStack(fluidOut)));
    }
  }

  private static void registerCannerFluidContainers(EmiRegistry registry) {
    Map<String, Boolean> bottleDedup = new HashMap<>();
    int emptyIdx = 0;
    int bottleIdx = 0;
    for (Item item : BuiltInRegistries.ITEM) {
      try {
        ItemStack stack = new ItemStack(item);
        if (!LiquidUtil.isDrainableFluidContainer(stack)) {
          continue;
        }
        LiquidUtil.FluidOperationResult result =
            LiquidUtil.drainContainer(
                stack.copy(), null, Integer.MAX_VALUE, FluidContainerOutputMode.EmptyFullToOutput);
        if (result == null || result.fluidChange == null || result.fluidChange.isEmpty()) {
          continue;
        }
        List<ItemStack> drainedContainers = new ArrayList<>();
        if (!StackUtil.isEmpty(result.inPlaceOutput)) {
          drainedContainers.add(result.inPlaceOutput.copy());
        }
        if (result.extraOutput != null && !StackUtil.isEmpty(result.extraOutput)) {
          drainedContainers.add(result.extraOutput.copy());
        }
        if (drainedContainers.isEmpty()) {
          continue;
        }
        EmiStack fluidEmi = toFluidEmiStack(result.fluidChange);
        registry.addRecipe(
            new CannerEmptyLiquidEmiRecipe(
                syntheticId(CANNER_EMPTY_LIQUID, null, emptyIdx++),
                EmiStack.of(stack.copy()),
                drainedContainers,
                fluidEmi));

        for (ItemStack drainedContainer : drainedContainers) {
          String dedupKey =
              BuiltInRegistries.ITEM.getKey(drainedContainer.getItem())
                  + "|"
                  + BuiltInRegistries.FLUID.getKey(result.fluidChange.getFluid());
          if (!bottleDedup.containsKey(dedupKey)) {
            bottleDedup.put(dedupKey, Boolean.TRUE);
            registry.addRecipe(
                new CannerBottleLiquidEmiRecipe(
                    syntheticId(CANNER_BOTTLE_LIQUID, null, bottleIdx++),
                    fluidEmi,
                    EmiStack.of(drainedContainer.copy()),
                    EmiStack.of(stack.copy())));
          }
        }
      } catch (Exception ignored) {
      }
    }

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
        registry.addRecipe(
            new CannerBottleLiquidEmiRecipe(
                syntheticId(CANNER_BOTTLE_LIQUID, null, bottleIdx),
                toFluidEmiStack(cfFluid),
                EmiStack.of(emptyCfPack),
                EmiStack.of(filledCfPack)));
      }
    } catch (Exception ignored) {
    }
  }

  private static void registerBoozeBarrel(EmiRegistry registry) {
    List<ItemStack> waterContainers =
        List.of(new ItemStack(Items.WATER_BUCKET), new ItemStack(Ic2Items.WATER_CELL));
    List<ItemStack> taps =
        List.of(new ItemStack(Ic2Items.TREETAP), new ItemStack(Ic2Items.ELECTRIC_TREETAP));
    ItemStack emptyMug = new ItemStack(Ic2Items.EMPTY_MUG);

    record BoozeDef(
        String id,
        List<ItemStack> primary,
        List<ItemStack> hops,
        ItemStack output,
        String durationKey,
        String ratioKey) {}

    List<BoozeDef> defs =
        List.of(
            new BoozeDef(
                "beer",
                List.of(new ItemStack(Items.WHEAT, 1), new ItemStack(Items.WHEAT, 2)),
                List.of(new ItemStack(Ic2Items.HOPS, 1), new ItemStack(Ic2Items.HOPS, 2)),
                new ItemStack(Ic2Items.BEER_MUG),
                "jei.ic2.barrel.recipe.beer.duration",
                "jei.ic2.barrel.recipe.beer.ratio"),
            new BoozeDef(
                "ale",
                List.of(new ItemStack(Items.WHEAT, 2), new ItemStack(Items.WHEAT, 3)),
                List.of(new ItemStack(Ic2Items.HOPS, 1)),
                new ItemStack(Ic2Items.ALE_MUG),
                "jei.ic2.barrel.recipe.ale.duration",
                "jei.ic2.barrel.recipe.ale.ratio"),
            new BoozeDef(
                "dragon_blood",
                List.of(new ItemStack(Items.WHEAT, 2), new ItemStack(Items.WHEAT, 4)),
                List.of(new ItemStack(Ic2Items.HOPS, 2), new ItemStack(Ic2Items.HOPS, 4)),
                new ItemStack(Ic2Items.DRAGON_BLOOD_MUG),
                "jei.ic2.barrel.recipe.dragon_blood.duration",
                "jei.ic2.barrel.recipe.dragon_blood.ratio"),
            new BoozeDef(
                "rum",
                List.of(new ItemStack(Items.SUGAR_CANE, 2), new ItemStack(Items.SUGAR, 2)),
                List.of(),
                new ItemStack(Ic2Items.RUM_MUG),
                "jei.ic2.barrel.recipe.rum.duration",
                "jei.ic2.barrel.recipe.rum.ratio"),
            new BoozeDef(
                "youngster",
                List.of(new ItemStack(Items.WHEAT, 1)),
                List.of(new ItemStack(Ic2Items.HOPS, 1)),
                new ItemStack(Ic2Items.YOUNGSTER_MUG),
                "jei.ic2.barrel.recipe.youngster.duration",
                "jei.ic2.barrel.recipe.youngster.ratio"),
            new BoozeDef(
                "brew",
                List.of(new ItemStack(Items.WHEAT, 1), new ItemStack(Items.SUGAR_CANE, 1)),
                List.of(new ItemStack(Ic2Items.HOPS, 1)),
                new ItemStack(Ic2Items.BREW_MUG),
                "jei.ic2.barrel.recipe.brew.duration",
                "jei.ic2.barrel.recipe.brew.ratio"),
            new BoozeDef(
                "black_stuff",
                List.of(new ItemStack(Items.WHEAT, 1)),
                List.of(new ItemStack(Ic2Items.HOPS, 3), new ItemStack(Ic2Items.HOPS, 4)),
                new ItemStack(Ic2Items.BLACK_STUFF_MUG),
                "jei.ic2.barrel.recipe.black_stuff.duration",
                "jei.ic2.barrel.recipe.black_stuff.ratio"));

    for (BoozeDef def : defs) {
      registry.addRecipe(
          new BoozeBarrelEmiRecipe(
              ResourceLocation.fromNamespaceAndPath("ic2", "/booze_barrel/" + def.id()),
              toEmiIngredient(waterContainers),
              toEmiIngredient(def.primary()),
              toEmiIngredient(def.hops()),
              toEmiIngredient(taps),
              EmiStack.of(emptyMug),
              EmiStack.of(def.output()),
              Component.translatable(def.durationKey()),
              Component.translatable(def.ratioKey())));
    }
  }

  private static void registerMatterFabricator(EmiRegistry registry, RecipeManager recipeManager) {
    ItemStack uuItem = new ItemStack(Ic2Items.UU_MATTER);
    ItemStack uuCell = new ItemStack(Ic2Items.UU_MATTER_CELL);
    ItemStack emptyCell = new ItemStack(Ic2Items.EMPTY_CELL);
    FluidStack uuFluid = new FluidStack(Ic2Fluids.UU_MATTER.still(), 1000);
    int idx = 0;

    registry.addRecipe(
        new MatterFabricatorEmiRecipe(
            syntheticId(MATTER_FABRICATOR, null, idx++),
            EmiStack.EMPTY,
            emptyCell,
            List.of(uuItem, uuCell),
            uuFluid,
            "0",
            "1,000,000 EU"));
    registry.addRecipe(
        new MatterFabricatorEmiRecipe(
            syntheticId(MATTER_FABRICATOR, null, idx++),
            EmiStack.of(Ic2Items.SCRAP),
            emptyCell,
            List.of(uuItem, uuCell),
            uuFluid,
            "+5,000",
            "200,000 EU"));
    registry.addRecipe(
        new MatterFabricatorEmiRecipe(
            syntheticId(MATTER_FABRICATOR, null, idx++),
            EmiStack.of(Ic2Items.SCRAP_BOX),
            emptyCell,
            List.of(uuItem, uuCell),
            uuFluid,
            "+45,000",
            "200,000 EU"));

    for (var holder : recipeManager.getAllRecipesFor(Ic2RecipeTypes.MATTER_FABRICATOR)) {
      List<ItemStack> matching = holder.value().recipe().getInput().getInputs();
      if (!matching.isEmpty()) {
        ItemStack first = matching.get(0);
        if (!first.is(Ic2Items.SCRAP) && !first.is(Ic2Items.SCRAP_BOX)) {
          int amp = holder.value().recipe().getOutput();
          registry.addRecipe(
              new MatterFabricatorEmiRecipe(
                  syntheticId(MATTER_FABRICATOR, holder.id(), idx++),
                  toEmiIngredient(matching),
                  emptyCell,
                  List.of(uuItem, uuCell),
                  uuFluid,
                  "+" + String.format(Locale.US, "%,d", amp),
                  "200,000 EU"));
        }
      }
    }
  }

  private static void registerElectrolyzer(EmiRegistry registry) {
    if (Recipes.electrolyzer == null) {
      TileEntityElectrolyzer.init();
    }
    if (Recipes.electrolyzer == null) {
      return;
    }
    int idx = 0;
    for (Map.Entry<Fluid, IElectrolyzerRecipeManager.ElectrolyzerRecipe> entry :
        Recipes.electrolyzer.getRecipeMap().entrySet()) {
      IElectrolyzerRecipeManager.ElectrolyzerRecipe rec = entry.getValue();
      FluidStack inFluid = new FluidStack(entry.getKey(), rec.inputAmount());
      List<FluidStack> outFluids = new ArrayList<>();
      for (IElectrolyzerRecipeManager.ElectrolyzerOutput out : rec.outputs()) {
        outFluids.add(new FluidStack(out.fluid(), out.fluidAmount()));
      }
      registry.addRecipe(
          new ElectrolyzerEmiRecipe(
              syntheticId(ELECTROLYZER, null, idx++),
              inFluid,
              outFluids,
              rec.EUaTick(),
              rec.ticksNeeded()));
    }
  }

  private static void registerInfoRecipes(EmiRegistry registry) {
    registry.addRecipe(
        new EmiInfoRecipe(
            List.of(
                EmiStack.of(Ic2Items.UU_MATTER),
                EmiStack.of(Ic2Items.UU_MATTER_CELL),
                EmiStack.of(Ic2Blocks.MATTER_GENERATOR)),
            List.of(Component.translatable("jei.ic2.matter_generator.desc")),
            ResourceLocation.fromNamespaceAndPath("ic2", "/info/matter_generator")));
    registry.addRecipe(
        new EmiInfoRecipe(
            List.of(EmiStack.of(Ic2Items.HOPS)),
            List.of(Component.translatable("jei.ic2.hops.desc")),
            ResourceLocation.fromNamespaceAndPath("ic2", "/info/hops")));
    registry.addRecipe(
        new EmiInfoRecipe(
            List.of(EmiStack.of(Ic2Blocks.BARREL)),
            List.of(Component.translatable("jei.ic2.barrel.desc")),
            ResourceLocation.fromNamespaceAndPath("ic2", "/info/barrel")));
    registry.addRecipe(
        new EmiInfoRecipe(
            List.of(
                EmiStack.of(Ic2Items.BEER_MUG),
                EmiStack.of(Ic2Items.ALE_MUG),
                EmiStack.of(Ic2Items.DRAGON_BLOOD_MUG),
                EmiStack.of(Ic2Items.YOUNGSTER_MUG),
                EmiStack.of(Ic2Items.BREW_MUG),
                EmiStack.of(Ic2Items.BLACK_STUFF_MUG),
                EmiStack.of(Ic2Items.RUM_MUG)),
            List.of(Component.translatable("jei.ic2.booze_mugs.desc")),
            ResourceLocation.fromNamespaceAndPath("ic2", "/info/booze_mugs")));
    registry.addRecipe(
        new EmiInfoRecipe(
            List.of(
                EmiStack.of(Ic2Items.CROP_STICK),
                EmiStack.of(Ic2Items.CROP_SEED_BACK),
                EmiStack.of(Ic2Items.CROPNALYZER),
                EmiStack.of(Ic2Items.WEEDING_TROWEL),
                EmiStack.of(Ic2Items.COFFEE_BEANS),
                EmiStack.of(Ic2Items.HOPS),
                EmiStack.of(Ic2Items.TERRA_WART),
                EmiStack.of(Ic2Items.WEED)),
            List.of(Component.translatable("ic2.jei.crops.desc")),
            ResourceLocation.fromNamespaceAndPath("ic2", "/info/crops")));
  }

  private static EmiRecipeCategory blockCategory(String id, Block block) {
    return namedCategory(id, block, new ItemStack(block.asItem()).getHoverName());
  }

  private static EmiRecipeCategory namedCategory(String path, Block iconBlock, Component title) {
    ResourceLocation id = ResourceLocation.fromNamespaceAndPath("ic2", path);
    EmiRenderable icon = EmiStack.of(iconBlock);
    return new EmiRecipeCategory(id, icon) {
      @Override
      public Component getName() {
        return title;
      }
    };
  }

  private static ResourceLocation syntheticId(
      EmiRecipeCategory category, ResourceLocation recipeId, int index) {
    String suffix =
        recipeId != null
            ? recipeId.getNamespace() + "/" + recipeId.getPath() + "/" + index
            : String.valueOf(index);
    return ResourceLocation.fromNamespaceAndPath(
        "ic2", "/" + category.getId().getPath() + "/" + suffix);
  }

  private static EmiIngredient toEmiIngredient(List<ItemStack> stacks) {
    if (stacks == null || stacks.isEmpty()) {
      return EmiStack.EMPTY;
    }
    if (stacks.size() == 1) {
      return EmiStack.of(stacks.get(0));
    }
    List<EmiIngredient> list = new ArrayList<>(stacks.size());
    for (ItemStack s : stacks) {
      if (!s.isEmpty()) {
        list.add(EmiStack.of(s));
      }
    }
    return list.isEmpty() ? EmiStack.EMPTY : EmiIngredient.of(list);
  }

  private static EmiStack toFluidEmiStack(Ic2FluidStack stack) {
    return NeoForgeEmiStack.of(new FluidStack(stack.getFluid(), stack.getAmountMb()));
  }

  private static final class BasicMachineEmiRecipe extends BasicEmiRecipe {
    BasicMachineEmiRecipe(
        EmiRecipeCategory category,
        ResourceLocation id,
        EmiIngredient input,
        List<ItemStack> rawOutputs) {
      super(category, id, Math.max(76, 54 + rawOutputs.size() * 20 + 2), 26);
      this.inputs.add(input);
      for (ItemStack out : rawOutputs) {
        if (!out.isEmpty()) {
          this.outputs.add(EmiStack.of(out));
        }
      }
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
      widgets.addSlot(this.inputs.get(0), 4, 4);
      widgets.addFillingArrow(26, 5, 2000);
      int x = 54;
      for (EmiStack out : this.outputs) {
        widgets.addSlot(out, x, 4).recipeContext(this);
        x += 20;
      }
    }
  }

  private static final class CannerBottleEmiRecipe extends BasicEmiRecipe {
    CannerBottleEmiRecipe(
        ResourceLocation id, EmiIngredient container, EmiIngredient fill, ItemStack output) {
      super(CANNER_BOTTLE, id, 96, 26);
      this.inputs.add(container);
      this.inputs.add(fill);
      this.outputs.add(EmiStack.of(output));
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
      widgets.addSlot(this.inputs.get(0), 4, 4);
      widgets.addSlot(this.inputs.get(1), 24, 4);
      widgets.addFillingArrow(46, 5, 2000);
      widgets.addSlot(this.outputs.get(0), 74, 4).recipeContext(this);
    }
  }

  private static final class CannerEnrichEmiRecipe extends BasicEmiRecipe {
    private final int inCapacity;
    private final int outCapacity;

    CannerEnrichEmiRecipe(
        ResourceLocation id, EmiStack fluidIn, EmiIngredient additive, EmiStack fluidOut) {
      super(CANNER_ENRICH, id, 96, 26);
      this.inCapacity = Math.max(1000, (int) fluidIn.getAmount());
      this.outCapacity = Math.max(1000, (int) fluidOut.getAmount());
      this.inputs.add(fluidIn);
      this.inputs.add(additive);
      this.outputs.add(fluidOut);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
      widgets.addTank(this.inputs.get(0), 4, 4, 18, 18, this.inCapacity);
      widgets.addSlot(this.inputs.get(1), 24, 4);
      widgets.addFillingArrow(46, 5, 2000);
      widgets.addTank(this.outputs.get(0), 74, 4, 18, 18, this.outCapacity).recipeContext(this);
    }
  }

  private static final class CannerBottleLiquidEmiRecipe extends BasicEmiRecipe {
    private final int inCapacity;

    CannerBottleLiquidEmiRecipe(
        ResourceLocation id, EmiStack fluidIn, EmiStack emptyContainer, EmiStack filledContainer) {
      super(CANNER_BOTTLE_LIQUID, id, 96, 26);
      this.inCapacity = Math.max(1000, (int) fluidIn.getAmount());
      this.inputs.add(fluidIn);
      this.inputs.add(emptyContainer);
      this.outputs.add(filledContainer);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
      widgets.addTank(this.inputs.get(0), 4, 4, 18, 18, this.inCapacity);
      widgets.addSlot(this.inputs.get(1), 24, 4);
      widgets.addFillingArrow(46, 5, 2000);
      widgets.addSlot(this.outputs.get(0), 74, 4).recipeContext(this);
    }
  }

  private static final class CannerEmptyLiquidEmiRecipe extends BasicEmiRecipe {
    private final int outCapacity;

    CannerEmptyLiquidEmiRecipe(
        ResourceLocation id,
        EmiStack filledContainer,
        List<ItemStack> drainedContainers,
        EmiStack fluidOut) {
      super(
          CANNER_EMPTY_LIQUID, id, Math.max(96, 54 + (drainedContainers.size() + 1) * 20 + 2), 26);
      this.outCapacity = Math.max(1000, (int) fluidOut.getAmount());
      this.inputs.add(filledContainer);
      for (ItemStack drained : drainedContainers) {
        this.outputs.add(EmiStack.of(drained));
      }
      this.outputs.add(fluidOut);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
      widgets.addSlot(this.inputs.get(0), 4, 4);
      widgets.addFillingArrow(26, 5, 2000);
      int x = 54;
      for (int i = 0; i < this.outputs.size() - 1; i++) {
        widgets.addSlot(this.outputs.get(i), x, 4).recipeContext(this);
        x += 20;
      }
      widgets
          .addTank(this.outputs.get(this.outputs.size() - 1), x, 4, 18, 18, this.outCapacity)
          .recipeContext(this);
    }
  }

  private static final class BoozeBarrelEmiRecipe extends BasicEmiRecipe {
    private final EmiIngredient water;
    private final EmiIngredient primary;
    private final EmiIngredient hops;
    private final EmiIngredient tap;
    private final EmiStack emptyMug;
    private final Component durationText;
    private final Component ratioText;

    BoozeBarrelEmiRecipe(
        ResourceLocation id,
        EmiIngredient water,
        EmiIngredient primary,
        EmiIngredient hops,
        EmiIngredient tap,
        EmiStack emptyMug,
        EmiStack output,
        Component durationText,
        Component ratioText) {
      super(BOOZE_BARREL, id, 160, 54);
      this.water = water;
      this.primary = primary;
      this.hops = hops;
      this.tap = tap;
      this.emptyMug = emptyMug;
      this.durationText = durationText;
      this.ratioText = ratioText;
      this.inputs.add(water);
      this.inputs.add(primary);
      if (!hops.isEmpty()) {
        this.inputs.add(hops);
      }
      this.inputs.add(tap);
      this.inputs.add(emptyMug);
      this.outputs.add(output);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
      widgets.addSlot(this.water, 4, 4);
      widgets.addSlot(this.primary, 24, 4);
      widgets.addSlot(this.hops, 44, 4);
      widgets.addSlot(this.tap, 64, 4);
      widgets.addSlot(this.emptyMug, 84, 4);
      widgets.addFillingArrow(106, 5, 2000);
      widgets.addSlot(this.outputs.get(0), 134, 4).recipeContext(this);
      widgets.addText(this.durationText, 4, 28, 0xFF404040, false);
      widgets.addText(this.ratioText, 4, 40, 0xFF404040, false);
    }
  }

  private static final class MatterFabricatorEmiRecipe extends BasicEmiRecipe {
    private final EmiIngredient amplifier;
    private final EmiStack emptyCell;
    private final EmiStack fluidOut;
    private final String ampText;
    private final String euText;

    MatterFabricatorEmiRecipe(
        ResourceLocation id,
        EmiIngredient amplifier,
        ItemStack emptyCell,
        List<ItemStack> itemOutputs,
        FluidStack fluidOut,
        String ampText,
        String euText) {
      super(MATTER_FABRICATOR, id, 136, 44);
      this.amplifier = amplifier;
      this.emptyCell = EmiStack.of(emptyCell);
      this.fluidOut = NeoForgeEmiStack.of(fluidOut);
      this.ampText = ampText;
      this.euText = euText;
      if (!amplifier.isEmpty()) {
        this.inputs.add(amplifier);
      }
      this.inputs.add(this.emptyCell);
      for (ItemStack out : itemOutputs) {
        this.outputs.add(EmiStack.of(out));
      }
      this.outputs.add(this.fluidOut);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
      widgets.addSlot(this.amplifier, 4, 4);
      widgets.addSlot(this.emptyCell, 24, 4);
      widgets.addFillingArrow(46, 5, 2000);
      widgets.addSlot(this.outputs.get(0), 74, 4).recipeContext(this);
      widgets.addSlot(this.outputs.get(1), 94, 4).recipeContext(this);
      widgets.addTank(this.fluidOut, 114, 4, 18, 18, 1000).recipeContext(this);
      widgets.addText(
          Component.literal("Amp: " + this.ampText + " | " + this.euText),
          4,
          28,
          0xFF404040,
          false);
    }
  }

  private static final class ElectrolyzerEmiRecipe extends BasicEmiRecipe {
    private final int euPerTick;
    private final int ticks;
    private final int inCapacity;

    ElectrolyzerEmiRecipe(
        ResourceLocation id,
        FluidStack inFluid,
        List<FluidStack> outFluids,
        int euPerTick,
        int ticks) {
      super(ELECTROLYZER, id, Math.max(120, 54 + outFluids.size() * 20 + 2), 42);
      this.euPerTick = euPerTick;
      this.ticks = ticks;
      this.inCapacity = Math.max(1000, inFluid.getAmount());
      this.inputs.add(NeoForgeEmiStack.of(inFluid));
      for (FluidStack out : outFluids) {
        this.outputs.add(NeoForgeEmiStack.of(out));
      }
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
      widgets.addTank(this.inputs.get(0), 4, 4, 18, 18, this.inCapacity);
      widgets.addFillingArrow(26, 5, 2000);
      int x = 54;
      for (EmiStack out : this.outputs) {
        widgets
            .addTank(out, x, 4, 18, 18, Math.max(1000, (int) out.getAmount()))
            .recipeContext(this);
        x += 20;
      }
      widgets.addText(
          Component.literal((this.euPerTick * this.ticks) + " EU (" + this.euPerTick + " EU/t)"),
          4,
          28,
          0xFF404040,
          false);
    }
  }

  private static final class CropBreedingEmiRecipe extends BasicEmiRecipe {
    private final CropCard result;

    CropBreedingEmiRecipe(ResourceLocation id, CropBreedingHelper.BreedingRecipe recipe) {
      super(CROP_BREEDING, id, 142, 50);
      this.result = recipe.result();
      this.inputs.add(EmiStack.of(recipe.parent1Stack()));
      this.inputs.add(EmiStack.of(recipe.parent2Stack()));
      this.outputs.add(EmiStack.of(recipe.resultStack()));
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
      widgets.addText(
          Component.translatable("jei.ic2.crop_breeding.tier", this.result.getProperties().tier()),
          55,
          4,
          0xFF404040,
          false);

      widgets.addSlot(this.inputs.get(0), 10, 16);
      widgets.addText(Component.literal("->"), 39, 20, 0xFF404040, false);
      widgets.addSlot(this.outputs.get(0), 62, 16).recipeContext(this);
      widgets.addText(Component.literal("<-"), 92, 20, 0xFF404040, false);
      widgets.addSlot(this.inputs.get(1), 114, 16);

      widgets.addText(
          Component.translatable("jei.ic2.crop_breeding.hint"), 16, 38, 0xFF555555, false);
    }
  }
}
