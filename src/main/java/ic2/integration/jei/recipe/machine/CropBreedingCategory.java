package ic2.integration.jei.recipe.machine;

import ic2.api.crops.CropCard;
import ic2.core.ref.Ic2Items;
import ic2.integration.jeirei.CropBreedingHelper;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class CropBreedingCategory implements IRecipeCategory<CropBreedingHelper.BreedingRecipe> {
  private final RecipeType<CropBreedingHelper.BreedingRecipe> recipeType;
  private final IDrawable icon;
  private final IDrawable slotDrawable;

  public CropBreedingCategory(
      RecipeType<CropBreedingHelper.BreedingRecipe> recipeType, IGuiHelper guiHelper) {
    this.recipeType = recipeType;
    this.icon = guiHelper.createDrawableItemStack(new ItemStack(Ic2Items.CROP_STICK));
    this.slotDrawable = guiHelper.getSlotDrawable();
  }

  @Override
  public @NotNull RecipeType<CropBreedingHelper.BreedingRecipe> getRecipeType() {
    return this.recipeType;
  }

  @Override
  public @NotNull Component getTitle() {
    return Component.translatable("jei.ic2.crop_breeding");
  }

  @Override
  public int getWidth() {
    return 142;
  }

  @Override
  public int getHeight() {
    return 50;
  }

  @Override
  public IDrawable getIcon() {
    return this.icon;
  }

  @Override
  public void setRecipe(
      @NotNull IRecipeLayoutBuilder builder,
      @NotNull CropBreedingHelper.BreedingRecipe recipe,
      @NotNull IFocusGroup focuses) {
    builder
        .addSlot(RecipeIngredientRole.INPUT, 11, 17)
        .setBackground(this.slotDrawable, -1, -1)
        .addItemStack(recipe.parent1Stack());

    builder
        .addSlot(RecipeIngredientRole.OUTPUT, 63, 17)
        .setBackground(this.slotDrawable, -1, -1)
        .addItemStack(recipe.resultStack());

    builder
        .addSlot(RecipeIngredientRole.INPUT, 115, 17)
        .setBackground(this.slotDrawable, -1, -1)
        .addItemStack(recipe.parent2Stack());
  }

  @Override
  public void draw(
      @NotNull CropBreedingHelper.BreedingRecipe recipe,
      @NotNull IRecipeSlotsView recipeSlotsView,
      @NotNull GuiGraphics guiGraphics,
      double mouseX,
      double mouseY) {
    Font font = Minecraft.getInstance().font;
    CropCard result = recipe.result();
    Component tierText =
        Component.translatable("jei.ic2.crop_breeding.tier", result.getProperties().tier());
    guiGraphics.drawString(
        font, tierText, (this.getWidth() - font.width(tierText)) / 2, 4, 0xFF404040, false);

    guiGraphics.drawString(font, "->", 39, 21, 0xFF404040, false);
    guiGraphics.drawString(font, "<-", 92, 21, 0xFF404040, false);

    Component hint = Component.translatable("jei.ic2.crop_breeding.hint");
    int hintX = Math.max(4, (this.getWidth() - font.width(hint)) / 2);
    guiGraphics.drawString(font, hint, hintX, 38, 0xFF555555, false);
  }
}
