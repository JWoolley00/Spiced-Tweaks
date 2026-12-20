package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.recipe.DryingRecipe;
import com.evandev.spicedcider.registry.ModItems;
import com.evandev.spicedcider.registry.ModRecipeSerializers;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

public class TanningEmiRecipe extends BasicEmiRecipe {
    private static final int WIDTH = 176;
    private static final int HEIGHT = 88;
    private static final int CENTER_X = WIDTH / 2;
    private static final int INPUT_X = 18;
    private static final int INPUT_Y = 21;
    private static final int AGENT_Y = 53;
    private static final int OUTPUT_X = 142;
    private static final int OUTPUT_Y = 37;
    private static final int RACK_Y = 4;

    private static final String LANG = "emi.spicedcider.tanning";

    private final EmiIngredient hide;
    private final EmiIngredient agent;
    private final boolean hasAgent;
    private final boolean consume;
    private final int damage;
    private final int time;
    private final TanningRackEmiDrawable rack;

    private TanningEmiRecipe(EmiRecipeCategory category, RecipeHolder<DryingRecipe> holder) {
        super(category, holder.id(), WIDTH, HEIGHT);
        DryingRecipe recipe = holder.value();
        this.hide = EmiIngredient.of(recipe.ingredient(), recipe.count());
        this.agent = recipe.agent().map(EmiIngredient::of).orElse(EmiStack.EMPTY);
        this.hasAgent = recipe.agent().isPresent();
        this.consume = recipe.consume();
        this.damage = recipe.damage();
        this.time = recipe.time();

        EmiStack rackStack = EmiStack.of(ModItems.TANNING_RACK.get());
        this.rack = new TanningRackEmiDrawable(rackStack.getItemStack());

        this.inputs = hasAgent && consume ? List.of(hide, agent) : List.of(hide);
        this.catalysts = hasAgent && !consume ? List.of(rackStack, agent) : List.of(rackStack);
        this.outputs = List.of(EmiStack.of(recipe.result().copy()));
    }

    public static void register(EmiRegistry registry) {
        EmiStack rack = EmiStack.of(ModItems.TANNING_RACK.get());
        EmiRecipeCategory category = new EmiRecipeCategory(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "tanning"), rack);
        registry.addCategory(category);
        registry.addWorkstation(category, rack);
        for (RecipeHolder<DryingRecipe> holder : registry.getRecipeManager().getAllRecipesFor(ModRecipeSerializers.DRYING_TYPE.get())) {
            registry.addRecipe(new TanningEmiRecipe(category, holder));
        }
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int inputY = hasAgent ? INPUT_Y : OUTPUT_Y;
        widgets.addDrawable(CENTER_X - rack.getWidth() / 2, RACK_Y, rack.getWidth(), HEIGHT - RACK_Y,
                        (graphics, mouseX, mouseY, delta) -> rack.draw(graphics, 0, 0))
                .tooltipText(List.of(timeTooltip()));
        addArrow(widgets, 40, inputY + 7, 55);
        if (hasAgent) {
            addArrow(widgets, 40, AGENT_Y + 7, 55);
        }
        addArrow(widgets, 119, OUTPUT_Y + 7, 136);
        widgets.addSlot(hide, INPUT_X - 1, inputY - 1);
        if (hasAgent) {
            SlotWidget agentSlot = widgets.addSlot(agent, INPUT_X - 1, AGENT_Y - 1);
            addAgentTooltip(agentSlot);
        }
        widgets.addSlot(outputs.getFirst(), OUTPUT_X - 1, OUTPUT_Y - 1).recipeContext(this);
    }

    private void addAgentTooltip(SlotWidget slot) {
        if (consume) {
            slot.appendTooltip(Component.translatable(LANG + ".agent.consumed").withStyle(ChatFormatting.RED));
            return;
        }
        List<ItemStack> alternatives = agent.getEmiStacks().stream()
                .map(EmiStack::getItemStack)
                .filter(stack -> !stack.isEmpty())
                .toList();
        boolean anyDamageable = alternatives.stream().anyMatch(ItemStack::isDamageableItem);
        if (!anyDamageable) {
            return;
        }
        slot.appendTooltip(Component.translatable(LANG + ".agent.damage", damage).withStyle(ChatFormatting.GOLD));
    }

    private Component timeTooltip() {
        if (time == 1) {
            return Component.translatable(LANG + ".time.instant");
        }
        return Component.translatable(LANG + ".time", time / 20, time);
    }

    private static void addArrow(WidgetHolder widgets, int left, int y, int right) {
        int width = right - left;
        widgets.addDrawable(left, y - 3, width, 8, (graphics, mouseX, mouseY, delta) -> drawArrow(graphics, 0, 3, width));
    }

    private static void drawArrow(GuiGraphics graphics, int left, int y, int right) {
        graphics.fill(left, y, right - 3, y + 2, 0xFF929292);
        for (int i = 0; i < 4; i++) {
            graphics.fill(right - 4 + i, y - 3 + i, right - 3 + i, y + 5 - i, 0xFF929292);
        }
    }
}
