package de.greenman999.librariantradefinder.screens;

import de.greenman999.librariantradefinder.LibrarianTradeFinder;
import de.greenman999.librariantradefinder.config.TradeFinderConfig;
import de.greenman999.librariantradefinder.util.EnchantmentMeta;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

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

        maxPriceField = new EditBox(Minecraft.getInstance().font, 0, 0, 22, 14, new TranslatableComponent("tradefinderui.enchantments.price.name"));
        maxPriceField.setMaxLength(2);
        maxPriceField.setValue(String.valueOf(enchantmentOption.getMaxPrice()));
        maxPriceField.setResponder(s -> {
            int val = parseIntOrDefault(s, 64);
            enchantmentOption.setMaxPrice(net.minecraft.util.Mth.clamp(val, 5, 64));
        });

        levelField = new EditBox(Minecraft.getInstance().font, 0, 0, 14, 14, new TranslatableComponent("tradefinderui.enchantments.level.name"));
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
    public void render(PoseStack context, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
        Minecraft mc = Minecraft.getInstance();
                this.x = x;
        this.y = y;
        this.entryWidth = entryWidth;
        this.entryHeight = entryHeight;

        Font textRenderer = mc.font;
        Component enchantmentText = new TranslatableComponent(this.enchantment.getDescriptionId());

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
            GuiComponent.fill(context, x, y, x + entryWidth, rowBottom, hovered ? 0x5015C850 : 0x3800B840);
            GrayButtonWidget.drawBorder(context, x, y, entryWidth, rowBottom - y, 0x7000FF66);
            GuiComponent.fill(context, x, y, x + 2, rowBottom, 0xFF55FF55);

            mc.getItemRenderer().renderAndDecorateItem(EMERALD_ICON, maxPriceX - 17, y + (rowBottom - y - 16) / 2);
            GuiComponent.drawString(context, textRenderer, new TextComponent("LV:"), levelX - 18, y + (rowBottom - y - 7) / 2, 0xFFD0FFD0);
        } else {
            GuiComponent.fill(context, x, y, x + entryWidth, rowBottom, hovered ? 0x44353535 : 0x26181818);
            if (hovered) {
                GrayButtonWidget.drawBorder(context, x, y, entryWidth, rowBottom - y, 0x55FFFFFF);
            }
            GuiComponent.fill(context, x, y, x + 2, rowBottom, category.color);
        }

        mc.getItemRenderer().renderAndDecorateItem(icon, x + 4, y + (rowBottom - y - 16) / 2);

        int nameColor = enabled ? 0xFFFFFFFF : 0xFFE0E0E0;
        GuiComponent.drawString(context, textRenderer, enchantmentText, x + 23, y + (rowBottom - y - 7) / 2, nameColor);

        if (!enabled) {
            int maxLvl = enchantment.getMaxLevel();
            int minP = EnchantmentMeta.getMinEmeraldPrice(enchantment, maxLvl);
            String hint = "L" + maxLvl + " · " + minP + "+";
            GuiComponent.drawString(context, textRenderer, hint, x + entryWidth - textRenderer.width(hint) - 6, y + (rowBottom - y - 7) / 2, 0xFF888888);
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
            tip.add(new TranslatableComponent("tradefinderui.tooltip.category", category.getDisplayName()).withStyle(ChatFormatting.GRAY));
            tip.add(new TranslatableComponent("tradefinderui.tooltip.max-level", maxLvl).withStyle(ChatFormatting.GRAY));
            tip.add(new TranslatableComponent("tradefinderui.tooltip.price-range", curLvl, minPrice, maxPrice, new TranslatableComponent("item.minecraft.emerald")).withStyle(ChatFormatting.GREEN));
            if (EnchantmentMeta.isDoublePriceTreasure(enchantment)) {
                tip.add(new TranslatableComponent("tradefinderui.tooltip.treasure").withStyle(ChatFormatting.GOLD));
            }
            tip.add(new TranslatableComponent("tradefinderui.tooltip.right-click-minmax").withStyle(ChatFormatting.DARK_GRAY));
            if (mc.screen != null) mc.screen.renderComponentTooltip(context, tip, mouseX, y + 26);
        }

        context.pushPose();
        int fieldY = y + (rowBottom - y - 14) / 2;
        maxPriceField.x = maxPriceX;
        maxPriceField.y = fieldY;
        maxPriceField.render(context, mouseX, mouseY, deltaTicks);

        levelField.x = levelX;
        levelField.y = fieldY;
        levelField.render(context, mouseX, mouseY, deltaTicks);
        context.popPose();

        if (maxPriceField.canConsumeInput()) {
            if (mc.screen != null) mc.screen.renderComponentTooltip(context, List.of(
                    new TranslatableComponent("tradefinderui.enchantments.price.tooltip.1").withStyle(ChatFormatting.GRAY),
                    new TranslatableComponent("tradefinderui.enchantments.price.tooltip.2").withStyle(ChatFormatting.GRAY),
                    new TranslatableComponent("tradefinderui.enchantments.price.tooltip.3").withStyle(ChatFormatting.GRAY),
                    new TranslatableComponent("tradefinderui.enchantments.price.tooltip.4").withStyle(ChatFormatting.GRAY),
                    new TranslatableComponent("tradefinderui.enchantments.price.tooltip.5").withStyle(ChatFormatting.GRAY)
            ), maxPriceField.x - 8, y + 26);
        }

        if (hovered && mouseX > maxPriceX - 18 && mouseX < maxPriceX && mouseY > y && mouseY < rowBottom && enabled && !maxPriceField.canConsumeInput()) {
            if (mc.screen != null) mc.screen.renderComponentTooltip(context, List.of(
                    new TranslatableComponent("tradefinderui.enchantments.price.tooltip.title").withStyle(ChatFormatting.GREEN),
                    TextComponent.EMPTY,
                    new TranslatableComponent("tradefinderui.enchantments.price.tooltip.1").withStyle(ChatFormatting.GRAY),
                    new TranslatableComponent("tradefinderui.enchantments.price.tooltip.2").withStyle(ChatFormatting.GRAY),
                    new TranslatableComponent("tradefinderui.enchantments.price.tooltip.3").withStyle(ChatFormatting.GRAY),
                    new TranslatableComponent("tradefinderui.enchantments.price.tooltip.4").withStyle(ChatFormatting.GRAY),
                    new TranslatableComponent("tradefinderui.enchantments.price.tooltip.5").withStyle(ChatFormatting.GRAY)
            ), mouseX, y + 26);
        }
        if (hovered && mouseX > levelX - 20 && mouseX < levelX && mouseY > y && mouseY < rowBottom && enabled && !maxPriceField.canConsumeInput()) {
            if (mc.screen != null) mc.screen.renderComponentTooltip(context, List.of(
                    new TranslatableComponent("tradefinderui.enchantments.level.tooltip").withStyle(ChatFormatting.GREEN)
            ), mouseX, y + 26);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {

        int rowBottom = this.y + this.entryHeight - 2;
        if (enabled && (maxPriceField.isMouseOver(mouseX, mouseY) || levelField.isMouseOver(mouseX, mouseY))) {
            return false;
        }
        if (mouseX >= this.x && mouseX <= this.x + this.entryWidth
                && mouseY >= this.y && mouseY <= rowBottom) {
            if (button == 0 || button == 1) {
                if (!enabled) {
                    enabled = true;
                    enchantmentOption.setEnabled(true);
                    if (button == 1) {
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
                    maxPriceField.setFocus(false);
                    levelField.setFocus(false);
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
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean maxPriceFieldReturn = maxPriceField.mouseReleased(mouseX, mouseY, button);
        boolean levelFieldReturn = levelField.mouseReleased(mouseX, mouseY, button);
        return maxPriceFieldReturn || levelFieldReturn;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double verticalAmount) {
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
