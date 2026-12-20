package com.evandev.spicedcider.compat.jei;

import com.mojang.blaze3d.vertex.PoseStack;
import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/**
 * Adapted from Create (MIT, Copyright (c) simibubi).
 */
public final class DryingRackJEIDrawable implements IDrawable {

    private static final int WIDTH = 62;
    private static final int HEIGHT = 70;
    private static final float SCALE = 3.5f;

    private final ItemStack stack;

    public DryingRackJEIDrawable(ItemStack stack) {
        this.stack = stack.copy();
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
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        int centerX = xOffset + WIDTH / 2;
        int centerY = yOffset + 32;

        drawEllipse(graphics, centerX, yOffset + 63, 21, 5, 0x18000000);
        drawEllipse(graphics, centerX, yOffset + 63, 17, 4, 0x24000000);
        drawEllipse(graphics, centerX, yOffset + 63, 12, 2, 0x20000000);

        PoseStack pose = graphics.pose();
        pose.pushPose();
        try {
            pose.translate(centerX, centerY, 0);
            pose.scale(SCALE, SCALE, 1.0f);
            graphics.renderFakeItem(stack, -8, -8);
        } finally {
            pose.popPose();
        }
    }

    private static void drawEllipse(GuiGraphics graphics, int x, int y, int radiusX, int radiusY, int color) {
        for (int dy = -radiusY; dy <= radiusY; dy++) {
            double relativeY = (double) dy / radiusY;
            int halfWidth = (int) Math.round(radiusX * Math.sqrt(1.0 - relativeY * relativeY));
            graphics.fill(x - halfWidth, y + dy, x + halfWidth + 1, y + dy + 1, color);
        }
    }
}
