package de.greenman999.librariantradefinder.screens;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class GrayButtonWidget extends Button {
    int color;
    int borderColor;
    int id;
    @Nullable
    ItemStack icon;

    protected GrayButtonWidget(int x, int y, int width, int height, Component message, OnPress onPress, CreateNarration narrationSupplier, int color, int borderColor, int id, @Nullable ItemStack icon) {
        super(x, y, width, height, message, onPress, narrationSupplier);
        this.color = color;
        this.borderColor = borderColor;
        this.id = id;
        this.icon = icon;
    }

    public void setIcon(@Nullable ItemStack icon) {
        this.icon = icon;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public void setBorderColor(int borderColor) {
        this.borderColor = borderColor;
    }

    @Override
    public void renderWidget(PoseStack context, int mouseX, int mouseY, float deltaTicks) {
        this.setFocused(false);
        context.pushPose();

        boolean hovered = this.isHovered();
        int bgColor = color;
        if (hovered && this.active) {
            int alpha = Math.min(255, ((color >>> 24) & 0xFF) + 0x28);
            bgColor = (alpha << 24) | (color & 0x00FFFFFF);
        }
        int x = this.getX();
        int y = this.getY();
        int w = this.getWidth();
        int h = this.getHeight();
        GuiComponent.fill(context, x, y, x + w, y + h, bgColor);
        drawBorder(context, x, y, w, h, hovered && this.active ? 0xAAFFFFFF : borderColor);

        int j = this.active ? 0xFFFFFF : 0xA0A0A0;
        int textColor = j | (Mth.ceil(this.alpha * 255.0F) << 24);
        var font = Minecraft.getInstance().font;
        if (icon != null && !icon.isEmpty()) {
            Minecraft.getInstance().getItemRenderer().renderAndDecorateItem(context, icon, x + 2, y + (h - 16) / 2);
            int availW = w - 20;
            int textW = font.width(this.getMessage());
            int textX = (textW < availW - 4) ? (x + 19 + (availW - textW) / 2) : (x + 19);
            GuiComponent.drawString(context, font, this.getMessage(), textX, y + (h - 7) / 2, textColor);
        } else {
            GuiComponent.drawCenteredString(context, font, this.getMessage(), x + w / 2, y + (h - 7) / 2, textColor);
        }
        context.popPose();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_SPACE || keyCode == InputConstants.KEY_UP || keyCode == InputConstants.KEY_DOWN || keyCode == InputConstants.KEY_LEFT || keyCode == InputConstants.KEY_RIGHT) {
            return false;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    public static void drawBorder(PoseStack g, int x, int y, int w, int h, int c) { GuiComponent.fill(g, x, y, x + w, y + 1, c); GuiComponent.fill(g, x, y + h - 1, x + w, y + h, c); GuiComponent.fill(g, x, y, x + 1, y + h, c); GuiComponent.fill(g, x + w - 1, y, x + w, y + h, c); }

    public static GrayButtonWidget.Builder builder(Component message, OnPress onPress) {
        return new GrayButtonWidget.Builder(message, onPress);
    }

    public int getId() {
        return id;
    }

    public static class Builder extends Button.Builder {
        private final Component message;
        private final OnPress onPress;
        @Nullable
        private Tooltip tooltip;
        private int x;
        private int y;
        private int width = 150;
        private int height = 20;
        private CreateNarration narrationSupplier;
        private int color = 0x55222222;
        private int borderColor = 0x55FFFFFF;
        private int id;
        @Nullable
        private ItemStack icon;

        public Builder(Component message, OnPress onPress) {
            super(message, onPress);
            this.narrationSupplier = Button.DEFAULT_NARRATION;
            this.message = message;
            this.onPress = onPress;
        }

        public GrayButtonWidget.Builder pos(int x, int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public GrayButtonWidget.Builder width(int width) {
            this.width = width;
            return this;
        }

        public GrayButtonWidget.Builder size(int width, int height) {
            this.width = width;
            this.height = height;
            return this;
        }

        public GrayButtonWidget.Builder bounds(int x, int y, int width, int height) {
            return this.pos(x, y).size(width, height);
        }

        public GrayButtonWidget.Builder tooltip(@Nullable Tooltip tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public GrayButtonWidget.Builder createNarration(CreateNarration narrationSupplier) {
            this.narrationSupplier = narrationSupplier;
            return this;
        }

        public GrayButtonWidget.Builder color(int color) {
            this.color = color;
            return this;
        }

        public GrayButtonWidget.Builder borderColor(int borderColor) {
            this.borderColor = borderColor;
            return this;
        }

        public GrayButtonWidget.Builder icon(@Nullable ItemStack icon) {
            this.icon = icon;
            return this;
        }

        public GrayButtonWidget.Builder id(int id) {
            this.id = id;
            return this;
        }

        public GrayButtonWidget build() {
            GrayButtonWidget buttonWidget = new GrayButtonWidget(this.x, this.y, this.width, this.height, this.message, this.onPress, this.narrationSupplier, this.color, this.borderColor, this.id, this.icon);
            buttonWidget.setTooltip(this.tooltip);
            return buttonWidget;
        }
    }
}
