package de.greenman999.librariantradefinder;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.enchantment.Enchantment;

import static de.greenman999.librariantradefinder.LibrarianTradeFinder.getConfig;
import static de.greenman999.librariantradefinder.LibrarianTradeFinder.openConfig;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class Commands {
    public static void registerCommands() {
        register("tradefinder");
        register("tf");
    }

    private static void register(String base) {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(literal(base)
                    .then(literal("select")
                        .then(literal("manual").executes(context -> {
                            TradeFinder.selectManual();
                            return 1;
                        }))
                        .then(literal("auto").executes(context -> {
                            if (TradeFinder.autoDetect()) {
                                return 1;
                            }
                            context.getSource().sendFeedback(Component.translatable("commands.tradefinder.select.no-librarian-found").withStyle(ChatFormatting.RED));
                            return 0;
                        }))
                        .executes(context -> (TradeFinder.select() ? 1 : 0)))
                    .then(literal("search").executes(context -> TradeFinder.searchList())
                        .then(argument("enchantment", ResourceArgument.resource(registryAccess, Registries.ENCHANTMENT)).executes(context -> {
                            Holder<Enchantment> enchantmentRegistryEntry = context.getArgument("enchantment", Holder.class);
                            Enchantment enchantment = enchantmentRegistryEntry.value();

                            return TradeFinder.searchSingle(enchantment, 1, 64);
                        })
                            .then(argument("level", IntegerArgumentType.integer(1, 5)).executes(context -> {
                                Holder<Enchantment> enchantmentRegistryEntry = context.getArgument("enchantment", Holder.class);
                                Enchantment enchantment = enchantmentRegistryEntry.value();
                                int level = IntegerArgumentType.getInteger(context, "level");

                                return TradeFinder.searchSingle(enchantment, level, 64);
                            })
                                .then(argument("maxPrice", IntegerArgumentType.integer(1, 64)).executes(context -> {
                                    Holder<Enchantment> enchantmentRegistryEntry = context.getArgument("enchantment", Holder.class);
                                    Enchantment enchantment = enchantmentRegistryEntry.value();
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
                                context.getSource().sendFeedback(Component.translatable("commands.tradefinder.preset.saved", name).withStyle(ChatFormatting.GREEN));
                                return 1;
                            })))
                        .then(literal("load")
                            .then(argument("name", StringArgumentType.word()).executes(context -> {
                                String name = StringArgumentType.getString(context, "name");
                                if (getConfig().applyPreset(name)) {
                                    context.getSource().sendFeedback(Component.translatable("commands.tradefinder.preset.loaded", name).withStyle(ChatFormatting.GREEN));
                                    return 1;
                                }
                                context.getSource().sendFeedback(Component.translatable("commands.tradefinder.preset.not-found", name).withStyle(ChatFormatting.RED));
                                return 0;
                            })))
                        .then(literal("delete")
                            .then(argument("name", StringArgumentType.word()).executes(context -> {
                                String name = StringArgumentType.getString(context, "name");
                                if (getConfig().deletePreset(name)) {
                                    context.getSource().sendFeedback(Component.translatable("commands.tradefinder.preset.deleted", name).withStyle(ChatFormatting.YELLOW));
                                    return 1;
                                }
                                context.getSource().sendFeedback(Component.translatable("commands.tradefinder.preset.not-found", name).withStyle(ChatFormatting.RED));
                                return 0;
                            })))
                        .then(literal("list").executes(context -> {
                            if (getConfig().presets.isEmpty()) {
                                context.getSource().sendFeedback(Component.translatable("commands.tradefinder.preset.empty").withStyle(ChatFormatting.GRAY));
                            } else {
                                context.getSource().sendFeedback(Component.literal(String.join(", ", getConfig().presets.keySet())).withStyle(ChatFormatting.AQUA));
                            }
                            return 1;
                        })))
                    .then(literal("config").executes(context -> {
                        openConfig();
                        return 1;
                    }))
                    .then(literal("stop").executes(context -> {
                        TradeFinder.stop();
                        context.getSource().sendFeedback(Component.translatable("commands.tradefinder.stop.success").withStyle(style -> style.withColor(TextColor.fromLegacyFormat(ChatFormatting.GREEN))));
                        return 1;
                    }))
            );
        });
    }
}
