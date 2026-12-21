package ic2.integration.jeirei;

import ic2.api.crops.CropCard;
import ic2.api.crops.Crops;
import ic2.core.crop.Ic2Crops;
import ic2.core.item.ItemCropSeed;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * Computes IC2 crop crossbreeding pairs for JEI and EMI using {@link TileEntityCrop}'s exact
 * {@code calculateRatioFor} weight formula.
 */
public final class CropBreedingHelper {

  private CropBreedingHelper() {}

  public record BreedingRecipe(
      CropCard parent1,
      CropCard parent2,
      CropCard result,
      ItemStack parent1Stack,
      ItemStack parent2Stack,
      ItemStack resultStack) {}

  public static List<BreedingRecipe> getBreedingRecipes() {
    List<CropCard> allCrops =
        Crops.instance.getCrops().stream()
            .filter(c -> c != null && c != Ic2Crops.weed)
            .sorted(Comparator.comparingInt((CropCard c) -> c.getProperties().tier()).thenComparing(CropCard::getId))
            .toList();

    List<BreedingRecipe> recipes = new ArrayList<>();
    for (CropCard target : allCrops) {
      List<CropCard> rankedParents =
          allCrops.stream()
              .filter(p -> p != target && calculateRatioFor(target, p) > 0)
              .sorted(
                  Comparator.comparingInt((CropCard p) -> calculateRatioFor(target, p))
                      .reversed()
                      .thenComparingInt(p -> p.getProperties().tier())
                      .thenComparing(CropCard::getId))
              .toList();

      if (rankedParents.isEmpty()) {
        continue;
      }

      CropCard parent1 = rankedParents.get(0);
      CropCard parent2 = rankedParents.size() > 1 ? rankedParents.get(1) : parent1;

      recipes.add(
          new BreedingRecipe(
              parent1,
              parent2,
              target,
              ItemCropSeed.generateItemStackFromValues(parent1, 1, 1, 1, 4),
              ItemCropSeed.generateItemStackFromValues(parent2, 1, 1, 1, 4),
              ItemCropSeed.generateItemStackFromValues(target, 1, 1, 1, 4)));
    }
    return recipes;
  }

  /** Mirrors {@code TileEntityCrop#calculateRatioFor(CropCard, CropCard)}. */
  public static int calculateRatioFor(CropCard newCrop, CropCard oldCrop) {
    if (newCrop == oldCrop) {
      return 500;
    }

    int value = 0;
    int[] propOld = oldCrop.getProperties().getAllProperties();
    int[] propNew = newCrop.getProperties().getAllProperties();

    for (int i = 0; i < 5; i++) {
      int delta = Math.abs(propOld[i] - propNew[i]);
      value += -delta + 2;
    }

    for (String attributeNew : newCrop.getAttributes()) {
      for (String attributeOld : oldCrop.getAttributes()) {
        if (attributeNew.equalsIgnoreCase(attributeOld)) {
          value += 5;
        }
      }
    }

    int diff = newCrop.getProperties().tier() - oldCrop.getProperties().tier();
    if (diff > 1) {
      value -= 2 * diff;
    }
    if (diff < -3) {
      value -= -diff;
    }

    return Math.max(value, 0);
  }
}
