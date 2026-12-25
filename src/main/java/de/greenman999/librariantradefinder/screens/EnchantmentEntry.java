package de.greenman999.librariantradefinder.screens;

import de.greenman999.librariantradefinder.LibrarianTradeFinder;
import de.greenman999.librariantradefinder.config.TradeFinderConfig;
import org.joml.Matrix3x2fStack;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.enchantment.Enchantment;

public class EnchantmentEntry extends AbstractSelectionList.Entry<EnchantmentEntry> {

    public final Enchantment enchantment;
    public final EditBox maxPriceField;
    public final EditBox levelField;
    public int x;
    public int y;
    public int entryWidth;
    public int entryHeight;

    public boolean enabled;
    public TradeFinderConfig.EnchantmentOption enchantmentOption;

    public EnchantmentEntry(Enchantment enchantment) {
        super();
        this.enchantment = enchantment;
        this.enabled = LibrarianTradeFinder.getConfig().enchantments.get(enchantment).isEnabled();
        this.enchantmentOption = LibrarianTradeFinder.getConfig().enchantments.get(enchantment);

        //maxPriceField = new TextFieldWidget(MinecraftClient.getInstance().textRenderer, 0, 0, 50, 20, Text.of("Max Price"));
        maxPriceField = new EditBox(Minecraft.getInstance().font, 0, 0, 20, 14, Component.translatable("tradefinderui.enchantments.price.name"));
        maxPriceField.setMaxLength(2);
        maxPriceField.setValue(String.valueOf(enchantmentOption.getMaxPrice()));
        //maxPriceField.setDrawsBackground(false);

        levelField = new EditBox(Minecraft.getInstance().font, 0, 0, 14, 14, Component.translatable("tradefinderui.enchantments.level.name"));
        levelField.setMaxLength(1);
        levelField.setValue(String.valueOf(enchantmentOption.getLevel()));

    }

    @Override
    public void extractContent(GuiGraphicsExtractor context, boolean hovered) {
        Minecraft mc = Minecraft.getInstance();
        int mouseX = (int)mc.mouseHandler.getScaledXPos(mc.getWindow());
        int mouseY = (int)mc.mouseHandler.getScaledYPos(mc.getWindow());
        Matrix3x2fStack matrices = context.pose();
        int x = this.getX();
        int y = this.getY();
        this.x = x;
        this.y = y;
        this.entryWidth = this.getWidth();
        this.entryHeight = this.getHeight();

        Font textRenderer = Minecraft.getInstance().font;
        Component enchantmentText = this.enchantment.description();

        if (!maxPriceField.getValue().isEmpty() && !maxPriceField.canConsumeInput() &&
                (Integer.parseInt(maxPriceField.getValue()) > 64 || Integer.parseInt(maxPriceField.getValue()) < 5)) {
            maxPriceField.setValue("64");
        }
        if (!levelField.getValue().isEmpty() && !levelField.canConsumeInput() &&
                (Integer.parseInt(levelField.getValue()) > this.enchantment.getMaxLevel() || Integer.parseInt(levelField.getValue()) < 1)) {
            levelField.setValue(String.valueOf(this.enchantment.getMaxLevel()));
        }

        enchantmentOption.setEnabled(enabled);
        enchantmentOption.setMaxPrice(!maxPriceField.getValue().isEmpty() ? Integer.parseInt(maxPriceField.getValue()) : 64);
        enchantmentOption.setLevel(!levelField.getValue().isEmpty() ? Integer.parseInt(levelField.getValue()) : this.enchantment.getMaxLevel());

        if (y < 8) return;

        maxPriceField.setVisible(enabled);
        levelField.setVisible(enabled);

        int maxPriceX = x + entryWidth - 21;
        int levelX = maxPriceX - 15 - 14;

        if (enabled) {
            context.fill(x, y, x + entryWidth, y + entryHeight - 4, 0x3F00FF00);

            context.text(textRenderer, Component.nullToEmpty("$:"), maxPriceX - 10, y + 4, 0xFFFFFFFF);
            context.text(textRenderer, Component.nullToEmpty("LVL:"), levelX - 23, y + 4, 0xFFFFFFFF);
        } else {
            context.fill(x, y, x + entryWidth, y + entryHeight - 4, 0x1AC7C0C0);
        }

        context.text(textRenderer, enchantmentText, 8, y + 4, 0xFFFFFFFF);

        // Show info tooltip when hovering name area
        if (mouseX >= x && mouseX < levelX - 28 && mouseY > y && mouseY < y + entryHeight - 4) {
            java.util.ArrayList<Component> tip = new java.util.ArrayList<>();
            tip.add(enchantmentText.copy().withStyle(ChatFormatting.AQUA));
            tip.add(Component.literal("Max level: " + enchantment.getMaxLevel()).withStyle(ChatFormatting.GRAY));
            tip.add(Component.literal("Applies to: " + guessCategoryName()).withStyle(ChatFormatting.DARK_GRAY));
            context.setComponentTooltipForNextFrame(Minecraft.getInstance().font, tip, mouseX, y + 32);
        }

        matrices.pushMatrix();
        matrices.translate(0, 0);
        maxPriceField.setX(maxPriceX);
        maxPriceField.setY(y + 1);
        maxPriceField.extractRenderState(context);

        levelField.setX(levelX);
        levelField.setY(y + 1);
        levelField.extractRenderState(context);
        matrices.popMatrix();

        if (maxPriceField.canConsumeInput()) {
            context.setComponentTooltipForNextFrame(Minecraft.getInstance().font, List.of(Component.translatable("tradefinderui.enchantments.price.tooltip.1").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.2").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.3").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.4").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.5").withStyle(ChatFormatting.GRAY)), maxPriceField.getX() - 8, y + 32);
        }

        if(mouseX > x + entryWidth - 21 - 10 - 2 && mouseX < x + entryWidth - 21 - 2 && mouseY > y && mouseY < y + entryHeight && enabled && !maxPriceField.canConsumeInput()) {
            context.setComponentTooltipForNextFrame(Minecraft.getInstance().font, List.of(Component.translatable("tradefinderui.enchantments.price.tooltip.title").withStyle(ChatFormatting.GREEN),
                    Component.empty(),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.1").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.2").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.3").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.4").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tradefinderui.enchantments.price.tooltip.5").withStyle(ChatFormatting.GRAY)), mouseX, y + 32);
        }
        if(mouseX > x + entryWidth - 21 - 15 - 14 - 23 - 2 && mouseX < x + entryWidth - 21 - 15 - 14 - 2 && mouseY > y && mouseY < y + entryHeight && enabled && !maxPriceField.canConsumeInput()) {
            context.setComponentTooltipForNextFrame(Minecraft.getInstance().font, List.of(Component.translatable("tradefinderui.enchantments.level.tooltip").withStyle(ChatFormatting.GREEN)), mouseX, y + 32);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();

        int i = 0;
        if(enabled) {
            i = 21 + 15 + 14;
        }
        if(mouseX > this.x && mouseX < this.x + this.entryWidth - i
                && mouseY > this.y && mouseY < this.y + entryHeight - 4) {
            enabled = !enabled;
            return true;
        } else if(mouseX > this.x + entryWidth - 21 - 10 - 4 && mouseX < this.x + this.entryWidth - 21
                && mouseY > this.y && mouseY < this.y + entryHeight - 4 && enabled) {
            enabled = false;
            return true;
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
        // Adjust options by hovering the mouse over the text field and scrolling
        // 'amount' is +1.0 or -1.0, sometimes +2.0 or +3.0 for mouse wheels that (physically) snap to positions.
        // There are also mouse wheels that scroll smoothly; the current implementation maybe doesn't work properly with them
        if (maxPriceField.isMouseOver(mouseX, mouseY)){
            enchantmentOption.setMaxPrice(Math.clamp((int) (enchantmentOption.getMaxPrice() + verticalAmount), 5, 64));
            maxPriceField.setValue(String.valueOf(enchantmentOption.getMaxPrice()));
            return true;
        }
        else if (levelField.isMouseOver(mouseX, mouseY)){
            enchantmentOption.setLevel(Math.clamp((int) (enchantmentOption.getLevel() + verticalAmount), 1, enchantment.getMaxLevel()));
            levelField.setValue(String.valueOf(enchantmentOption.getLevel()));
            return true;
        }
        return false;
    }

    private String guessCategoryName() {
        String id = "";
        try {
            var reg = Minecraft.getInstance().level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
            id = reg.wrapAsHolder(enchantment).unwrapKey().map(k -> k.identifier().getPath().toLowerCase(java.util.Locale.ROOT)).orElse("");
        } catch (Exception ignored) {}
        if (id.contains("sharpness") || id.contains("smite") || id.contains("bane") || id.contains("knockback") || id.contains("fire_aspect") || id.contains("looting") || id.contains("sweeping") || id.contains("breach") || id.contains("density") || id.contains("wind_burst")) return "Weapon/Mace";
        if (id.contains("protection") || id.contains("feather") || id.contains("thorns") || id.contains("respiration") || id.contains("aqua") || id.contains("depth_strider") || id.contains("frost_walker") || id.contains("soul_speed") || id.contains("swift_sneak") || id.contains("binding") ) return "Armor";
        if (id.contains("efficiency") || id.contains("silk_touch") || id.contains("fortune") || id.contains("unbreaking") || id.contains("mending")) return "Tools/Universal";
        if (id.contains("power") || id.contains("punch") || id.contains("flame") || id.contains("infinity") || id.contains("multishot") || id.contains("piercing") || id.contains("quick_charge")) return "Bow/Crossbow";
        if (id.contains("loyalty") || id.contains("riptide") || id.contains("channeling") || id.contains("impaling") || id.contains("lure") || id.contains("luck_of_the_sea")) return "Trident/Fishing";
        if (id.contains("vanishing")) return "Curse (any item)";
        return "Various";
    }
}