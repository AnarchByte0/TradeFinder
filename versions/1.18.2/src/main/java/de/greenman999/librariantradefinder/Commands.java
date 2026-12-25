package de.greenman999.librariantradefinder;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v1.ClientCommandManager;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.ItemEnchantmentArgument;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.enchantment.Enchantment;

import static de.greenman999.librariantradefinder.LibrarianTradeFinder.getConfig;
import static de.greenman999.librariantradefinder.LibrarianTradeFinder.openConfig;
import static net.fabricmc.fabric.api.client.command.v1.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v1.ClientCommandManager.literal;

public class Commands {
    public static void registerCommands() {
        register("tradefinder");
        register("tf");
    }

    private static void register(String base) {
        ClientCommandManager.DISPATCHER.register(literal(base)
                    .then(literal("select")
                        .then(literal("manual").executes(context -> {
                            TradeFinder.selectManual();
                            return 1;
                        }))
                        .then(literal("auto").executes(context -> {
                            if (TradeFinder.autoDetect()) {
                                return 1;
                            }
                            context.getSource().sendFeedback(new TranslatableComponent("commands.tradefinder.select.no-librarian-found").withStyle(ChatFormatting.RED));
                            return 0;
                        }))
                        .executes(context -> (TradeFinder.select() ? 1 : 0)))
                    .then(literal("search").executes(context -> TradeFinder.searchList())
                        .then(argument("enchantment", ItemEnchantmentArgument.enchantment()).executes(context -> {
                            Enchantment enchantment = context.getArgument("enchantment", Enchantment.class);

                            return TradeFinder.searchSingle(enchantment, 1, 64);
                        })
                            .then(argument("level", IntegerArgumentType.integer(1, 5)).executes(context -> {
                                Enchantment enchantment = context.getArgument("enchantment", Enchantment.class);
                                int level = IntegerArgumentType.getInteger(context, "level");

                                return TradeFinder.searchSingle(enchantment, level, 64);
                            })
                                .then(argument("maxPrice", IntegerArgumentType.integer(1, 64)).executes(context -> {
                                    Enchantment enchantment = context.getArgument("enchantment", Enchantment.class);
                                    int level = IntegerArgumentType.getInteger(context, "level");
                                    int bookPrice = IntegerArgumentType.getInteger(context, "maxPrice");

                                    return TradeFinder.searchSingle(enchantment, level, bookPrice);
                                }))
                            )
                        )
                    )
                    .then(literal("preset")
                        .then(literal("save")
                            .then(argument("name", StringArgumentType.word()).executes(context -> {
                                String name = StringArgumentType.getString(context, "name");
                                getConfig().savePreset(name);
                                context.getSource().sendFeedback(new TranslatableComponent("commands.tradefinder.preset.saved", name).withStyle(ChatFormatting.GREEN));
                                return 1;
                            })))
                        .then(literal("load")
                            .then(argument("name", StringArgumentType.word()).executes(context -> {
                                String name = StringArgumentType.getString(context, "name");
                                if (getConfig().applyPreset(name)) {
                                    context.getSource().sendFeedback(new TranslatableComponent("commands.tradefinder.preset.loaded", name).withStyle(ChatFormatting.GREEN));
                                    return 1;
                                }
                                context.getSource().sendFeedback(new TranslatableComponent("commands.tradefinder.preset.not-found", name).withStyle(ChatFormatting.RED));
                                return 0;
                            })))
                        .then(literal("delete")
                            .then(argument("name", StringArgumentType.word()).executes(context -> {
                                String name = StringArgumentType.getString(context, "name");
                                if (getConfig().deletePreset(name)) {
                                    context.getSource().sendFeedback(new TranslatableComponent("commands.tradefinder.preset.deleted", name).withStyle(ChatFormatting.YELLOW));
                                    return 1;
                                }
                                context.getSource().sendFeedback(new TranslatableComponent("commands.tradefinder.preset.not-found", name).withStyle(ChatFormatting.RED));
                                return 0;
                            })))
                        .then(literal("list").executes(context -> {
                            if (getConfig().presets.isEmpty()) {
                                context.getSource().sendFeedback(new TranslatableComponent("commands.tradefinder.preset.empty").withStyle(ChatFormatting.GRAY));
                            } else {
                                context.getSource().sendFeedback(new TextComponent(String.join(", ", getConfig().presets.keySet())).withStyle(ChatFormatting.AQUA));
                            }
                            return 1;
                        })))
                    .then(literal("config").executes(context -> {
                        openConfig();
                        return 1;
                    }))
                    .then(literal("stop").executes(context -> {
                        TradeFinder.stop();
                        context.getSource().sendFeedback(new TranslatableComponent("commands.tradefinder.stop.success").withStyle(style -> style.withColor(TextColor.fromLegacyFormat(ChatFormatting.GREEN))));
                        return 1;
                    }))
            );
    }
}
