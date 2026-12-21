# Compatibility & Integrations

## Target Platform

- **Minecraft**: `1.21.1`
- **NeoForge**: `21.1.234` (see root `gradle.properties`)
- **Java**: `21`
- **Mod Version**: `1.4.3` (`me.lerche.ic2r.core:ic2r:1.4.3`)

## Supported Mods & Optional Integrations

All integrations below are optional. The mod runs standalone with only Minecraft 1.21.1 and NeoForge.

| Mod | Version in `gradle.properties` | Integration Package / Notes |
|---|---|---|
| **JEI** | `19.27.0.343` | `ic2.integration.jei` — Machine categories, safe input-only transfer handlers, Crop Seed Bag subtypes, Crop Cross-Breeding. |
| **EMI** | `1.1.24+1.21.1+neoforge` | `ic2.integration.emi` — Native `@EmiEntrypoint` plugin with all IC2 machine categories, workstations, fluid tanks, Crop Seed Bags, and Crop Cross-Breeding. |
| **Jade** | `15.10.3+neoforge` | `ic2.integration.jade` — Block/machine HUD tooltips. |
| **Applied Energistics 2** | `19.2.17` | `ic2.integration.ae2` — Optional AE2 event integration. |
| **Create** | `6.0.10-280` | `ic2.integration.create` — Optional Create compatibility (`ponder 1.0.82`, `flywheel 1.0.6`). |
| **Curios API** | `9.5.1+1.21.1` | `ic2.integration.curios` — Optional Curios slot support. |
| **Dynamic Trees** | `1.7.2` | `ic2.integration.dynamictrees` — Optional rubber tree compatibility. |
| **Ad Astra** | Optional | `ic2.integration.adastra` — Optional Ad Astra compatibility. |
| **Farmer's Delight** | Optional | `ic2.integration.farmersdelight` — Optional Farmer's Delight compatibility. |
| **Mekanism / FE Mods** | `1.21.1-10.7.19.85` | Built-in Forge Energy bridge (`1 EU = 2 FE`). |
| **KubeJS / IndustrialJS** | Optional | Data-driven JSON balancing and recipe scripting (`docs/IndustrialJS_Guide.md`). |

## Worldgen & Ore Drop Config (`ic2-common.toml`)

Under `[worldgen]`:

- `enableLeadOre` (default `true`): Toggle Lead Ore world generation.
- `enableTinOre` (default `true`): Toggle Tin Ore world generation.
- `enableUraniumOre` (default `true`): Toggle Uranium Ore world generation.
- `dropOresAsBlocks` (default `true`): When `true`, Lead, Tin, Uranium (and Deepslate variants) drop as ore blocks. Set to `false` to drop raw ores (`raw_lead`, `raw_tin`, `raw_uranium`) while Silk Touch still drops the ore block.

## Public API vs Internals

- **Use `ic2.api.*` wherever possible**: `Ic2AddonContent`, `AddonWrenchableBlock`, `AddonMachineBlockEntity`, `AddonGeneratorBlockEntity`, `AddonEnergyStorageBlockEntity`, `AddonElectricTool`, `AddonUpgradeItem`, `AddonRecipeBuilder`, and `ElectricItem.manager`.
- **Avoid depending on `ic2.core.*` internals**: Internal classes may change between versions.

## Energy Interoperability (EU & FE)

IC2 Refactored includes a built-in bidirectional Forge Energy (FE) bridge:

- **Conversion Ratio**: `1 EU = 2 FE` (`1 FE = 0.5 EU`).
- Register FE capability support for add-on block entities via `AddonEnergyCapabilities.registerEnergyStorage(event, blockEntityType.get())`.

## Common Troubleshooting

- **Missing IC2 Classes**: Add `implementation "me.lerche.ic2r.core:ic2r:1.4.3"` (or a local Maven/flatDir reference to the GitHub release JAR) and declare `ic2` as a required dependency in `neoforge.mods.toml`.
- **Blocks/Items Missing**: Confirm `CONTENT.register(modEventBus)` is called in your `@Mod` constructor.
- **Wrench Not Rotating**: Register machine blocks with `CONTENT.registerWrenchableBlock(...)`.
- **Code Style / Build**: Run `.\gradlew.bat spotlessApply` before `.\gradlew.bat build` (use JDK 21).
