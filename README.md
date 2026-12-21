![Project Logo](ic2logofix.png)

# IC2 Refactored (Rebranded)
An unofficial continuation of the IndustrialCraft 2 port for Minecraft 1.21.1 on NeoForge.

I started this project to build on the existing port with compatibility work, quality-of-life fixes, and a more approachable API for people who want to make add-ons. I did **not** create the original port and do not claim ownership of the original IC2 code or assets.

Taken off from CurseForge due official IC2 Dev Team's request. Releases and source code are hosted exclusively on GitHub.

## Compatible Mods & Integrations

All integrations are optional unless noted otherwise. Versions listed below match `gradle.properties` in this repository.

| Mod | Version Tested / Targeted | What It Adds |
|---|---|---|
| **JEI** (Just Enough Items) | `19.27.0.343` | All IC2 machine categories, recipe transfer handlers, Crop Seed Bag subtypes, and **Crop Cross-Breeding** recipes. |
| **EMI** | `1.1.24+1.21.1+neoforge` | Native EMI plugin with all IC2 machine categories, workstations, fluid tank recipes, Crop Seed Bags, and **Crop Cross-Breeding** recipes. |
| **Jade** | `15.10.3+neoforge` | In-world tooltips for IC2 machines, energy storage, and crops. |
| **Applied Energistics 2 (AE2)** | `19.2.17` | Optional AE2 compatibility plugin. |
| **Create** | `6.0.10-280` | Optional Create integration (`ponder 1.0.82`, `flywheel 1.0.6`). |
| **Curios API** | `9.5.1+1.21.1` | Optional Curios slot integration for IC2 wearable items. |
| **Dynamic Trees** | `1.7.2` | Optional Dynamic Trees compatibility for rubber trees. |
| **Ad Astra** | Optional | Built-in integration package (`ic2.integration.adastra`). |
| **Farmer's Delight** | Optional | Built-in compatibility event handler (`ic2.integration.farmersdelight`). |
| **Mekanism / FE Tech Mods** | `1.21.1-10.7.19.85` | Automatic bidirectional **Forge Energy (FE)** bridge (`1 EU = 2 FE`). |
| **KubeJS / IndustrialJS** | Optional | JSON & script-based customization for recipes and balancing. |

## Documentation & Add-on Creation

- **[Clean Modding Tutorial](docs/modding-tutorial.md)**: Concise, step-by-step guide to setting up a NeoForge 1.21.1 add-on, registering content, adding recipes, and building.
- **[Complete Add-on Creation Guide](docs/addon-development-guide.md)**: Master guide for creating custom machines, generators, energy storage, electric tools, and recipes.
- **[Compatibility & Integrations](docs/compatibility.md)**: Full compatibility notes, FE bridge details, and troubleshooting.
- **[IndustrialJS & KubeJS Modpack Guide](https://lerrche.github.io/IC2-Refactored-Rebranded/kubejs/)**: Zero-code JSON customization & KubeJS scripting guide for custom recipes, machine energy outputs, and balancing.
- **[Online Web Documentation](https://lerrche.github.io/IC2-Refactored-Rebranded/)**: Full online docs and guides.
- **[Add-on API Reference](docs/api-reference.md)**: Concise index of all add-on API classes and helpers.
- **[Compilable Example Add-on](src/test/java/ic2/api/example/ExampleAddonMod.java)**: Live, fully working reference mod demonstrating blocks, tools, upgrades, and FE capabilities.

### Add-on Development Highlights
- **`Ic2AddonContent`**: 1-line registration for blocks, items, custom Creative Mode tabs, menus, and recipe types.
- **`AddonWrenchableBlock`**: Machine & battery block base with placement facing and IC2 Wrench rotation/dismantling.
- **`AddonMachineBlockEntity`**: EU-powered processing machine base with progress and operation tracking.
- **`AddonGeneratorBlockEntity` & `AddonEnergyStorageBlockEntity`**: Generator and battery bases with built-in Forge Energy (FE) bridge (`1 EU = 2 FE`).
- **`AddonElectricTool`**: Extensible electric tool base with automated discharge/charge management.
- **`AddonUpgradeItem`**: Fluent builder for creating machine upgrades (speed, storage, tier boost).
- **`AddonRecipeBuilder`**: Programmatic builder generating JSON recipes for all IC2 machine types (Macerator, Compressor, Centrifuge, Blast Furnace, etc.).

**[Read the IC2 Refactored Add-on API documentation](https://lerrche.github.io/IC2-Refactored-Rebranded/)**

The docs cover project setup, content registration, electric items, energy storage, generators, examples, and API notes. They're a work in progress, so check the actual source when something is marked experimental or incomplete.

## Requirements

- Minecraft 1.21.1
- NeoForge (use the version configured by this repository)
- Java 21

## Build from source

Run these commands from the repository root in PowerShell:

```powershell
.\gradlew.bat spotlessApply
.\gradlew.bat build
```

On Linux or macOS, use `./gradlew spotlessApply` followed by `./gradlew build`.

`spotlessApply` formats the source files according to the project's Spotless rules. It does not replace compilation or tests; `build` is still required. When the build succeeds, look in `build/libs/` for the generated JAR. Check the filename and use the normal mod JAR rather than a sources or development artifact if multiple JARs are present.

To launch the development client on Windows:

```powershell
.\gradlew.bat runClient
```

## Credits and ownership

- Original port: [neo-industrial-mc/IC2R](https://github.com/neo-industrial-mc/IC2R)
- IndustrialCraft 2 and its original developers.

This is an unofficial community project and is not affiliated with or endorsed by the original IndustrialCraft 2 developers. The original code, assets, and their applicable licensing/ownership notices remain distinct from my own changes. See [`LICENSE`](LICENSE) and the [original repository](https://github.com/neo-industrial-mc/IC2R) for licensing context.

## Contributing

Bug reports and practical add-on API examples are welcome. When reporting a build or runtime problem, include the Minecraft/NeoForge versions, the command you ran, the relevant error output, and steps to reproduce it.
