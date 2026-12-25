package de.greenman999.librariantradefinder;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import de.greenman999.librariantradefinder.util.EnchantmentMeta;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static de.greenman999.librariantradefinder.LibrarianTradeFinder.getConfig;
import static de.greenman999.librariantradefinder.LibrarianTradeFinder.openConfig;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class Commands {
    public static void registerCommands() {
        register("tradefinder");
        register("tf");
    }

    private static CompletableFuture<Suggestions> suggestCustomPresets(SuggestionsBuilder builder) {
        String rem = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (String name : getConfig().presets.keySet()) {
            if (name.toLowerCase(Locale.ROOT).startsWith(rem)) {
                builder.suggest(name);
            }
        }
        return builder.buildFuture();
    }

    private static CompletableFuture<Suggestions> suggestQuickPresets(SuggestionsBuilder builder) {
        String rem = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (String name : EnchantmentMeta.BUILT_IN_PRESETS) {
            if (name.toLowerCase(Locale.ROOT).startsWith(rem)) {
                builder.suggest(name);
            }
        }
        return builder.buildFuture();
    }

    private static void sendHelp(FabricClientCommandSource source) {
        source.sendFeedback(Component.translatable("commands.tradefinder.help.header").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        source.sendFeedback(Component.translatable("commands.tradefinder.help.config").withStyle(ChatFormatting.GRAY));
        source.sendFeedback(Component.translatable("commands.tradefinder.help.select").withStyle(ChatFormatting.GRAY));
        source.sendFeedback(Component.translatable("commands.tradefinder.help.auto").withStyle(ChatFormatting.GRAY));
        source.sendFeedback(Component.translatable("commands.tradefinder.help.search").withStyle(ChatFormatting.GRAY));
        source.sendFeedback(Component.translatable("commands.tradefinder.help.best").withStyle(ChatFormatting.GRAY));
        source.sendFeedback(Component.translatable("commands.tradefinder.help.preset").withStyle(ChatFormatting.GRAY));
        source.sendFeedback(Component.translatable("commands.tradefinder.help.minmax").withStyle(ChatFormatting.GRAY));
        source.sendFeedback(Component.translatable("commands.tradefinder.help.delay").withStyle(ChatFormatting.GRAY));
        source.sendFeedback(Component.translatable("commands.tradefinder.help.status").withStyle(ChatFormatting.GRAY));
        source.sendFeedback(Component.translatable("commands.tradefinder.help.stop").withStyle(ChatFormatting.GRAY));
        source.sendFeedback(Component.translatable("commands.tradefinder.help.keys",
                LibrarianTradeFinder.getSelectKeyName(),
                LibrarianTradeFinder.getToggleKeyName(),
                LibrarianTradeFinder.getConfigKeyName()).withStyle(ChatFormatting.AQUA));
    }

    private static void sendStatus(FabricClientCommandSource source) {
        source.sendFeedback(Component.translatable("commands.tradefinder.status.header").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        if (TradeFinder.state == TradeState.IDLE) {
            source.sendFeedback(Component.translatable("commands.tradefinder.status.state-idle").withStyle(ChatFormatting.GRAY));
        } else if (TradeFinder.state == TradeState.SELECT_MANUAL) {
            source.sendFeedback(Component.translatable("commands.tradefinder.status.state-manual").withStyle(ChatFormatting.YELLOW));
        } else {
            String attemptStr = getConfig().maxTries > 0
                    ? (TradeFinder.tries + "/" + getConfig().maxTries)
                    : String.valueOf(TradeFinder.tries);
            source.sendFeedback(Component.translatable("commands.tradefinder.status.state-searching", attemptStr).withStyle(ChatFormatting.GREEN));
        }

        if (TradeFinder.hasValidTarget()) {
            Minecraft mc = Minecraft.getInstance();
            String dist = mc.player != null
                    ? String.format(Locale.ROOT, "%.1f", mc.player.position().distanceTo(Vec3.atCenterOf(TradeFinder.lecternPos)))
                    : "?";
            source.sendFeedback(Component.translatable("commands.tradefinder.status.target-ready",
                    TradeFinder.lecternPos.getX(), TradeFinder.lecternPos.getY(), TradeFinder.lecternPos.getZ(), dist).withStyle(ChatFormatting.GREEN));
        } else {
            source.sendFeedback(Component.translatable("commands.tradefinder.status.target-none").withStyle(ChatFormatting.YELLOW));
        }

        long enabledCount = getConfig().enchantments.values().stream().filter(e -> e.enabled).count();
        Component modeText = getConfig().matchAllSelected
                ? Component.translatable("tradefinderui.options.match.all")
                : Component.translatable("tradefinderui.options.match.any");
        source.sendFeedback(Component.translatable("commands.tradefinder.status.enchants", enabledCount, modeText).withStyle(ChatFormatting.AQUA));
    }

    private static int searchBest(Enchantment enchantment) {
        int maxLvl = enchantment.getMaxLevel();
        int minPrice = EnchantmentMeta.getMinEmeraldPrice(enchantment, maxLvl);
        return TradeFinder.searchSingle(enchantment, maxLvl, minPrice);
    }

    private static void register(String base) {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(literal(base)
                    .executes(context -> {
                        openConfig();
                        return 1;
                    })
                    .then(literal("help").executes(context -> {
                        sendHelp(context.getSource());
                        return 1;
                    }))
                    .then(literal("status").executes(context -> {
                        sendStatus(context.getSource());
                        return 1;
                    }))
                    .then(literal("start").executes(context -> TradeFinder.searchList()))
                    .then(literal("auto").executes(context -> {
                        if (TradeFinder.autoDetect()) {
                            return 1;
                        }
                        context.getSource().sendFeedback(Component.translatable("commands.tradefinder.select.no-librarian-found").withStyle(ChatFormatting.RED));
                        return 0;
                    }))
                    .then(literal("ui").executes(context -> {
                        openConfig();
                        return 1;
                    }))
                    .then(literal("delay")
                        .then(argument("ticks", IntegerArgumentType.integer(0, 100)).executes(context -> {
                            int ticks = IntegerArgumentType.getInteger(context, "ticks");
                            getConfig().actionDelayTicks = ticks;
                            getConfig().slowMode = ticks > 0;
                            getConfig().save();
                            context.getSource().sendFeedback(Component.translatable("commands.tradefinder.delay.set", ticks).withStyle(ChatFormatting.GREEN));
                            return 1;
                        })))
                    .then(literal("minmax").executes(context -> {
                        int count = getConfig().applyMinPriceMaxLevelToSelected();
                        if (count > 0) {
                            context.getSource().sendFeedback(Component.translatable("commands.tradefinder.minmax.applied", count).withStyle(ChatFormatting.GREEN));
                            return 1;
                        }
                        context.getSource().sendFeedback(Component.translatable("commands.tradefinder.search.no-enchantments").withStyle(ChatFormatting.RED));
                        return 0;
                    }))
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
                            .then(literal("best").executes(context -> {
                                Holder<Enchantment> enchantmentRegistryEntry = context.getArgument("enchantment", Holder.class);
                                return searchBest(enchantmentRegistryEntry.value());
                            }))
                            .then(literal("min").executes(context -> {
                                Holder<Enchantment> enchantmentRegistryEntry = context.getArgument("enchantment", Holder.class);
                                return searchBest(enchantmentRegistryEntry.value());
                            }))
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
                        .then(literal("quick")
                            .then(argument("id", StringArgumentType.word())
                                .suggests((context, builder) -> suggestQuickPresets(builder))
                                .executes(context -> {
                                    String id = StringArgumentType.getString(context, "id");
                                    int count = getConfig().applyBuiltInPreset(id);
                                    if (count > 0) {
                                        Component label = Component.translatable("tradefinderui.quick-preset." + id);
                                        context.getSource().sendFeedback(Component.translatable("commands.tradefinder.preset.quick-applied", label, count).withStyle(ChatFormatting.GREEN));
                                        return 1;
                                    }
                                    context.getSource().sendFeedback(Component.translatable("commands.tradefinder.preset.not-found", id).withStyle(ChatFormatting.RED));
                                    return 0;
                                })))
                        .then(literal("save")
                            .then(argument("name", StringArgumentType.word()).executes(context -> {
                                String name = StringArgumentType.getString(context, "name");
                                getConfig().savePreset(name);
                                context.getSource().sendFeedback(Component.translatable("commands.tradefinder.preset.saved", name).withStyle(ChatFormatting.GREEN));
                                return 1;
                            })))
                        .then(literal("load")
                            .then(argument("name", StringArgumentType.word())
                                .suggests((context, builder) -> suggestCustomPresets(builder))
                                .executes(context -> {
                                    String name = StringArgumentType.getString(context, "name");
                                    if (getConfig().applyPreset(name)) {
                                        context.getSource().sendFeedback(Component.translatable("commands.tradefinder.preset.loaded", name).withStyle(ChatFormatting.GREEN));
                                        return 1;
                                    }
                                    context.getSource().sendFeedback(Component.translatable("commands.tradefinder.preset.not-found", name).withStyle(ChatFormatting.RED));
                                    return 0;
                                })))
                        .then(literal("delete")
                            .then(argument("name", StringArgumentType.word())
                                .suggests((context, builder) -> suggestCustomPresets(builder))
                                .executes(context -> {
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
                        context.getSource().sendFeedback(Component.translatable("commands.tradefinder.stop.success").withStyle(ChatFormatting.GREEN));
                        return 1;
                    }))
            );
        });
    }
}
