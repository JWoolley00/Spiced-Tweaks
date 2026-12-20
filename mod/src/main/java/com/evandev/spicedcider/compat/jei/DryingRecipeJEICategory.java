package com.evandev.spicedcider.compat.jei;

import com.evandev.spicedcider.registry.ModBlocks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import com.evandev.spicedcider.recipe.DryingRecipe;

import java.math.BigDecimal;
import java.util.Arrays;

public class DryingRecipeJEICategory implements IRecipeCategory<RecipeHolder<DryingRecipe>> {
    private static final int WIDTH = 176;
    private static final int HEIGHT = 88;
    private static final int CENTER_X = WIDTH / 2;
    private static final int INPUT_X = 18;
    private static final int INPUT_Y = 21;
    private static final int AGENT_Y = 53;
    private static final int OUTPUT_X = 142;
    private static final int OUTPUT_Y = 37;
    private static final String LANG = "emi.spicedcider.tanning";

    private final IDrawable icon;
    private final IDrawable slot;
    private final DryingRackJEIDrawable rack;

    public DryingRecipeJEICategory(IGuiHelper guiHelper) {
        ItemStack rackStack = new ItemStack(ModBlocks.TANNING_RACK.get());
        this.icon = guiHelper.createDrawableItemStack(rackStack);
        this.slot = guiHelper.getSlotDrawable();
        this.rack = new DryingRackJEIDrawable(rackStack);
    }

    @Override
    public RecipeType<RecipeHolder<DryingRecipe>> getRecipeType() {
        return SpicedCiderJEIPlugin.DRYING;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("emi.category.spicedcider.tanning");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<DryingRecipe> holder, IFocusGroup focuses) {
        DryingRecipe recipe = holder.value();
        builder.addSlot(RecipeIngredientRole.INPUT, INPUT_X, inputY(recipe))
                .setBackground(slot, -1, -1)
                .addItemStacks(Arrays.stream(recipe.ingredient().getItems())
                        .map(stack -> stack.copyWithCount(recipe.count()))
                        .toList());
        recipe.agent().ifPresent(agent ->
                builder.addSlot(RecipeIngredientRole.INPUT, INPUT_X, AGENT_Y)
                        .setBackground(slot, -1, -1)
                        .addIngredients(agent)
                        .addRichTooltipCallback((view, tooltip) -> {
                            if (recipe.consume()) {
                                tooltip.add(Component.translatable(LANG + ".agent.consumed").withStyle(ChatFormatting.RED));
                            } else {
                                view.getDisplayedIngredient(VanillaTypes.ITEM_STACK)
                                        .filter(ItemStack::isDamageableItem)
                                        .ifPresent(stack -> tooltip.add(Component.translatable( LANG + ".agent.damage", recipe.damage()).withStyle(ChatFormatting.GOLD)));
                            }
                        }));

        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, OUTPUT_Y)
                .setBackground(slot, -1, -1)
                .addItemStack(recipe.result().copy());
    }

    @Override
    public void draw(RecipeHolder<DryingRecipe> holder, IRecipeSlotsView slots,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        DryingRecipe recipe = holder.value();
        rack.draw(graphics, CENTER_X - rack.getWidth() / 2, 4);
        drawArrow(graphics, 40, inputY(recipe) + 7, 55);
        if (recipe.agent().isPresent()) {
            drawArrow(graphics, 40, AGENT_Y + 7, 55);
        }
        drawArrow(graphics, 119, OUTPUT_Y + 7, 136);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, RecipeHolder<DryingRecipe> holder,
                           IRecipeSlotsView slots, double mouseX, double mouseY) {
        if (mouseX >= 57 && mouseX < 119 && mouseY >= 4 && mouseY < HEIGHT) {
            tooltip.add(timeTooltip(holder.value()));
        }
    }

    private static int inputY(DryingRecipe recipe) {
        return recipe.agent().isPresent() ? INPUT_Y : OUTPUT_Y;
    }

    private static Component timeTooltip(DryingRecipe recipe) {
        int time = recipe.time();
        if (time == 1) {
            return Component.translatable(LANG + ".time.instant");
        }
        return Component.translatable(LANG + ".time", time / 20, time);
    }

    private static void drawArrow(GuiGraphics graphics, int left, int y, int right) {
        graphics.fill(left, y, right - 3, y + 2, 0xFF929292);
        for (int i = 0; i < 4; i++) {
            graphics.fill(right - 4 + i, y - 3 + i, right - 3 + i, y + 5 - i, 0xFF929292);
        }
    }
}
