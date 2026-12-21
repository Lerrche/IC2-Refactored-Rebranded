# IC2 Refactored — Clean Modding Tutorial (NeoForge 1.21.1)

A concise, practical guide to building add-ons for **IndustrialCraft 2: Refactored (`1.4.3`)** on **Minecraft 1.21.1 / NeoForge `21.1.234`**.

> For full code examples and deep dives, see [addon-development-guide.md](addon-development-guide.md), [api-reference.md](api-reference.md), and [`ExampleAddonMod.java`](../src/test/java/ic2/api/example/ExampleAddonMod.java).

---

## 1. Prerequisites

- **Java 21** (make sure `JAVA_HOME` points to JDK 21)
- **Minecraft 1.21.1**
- **NeoForge `21.1.234`** (or matching `neo_version` in `gradle.properties`)
- The **IC2 Refactored JAR** (from GitHub Releases or built locally via `.\gradlew.bat assemble`)

---

## 2. Project Setup

### `build.gradle`

If you publish IC2R to your local Maven (`.\gradlew.bat publishToMavenLocal`) or place the JAR in `libs/`:

```gradle
repositories {
    mavenLocal()
    // or:
    // flatDir { dirs 'libs' }
}

dependencies {
    implementation "me.lerche.ic2r.core:ic2r:1.4.3"
    // or with flatDir:
    // implementation name: 'ic2-neoforge-1.4.3'
}
```

### `src/main/resources/META-INF/neoforge.mods.toml`

Declare `ic2` as a required dependency:

```toml
[[dependencies.yourmodid]]
    modId = "ic2"
    type = "required"
    versionRange = "[1.4.3,)"
    ordering = "AFTER"
    side = "BOTH"
```

---

## 3. Registering Content with `Ic2AddonContent`

Instead of managing separate `DeferredRegister` instances for blocks, items, block entities, and menus, use `Ic2AddonContent`:

```java
@Mod("myic2addon")
public class MyAddon {
    public static final String MOD_ID = "myic2addon";
    public static final Ic2AddonContent CONTENT = new Ic2AddonContent(MOD_ID);

    public MyAddon(IEventBus modEventBus) {
        CONTENT.register(modEventBus);
        modEventBus.addListener(this::registerCapabilities);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Register FE bridge for any AddonEnergyBlockEntity / Machine / Generator / Storage
        // AddonEnergyCapabilities.registerEnergyStorage(event, MY_MACHINE_BE.get());
    }
}
```

---

## 4. Core Building Blocks (`ic2.api.*`)

Stick to `ic2.api.*` so your add-on stays clean and maintainable:

| Goal | Class / Helper | Chapter |
|---|---|---|
| Wrenchable machine/battery block | `AddonWrenchableBlock` | [machines.md](guides/machines.md) |
| EU-consuming processing machine | `AddonMachineBlockEntity` | [machines.md](guides/machines.md) |
| Fuel / solar generator (`litWhenActive`) | `AddonGeneratorBlockEntity` | [generators.md](guides/generators.md) |
| Battery storage block | `AddonEnergyStorageBlockEntity` | [storage.md](guides/storage.md) |
| Electric tool / weapon | `AddonElectricTool` + `ElectricItem.manager` | [tools.md](guides/tools.md) |
| Electric armor / jetpack | `AddonElectricArmor` | [armor.md](guides/armor.md) |
| Machine upgrade item | `AddonUpgradeItem` | [upgrades.md](guides/upgrades.md) |
| Machine recipes (DataGen / JSON) | `AddonRecipeBuilder` | [recipes.md](guides/recipes.md) |
| Fluid pipes & pump covers | `TransportPipeBlock`, `ItemPumpCover` | [pipes.md](guides/pipes.md) |

---

## 5. Custom Recipes (Macerator, Compressor, Extractor, etc.)

- **Java Add-ons**: Use `AddonRecipeBuilder` in data generation ([recipes.md](guides/recipes.md)).
- **Modpacks (No Java)**: Use **KubeJS / IndustrialJS** JSON scripts ([IndustrialJS_Guide.md](IndustrialJS_Guide.md)).
- **Recipe Viewers**: Both **JEI** (`Ic2JeiPlugin`) and **EMI** (`Ic2EmiPlugin`) automatically pick up standard IC2 machine recipes from `RecipeManager`.

---

## 6. Crops & Compatibility Notes

- Register custom crops via `Crops.instance.registerCrop(...)` and optional direct starter seeds via `Crops.instance.registerBaseSeed(...)`.
- Registered crops automatically appear as **Seed Bags** in the Farming creative tab, **JEI**, and **EMI**, and are included in the **Crop Cross-Breeding** viewer (`CropBreedingHelper` calculates top parent pairs using `calculateRatioFor`).
- Always handle fluid container items with a **single-item copy** (`stack.copyWithCount(1)`) when calling `FluidHandler.drainMb` / `fillMb`, because `ItemClassicCell` requires stack size `1`.

---

## 7. Building & Testing

From the repository root on Windows PowerShell:

```powershell
# Point to JDK 21 if a newer JDK is on PATH
$env:JAVA_HOME = "$env:USERPROFILE\.gradle\jdks\eclipse_adoptium-21-amd64-windows.2"

# Format and build
.\gradlew.bat spotlessApply
.\gradlew.bat assemble

# Run dev client
.\gradlew.bat runClient
```

The built mod JAR is written to `build/libs/ic2-neoforge-1.4.3.jar` (ignore `-sources.jar` and `-javadoc.jar` when distributing).
