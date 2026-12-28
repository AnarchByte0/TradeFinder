package de.greenman999.librariantradefinder.screens;

import de.greenman999.librariantradefinder.LibrarianTradeFinder;
import de.greenman999.librariantradefinder.config.TradeFinderConfig;
import de.greenman999.librariantradefinder.util.EnchantmentMeta;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import org.joml.Matrix3x2fStack;

import java.util.ArrayList;
import java.util.List;

public class EnchantmentEntry extends AbstractSelectionList.Entry<EnchantmentEntry> {

    private static final ItemStack EMERALD_ICON = new ItemStack(Items.EMERALD);

    public final Enchantment enchantment;
    public final EditBox maxPriceField;
    public final EditBox levelField;
    private final ItemStack icon;
    private final EnchantmentMeta.Category category;
    public int x;
    public int y;
    public int entryWidth;
    public int entryHeight;

    public boolean enabled;
    public TradeFinderConfig.EnchantmentOption enchantmentOption;

    public EnchantmentEntry(Enchantment enchantment) {
        super();
        this.enchantment = enchantment;
        this.enchantmentOption = LibrarianTradeFinder.getConfig().enchantments.get(enchantment);
        this.enabled = enchantmentOption.isEnabled();
        this.icon = EnchantmentMeta.getIcon(enchantment);
        this.category = EnchantmentMeta.getCategory(enchantment);

        maxPriceField = new EditBox(Minecraft.getInstance().font, 0, 0, 22, 14, Component.translatable("tradefinderui.enchantments.price.name"));
        maxPriceField.setMaxLength(2);
        maxPriceField.setValue(String.valueOf(enchantmentOption.getMaxPrice()));
        maxPriceField.setResponder(s -> {
            int val = parseIntOrDefault(s, 64);
            enchantmentOption.setMaxPrice(net.minecraft.util.Mth.clamp(val, 5, 64));
        });

        levelField = new EditBox(Minecraft.getInstance().font, 0, 0, 14, 14, Component.translatable("tradefinderui.enchantments.level.name"));
        levelField.setMaxLength(1);
        levelField.setValue(String.valueOf(enchantmentOption.getLevel()));
        levelField.setResponder(s -> {
            int val = parseIntOrDefault(s, this.enchantment.getMaxLevel());
            enchantmentOption.setLevel(net.minecraft.util.Mth.clamp(val, 1, this.enchantment.getMaxLevel()));
        });
    }

    private static int parseIntOrDefault(String s, int fallback) {
        if (s == null || s.isEmpty()) return fallback;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    @Override
    public void renderContent(GuiGraphics context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
        Minecraft mc = Minecraft.getInstance();
        Matrix3x2fStack matrices = context.pose();
        int x = this.getX();
        int y = this.getY();
        this.x = x;
        this.y = y;
        this.entryWidth = this.getWidth();
        this.entryHeight = this.getHeight();

        Font textRenderer = mc.font;
        Component enchantmentText = this.enchantment.description();

        if (!maxPriceField.getValue().isEmpty() && !maxPriceField.canConsumeInput()) {
            int parsed = parseIntOrDefault(maxPriceField.getValue(), 64);
            if (parsed > 64) {
                maxPriceField.setValue("64");
            } else if (parsed < 5) {
                maxPriceField.setValue("5");
            }
        }
        if (!levelField.getValue().isEmpty() && !levelField.canConsumeInput()) {
            int parsed = parseIntOrDefault(levelField.getValue(), this.enchantment.getMaxLevel());
            if (parsed > this.enchantment.getMaxLevel() || parsed < 1) {
                levelField.setValue(String.valueOf(this.enchantment.getMaxLevel()));
            }
        }

        enchantmentOption.setEnabled(enabled);
        enchantmentOption.setMaxPrice(net.minecraft.util.Mth.clamp(parseIntOrDefault(maxPriceField.getValue(), 64), 5, 64));
        enchantmentOption.setLevel(net.minecraft.util.Mth.clamp(parseIntOrDefault(levelField.getValue(), this.enchantment.getMaxLevel()), 1, this.enchantment.getMaxLevel()));

        if (y < 8) return;

        maxPriceField.setVisible(enabled);
        levelField.setVisible(enabled);

        int rowBottom = y + entryHeight - 2;
        int maxPriceX = x + entryWidth - 25;
        int levelX = maxPriceX - 38;

        if (enabled) {
            context.fill(x, y, x + entryWidth, rowBottom, hovered ? 0x5015C850 : 0x3800B840);
            GrayButtonWidget.drawBorder(context, x, y, entryWidth, rowBottom - y, 0x7000FF66);
            context.fill(x, y, x + 2, rowBottom, 0xFF55FF55);

            context.renderItem(EMERALD_ICON, maxPriceX - 17, y + (rowBottom - y - 16) / 2);
            context.drawString(textRenderer, Component.nullToEmpty("LV:"), levelX - 18, y + (rowBottom - y - 7) / 2, 0xFFD0FFD0);
        } else {
            context.fill(x, y, x + entryWidth, rowBottom, hovered ? 0x44353535 : 0x26181818);
            if (hovered) {
                GrayButtonWidget.drawBorder(context, x, y, entryWidth, rowBottom - y, 0x55FFFFFF);
            }
            context.fill(x, y, x + 2, rowBottom, category.color);
        }

        context.renderItem(icon, x + 4, y + (rowBottom - y - 16) / 2);

        int nameColor = enabled ? 0xFFFFFFFF : 0xFFE0E0E0;
        context.drawString(textRenderer, enchantmentText, x + 23, y + (rowBottom - y - 7) / 2, nameColor);

        if (!enabled) {
            int maxLvl = enchantment.getMaxLevel();
            int minP = EnchantmentMeta.getMinEmeraldPrice(enchantment, maxLvl);
            String hint = "L" + maxLvl + " · " + minP + "+";
            context.drawString(textRenderer, hint, x + entryWidth - textRenderer.width(hint) - 6, y + (rowBottom - y - 7) / 2, 0xFF888888);
        }

        // Hover tooltip for enchantment info + vanilla min/max prices
        int nameAreaRight = enabled ? (levelX - 22) : (x + entryWidth - 4);
        if (hovered && mouseX >= x && mouseX < nameAreaRight && mouseY > y && mouseY < rowBottom) {
            int maxLvl = enchantment.getMaxLevel();
            int curLvl = net.minecraft.util.Mth.clamp(enchantmentOption.getLevel(), 1, maxLvl);
            int minPrice = EnchantmentMeta.getMinEmeraldPrice(enchantment, curLvl);
            int maxPrice = EnchantmentMeta.getMaxEmeraldPrice(enchantment, curLvl);
            ArrayList<Component> tip = new ArrayList<>();
            tip.add(enchantmentText.copy().withStyle(ChatFormatting.AQUA));
            tip.add(Component.translatable("tradefinderui.tooltip.category", category.getDisplayName()).withStyle(ChatFormatting.GRAY));
            tip.add(Component.translatable("tradefinderui.tooltip.max-level", maxLvl).withStyle(ChatFormatting.GRAY));
            tip.add(Component.translatable("tradefinderui.tooltip.price-range", curLvl, minPrice, maxPrice, Component.translatable("item.minecraft.emerald")).withStyle(ChatFormatting.GREEN));
            if (EnchantmentMeta.isDoublePriceTreasure(enchantment)) {
                tip.add(Component.translatable("tradefinderui.tooltip.treasure").withStyle(ChatFormatting.GOLD));
            }
            tip.add(Component.translatable("tradefinderui.tooltip.right-click-minmax").withStyle(ChatFormatting.DARK_GRAY));
            context.setComponentTooltipForNextFrame(mc.font, tip, mouseX, y + 26);
        }

        matrices.pushMatrix();
        matrices.translate(0, 0);
        int fieldY = y + (rowBottom - y - 14) / 2;
        maxPriceField.setX(maxPriceX);
        maxPriceField.setY(fieldY);
        maxPriceField.render(context, mouseX, mouseY, deltaTicks);

        levelField.setX(levelX);
        levelField.setY(fieldY);
        levelField.render(context, mouseX, mouseY, deltaTicks);
        matrices.popMatrix();

        if (maxPriceField.canConsumeInput()) {
            context.setComponentTooltipForNextFrame(mc.font, List.of(
                    Component.translatable("tradefinderui.enchantments.price.tooltip.1").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.2").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.3").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.4").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.5").withStyle(ChatFormatting.GRAY)
            ), maxPriceField.getX() - 8, y + 26);
        }

        if (hovered && mouseX > maxPriceX - 18 && mouseX < maxPriceX && mouseY > y && mouseY < rowBottom && enabled && !maxPriceField.canConsumeInput()) {
            context.setComponentTooltipForNextFrame(mc.font, List.of(
                    Component.translatable("tradefinderui.enchantments.price.tooltip.title").withStyle(ChatFormatting.GREEN),
                    Component.empty(),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.1").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.2").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.3").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.4").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.5").withStyle(ChatFormatting.GRAY)
            ), mouseX, y + 26);
        }
        if (hovered && mouseX > levelX - 20 && mouseX < levelX && mouseY > y && mouseY < rowBottom && enabled && !maxPriceField.canConsumeInput()) {
            context.setComponentTooltipForNextFrame(mc.font, List.of(
                    Component.translatable("tradefinderui.enchantments.level.tooltip").withStyle(ChatFormatting.GREEN)
            ), mouseX, y + 26);
        }
    }

    private static boolean isInsideBox(double mouseX, double mouseY, EditBox box) {
        return box.isVisible()
                && mouseX >= box.getX() && mouseX <= box.getX() + box.getWidth()
                && mouseY >= box.getY() && mouseY <= box.getY() + box.getHeight();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();

        int rowX = this.getX();
        int rowY = this.getY();
        int rowW = this.getWidth();
        int rowH = this.getHeight();
        int rowBottom = rowY + rowH - 2;
        if (enabled && (isInsideBox(mouseX, mouseY, maxPriceField) || isInsideBox(mouseX, mouseY, levelField))) {
            return false;
        }
        if (mouseX >= rowX && mouseX <= rowX + rowW
                && mouseY >= rowY && mouseY <= rowBottom) {
            if (click.button() == 0 || click.button() == 1) {
                if (!enabled) {
                    enabled = true;
                    enchantmentOption.setEnabled(true);
                    if (click.button() == 1) {
                        int maxLvl = enchantment.getMaxLevel();
                        int minPrice = EnchantmentMeta.getMinEmeraldPrice(enchantment, maxLvl);
                        enchantmentOption.setLevel(maxLvl);
                        enchantmentOption.setMaxPrice(minPrice);
                        levelField.setValue(String.valueOf(maxLvl));
                        maxPriceField.setValue(String.valueOf(minPrice));
                    }
                } else {
                    enabled = false;
                    enchantmentOption.setEnabled(false);
                    maxPriceField.setFocused(false);
                    levelField.setFocused(false);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        maxPriceField.mouseMoved(mouseX, mouseY);
        levelField.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        boolean maxPriceFieldReturn = maxPriceField.mouseReleased(click);
        boolean levelFieldReturn = levelField.mouseReleased(click);
        return maxPriceFieldReturn || levelFieldReturn;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!enabled) return false;
        if (maxPriceField.isMouseOver(mouseX, mouseY)) {
            enchantmentOption.setMaxPrice(net.minecraft.util.Mth.clamp((int) (enchantmentOption.getMaxPrice() + verticalAmount), 5, 64));
            maxPriceField.setValue(String.valueOf(enchantmentOption.getMaxPrice()));
            return true;
        } else if (levelField.isMouseOver(mouseX, mouseY)) {
            enchantmentOption.setLevel(net.minecraft.util.Mth.clamp((int) (enchantmentOption.getLevel() + verticalAmount), 1, enchantment.getMaxLevel()));
            levelField.setValue(String.valueOf(enchantmentOption.getLevel()));
            return true;
        }
        return false;
    }
}
