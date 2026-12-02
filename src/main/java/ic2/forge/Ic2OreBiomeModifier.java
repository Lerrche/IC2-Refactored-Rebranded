package ic2.forge;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ic2.core.init.IC2Config;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.world.BiomeGenerationSettingsBuilder;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Config-gated NeoForge {@link BiomeModifier} for IC2 ore features so modpack authors can enable or
 * disable lead, tin, and uranium world generation independently via {@link IC2Config.Worldgen}.
 */
public record Ic2OreBiomeModifier(
    HolderSet<Biome> biomes,
    HolderSet<PlacedFeature> leadFeatures,
    HolderSet<PlacedFeature> tinFeatures,
    HolderSet<PlacedFeature> uraniumFeatures,
    GenerationStep.Decoration step)
    implements BiomeModifier {

  public static final DeferredRegister<MapCodec<? extends BiomeModifier>> biomeModifierSerializers =
      DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, "ic2");

  public static final MapCodec<Ic2OreBiomeModifier> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Biome.LIST_CODEC.fieldOf("biomes").forGetter(Ic2OreBiomeModifier::biomes),
                      PlacedFeature.LIST_CODEC
                          .fieldOf("lead_features")
                          .forGetter(Ic2OreBiomeModifier::leadFeatures),
                      PlacedFeature.LIST_CODEC
                          .fieldOf("tin_features")
                          .forGetter(Ic2OreBiomeModifier::tinFeatures),
                      PlacedFeature.LIST_CODEC
                          .fieldOf("uranium_features")
                          .forGetter(Ic2OreBiomeModifier::uraniumFeatures),
                      GenerationStep.Decoration.CODEC
                          .fieldOf("step")
                          .forGetter(Ic2OreBiomeModifier::step))
                  .apply(instance, Ic2OreBiomeModifier::new));

  public static final DeferredHolder<
          MapCodec<? extends BiomeModifier>, MapCodec<Ic2OreBiomeModifier>>
      ADD_ORES = biomeModifierSerializers.register("add_ores", () -> CODEC);

  @Override
  public void modify(
      Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
    if (phase != Phase.ADD || !this.biomes.contains(biome)) {
      return;
    }
    BiomeGenerationSettingsBuilder generationSettings = builder.getGenerationSettings();
    if (isEnabled(IC2Config.worldgen.enableLeadOre)) {
      this.leadFeatures.forEach(holder -> generationSettings.addFeature(this.step, holder));
    }
    if (isEnabled(IC2Config.worldgen.enableTinOre)) {
      this.tinFeatures.forEach(holder -> generationSettings.addFeature(this.step, holder));
    }
    if (isEnabled(IC2Config.worldgen.enableUraniumOre)) {
      this.uraniumFeatures.forEach(holder -> generationSettings.addFeature(this.step, holder));
    }
  }

  private static boolean isEnabled(ModConfigSpec.BooleanValue flag) {
    return IC2Config.SPEC.isLoaded() ? flag.get() : flag.getDefault();
  }

  @Override
  public MapCodec<? extends BiomeModifier> codec() {
    return ADD_ORES.get();
  }
}
