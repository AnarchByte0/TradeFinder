package de.greenman999.librariantradefinder;

import de.greenman999.librariantradefinder.config.TradeFinderConfig;
import de.greenman999.librariantradefinder.util.HudUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.HashedStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;


@SuppressWarnings("DuplicatedCode")
public class TradeFinder {

    public static volatile TradeState state = TradeState.IDLE;
    public static Villager villager = null;
    public static BlockPos lecternPos = null;

    public static boolean searchAll = true;

    // When searching a single enchantment
    public static Enchantment enchantment = null;
    public static int maxBookPrice = 0;
    public static int minLevel = 0;

    public static volatile int tries = 0;
    public static volatile Component lastRolledTrade = null;
    public static volatile int targetBuyOfferIndex = -1;

    private static Vec3 prevPos = null;

    private static int placeDelay = 0;
    private static int interactDelay = 0;
    private static int noLecternTicks = 0;
    private static int waitingPacketTicks = 0;
    private static int waitingProfessionTicks = 0;
    private static int buyWaitTicks = 0;

    private static boolean startedBreakLook = false;
    private static boolean startedPlaceLook = false;
    private static boolean startedCheckLook = false;
    private static boolean finishedBreakLook = false;
    private static boolean finishedPlaceLook = false;
    private static boolean finishedCheckLook = false;

    public static void stop() {
        state = TradeState.IDLE;

        enchantment = null;
        maxBookPrice = 0;
        minLevel = 0;
        tries = 0;
        lastRolledTrade = null;
        targetBuyOfferIndex = -1;
        prevPos = null;

        placeDelay = 0;
        interactDelay = 0;
        noLecternTicks = 0;
        waitingPacketTicks = 0;
        waitingProfessionTicks = 0;
        buyWaitTicks = 0;

        startedBreakLook = false;
        startedPlaceLook = false;
        startedCheckLook = false;
        finishedBreakLook = false;
        finishedPlaceLook = false;
        finishedCheckLook = false;

        RotationTools.reset();

        Minecraft mc = Minecraft.getInstance();
        if (mc != null) {
            mc.execute(() -> HudUtils.overlayMessage(Component.literal(""), false));
        }
    }

    public static boolean hasValidTarget() {
        return villager != null && lecternPos != null && !villager.isRemoved();
    }

    public static boolean isTargetInRange() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || !hasValidTarget()) return false;
        Vec3 pos = mc.player.position();
        return pos.distanceTo(Vec3.atCenterOf(lecternPos)) <= 5.5 && pos.distanceTo(villager.position()) <= 6.5;
    }

    public static int searchList() {
        long enabledCount = TradeFinderConfig.INSTANCE.enchantments.values().stream().filter(e -> e.enabled).count();
        if (enabledCount == 0) {
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "commands.tradefinder.search.no-enchantments"));
            return 0;
        }
        if (!hasValidTarget()) {
            autoDetect();
        }
        if (!hasValidTarget()) {
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "commands.tradefinder.start.not-selected"));
            stop();
            return 0;
        }
        if (!isTargetInRange()) {
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "librarian-trade-finder.error.too-far"));
            stop();
            return 0;
        }
        searchAll = true;
        state = TradeState.CHECK;
        tries = 0;
        lastRolledTrade = null;
        targetBuyOfferIndex = -1;
        waitingPacketTicks = 0;
        waitingProfessionTicks = 0;
        buyWaitTicks = 0;
        Component modeText = TradeFinderConfig.INSTANCE.matchAllSelected
                ? Component.translatable("tradefinderui.options.match.all")
                : Component.translatable("tradefinderui.options.match.any");
        HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN, "commands.tradefinder.start.success-list-count", enabledCount, modeText));
        return 1;
    }

    public static int searchSingle(Enchantment enchantment, int minLevel, int maxBookPrice) {
        if (!hasValidTarget()) {
            autoDetect();
        }
        if (!hasValidTarget()) {
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "commands.tradefinder.start.not-selected"));
            stop();
            return 0;
        }
        if (!isTargetInRange()) {
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "librarian-trade-finder.error.too-far"));
            stop();
            return 0;
        }
        TradeFinder.enchantment = enchantment;
        TradeFinder.minLevel = Math.min(minLevel, enchantment.getMaxLevel());
        TradeFinder.maxBookPrice = maxBookPrice;

        searchAll = false;
        state = TradeState.CHECK;
        tries = 0;
        lastRolledTrade = null;
        targetBuyOfferIndex = -1;
        waitingPacketTicks = 0;
        waitingProfessionTicks = 0;
        buyWaitTicks = 0;

        Component enchantName = Enchantment.getFullname(Holder.direct(enchantment), TradeFinder.minLevel);
        HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN, "commands.tradefinder.start.success-single", enchantName, maxBookPrice));
        return 1;
    }

    public static boolean select() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return false;
        HitResult hitResult = mc.player.pick(3.0, 0.0F, false);
        if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK) {
            if (autoDetect()) return true;
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "commands.tradefinder.select.not-looking-at-lectern"));
            return false;
        }
        BlockPos blockPos = ((BlockHitResult) hitResult).getBlockPos();
        Block block = mc.level.getBlockState(blockPos).getBlock();
        if (!(block instanceof LecternBlock)) {
            if (autoDetect()) return true;
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "commands.tradefinder.select.not-looking-at-lectern"));
            return false;
        }

        double closestDistance = Double.POSITIVE_INFINITY;
        Entity closestEntity = null;

        for (Entity entity : mc.level.entitiesForRendering()) {
            Vec3 entityPos = entity.position();
            if (entity instanceof Villager && ((Villager) entity).getVillagerData().profession().is(VillagerProfession.LIBRARIAN) && entityPos.distanceTo(Vec3.atCenterOf(blockPos)) < closestDistance) {
                closestDistance = entityPos.distanceTo(Vec3.atCenterOf(blockPos));
                closestEntity = entity;
            }
        }

        Villager foundVillager = (Villager) closestEntity;
        if (foundVillager == null) {
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "commands.tradefinder.select.no-librarian-found"));
            return false;
        }

        villager = foundVillager;
        lecternPos = blockPos;

        HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN, "commands.tradefinder.select.success"));
        return true;
    }

    public static boolean autoDetect() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return false;
        Vec3 playerPos = mc.player.position();
        double bestVillagerDist = Double.MAX_VALUE;
        Villager bestVillager = null;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof Villager v && v.getVillagerData().profession().is(VillagerProfession.LIBRARIAN)) {
                double d = entity.position().distanceTo(playerPos);
                if (d < bestVillagerDist) {
                    bestVillagerDist = d;
                    bestVillager = v;
                }
            }
        }
        if (bestVillager == null) return false;

        BlockPos origin = bestVillager.blockPosition();
        BlockPos bestLectern = null;
        double bestLecternDist = Double.MAX_VALUE;
        int radius = 6;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -3; y <= 3; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos p = origin.offset(x, y, z);
                    if (mc.level.getBlockState(p).getBlock() instanceof LecternBlock) {
                        double d = Vec3.atCenterOf(p).distanceTo(bestVillager.position());
                        if (d < bestLecternDist) {
                            bestLecternDist = d;
                            bestLectern = p;
                        }
                    }
                }
            }
        }
        if (bestLectern == null) return false;
        villager = bestVillager;
        lecternPos = bestLectern;
        HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN, "commands.tradefinder.select.success"));
        return true;
    }

    public static void selectManual() {
        villager = null;
        lecternPos = null;
        state = TradeState.SELECT_MANUAL;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();

        if (state == TradeState.IDLE) return;
        LocalPlayer player = mc.player;
        if (player == null) return;

        if ((TradeFinder.villager == null || TradeFinder.lecternPos == null || TradeFinder.villager.isRemoved()) && state != TradeState.SELECT_MANUAL) {
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "commands.tradefinder.start.not-selected"));
            stop();
            return;
        }
        if (state != TradeState.SELECT_MANUAL && !isTargetInRange()) {
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "librarian-trade-finder.error.too-far"));
            stop();
            return;
        }

        String attemptStr = LibrarianTradeFinder.getConfig().maxTries > 0
                ? (tries + "/" + LibrarianTradeFinder.getConfig().maxTries)
                : String.valueOf(tries);
        Component lastTrade = lastRolledTrade;
        switch (state) {
            case CHECK, WAITING_FOR_PACKET -> {
                var msg = HudUtils.textTranslatable(ChatFormatting.AQUA, "librarian-trade-finder.actionbar.status.check", attemptStr).copy();
                if (lastTrade != null) msg.append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY)).append(lastTrade);
                HudUtils.overlayMessage(msg, false);
            }
            case BREAK -> {
                var msg = HudUtils.textTranslatable(ChatFormatting.GOLD, "librarian-trade-finder.actionbar.status.break", attemptStr).copy();
                if (lastTrade != null) msg.append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY)).append(lastTrade);
                HudUtils.overlayMessage(msg, false);
            }
            case PLACE -> {
                var msg = HudUtils.textTranslatable(ChatFormatting.GREEN, "librarian-trade-finder.actionbar.status.place", attemptStr).copy();
                if (lastTrade != null) msg.append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY)).append(lastTrade);
                HudUtils.overlayMessage(msg, false);
            }
            case WAITING_TO_BUY, BUY -> HudUtils.overlayMessage(HudUtils.textTranslatable(ChatFormatting.GREEN, "librarian-trade-finder.actionbar.status.buy"), false);
            case SELECT_MANUAL -> HudUtils.overlayMessage(HudUtils.textTranslatable(ChatFormatting.YELLOW, "librarian-trade-finder.actionbar.status.select-manual"), false);
        }

        int actionDelay = Math.max(0, LibrarianTradeFinder.getConfig().actionDelayTicks);

        if ((state == TradeState.CHECK || state == TradeState.WAITING_TO_BUY) && villager.getVillagerData().profession().is(VillagerProfession.LIBRARIAN)) {
            waitingProfessionTicks = 0;
            Vec3 villagerPosition = new Vec3(villager.getX(), villager.getY() + (double) villager.getEyeHeight(Pose.STANDING), villager.getZ());

            if (LibrarianTradeFinder.getConfig().legitMode && actionDelay > 0) {
                if (RotationTools.isRotated && !finishedCheckLook) {
                    finishedCheckLook = true;
                    startedCheckLook = false;
                    RotationTools.isRotated = false;
                } else if (!startedCheckLook && !finishedCheckLook) {
                    RotationTools.smoothLookAt(villagerPosition, 3);
                    startedCheckLook = true;
                    return;
                } else if (!finishedCheckLook) {
                    return;
                }
            } else if (LibrarianTradeFinder.getConfig().legitMode) {
                player.lookAt(EntityAnchorArgument.Anchor.EYES, villagerPosition);
            }

            if (actionDelay > 0 && state == TradeState.CHECK) {
                if (interactDelay > 0) {
                    interactDelay--;
                    return;
                }
                interactDelay = actionDelay;
            }

            InteractionResult result = null;
            if (mc.gameMode != null) {
                EntityHitResult hitResult = new EntityHitResult(villager);
                result = mc.gameMode.interact(mc.player, villager, hitResult, InteractionHand.MAIN_HAND);

                mc.player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
                mc.player.connection.send(ServerboundPunchPacket.INSTANCE);

                mc.player.connection.send(new ServerboundInteractPacket(
                        villager.getId(),
                        InteractionHand.MAIN_HAND,
                        villager.getEyePosition(),
                        false
                ));
            }
            if (result == InteractionResult.SUCCESS) {
                finishedBreakLook = false;
                if (state == TradeState.WAITING_TO_BUY) {
                    buyWaitTicks = 0;
                    state = TradeState.BUY;
                } else {
                    waitingPacketTicks = 0;
                    state = TradeState.WAITING_FOR_PACKET;
                }
            } else {
                HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "librarian-trade-finder.check.interact.failed"));
                stop();
            }

        } else if (state == TradeState.WAITING_FOR_PACKET) {
            waitingPacketTicks++;
            if (waitingPacketTicks >= 40) {
                waitingPacketTicks = 0;
                finishedCheckLook = false;
                state = TradeState.CHECK;
            }

        } else if (state == TradeState.CHECK) {
            // Villager has not claimed the librarian profession yet — watchdog timeout (~7s)
            waitingProfessionTicks++;
            if (waitingProfessionTicks >= 140) {
                waitingProfessionTicks = 0;
                if (mc.level != null && mc.level.getBlockState(lecternPos).getBlock() instanceof LecternBlock) {
                    finishedBreakLook = false;
                    state = TradeState.BREAK;
                } else {
                    finishedPlaceLook = false;
                    state = TradeState.PLACE;
                }
            }

        } else if (state == TradeState.BUY) {
            buyWaitTicks++;
            if (buyWaitTicks > 60) {
                if (player.containerMenu instanceof MerchantMenu) {
                    player.closeContainer();
                }
                boolean shouldDc = LibrarianTradeFinder.getConfig().autoDisconnect;
                HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.YELLOW, "librarian-trade-finder.autobuy.timeout"));
                stop();
                if (shouldDc) disconnectAfterFound();
                return;
            }
            if (player.containerMenu instanceof MerchantMenu menu && !menu.getOffers().isEmpty()) {
                var offers = menu.getOffers();
                int recipeIdx = targetBuyOfferIndex;
                if (recipeIdx < 0 || recipeIdx >= offers.size() || !offers.get(recipeIdx).getResult().is(Items.ENCHANTED_BOOK)) {
                    recipeIdx = -1;
                    for (int i = 0; i < offers.size(); i++) {
                        if (offers.get(i).getResult().is(Items.ENCHANTED_BOOK)) {
                            recipeIdx = i;
                            break;
                        }
                    }
                }
                if (recipeIdx < 0) {
                    player.closeContainer();
                    boolean shouldDc = LibrarianTradeFinder.getConfig().autoDisconnect;
                    stop();
                    if (shouldDc) disconnectAfterFound();
                    return;
                }
                MerchantOffer offer = offers.get(recipeIdx);
                ItemStack costA = offer.getCostA();
                ItemStack costB = offer.getCostB();
                boolean hasA = costA.isEmpty() || countItem(player.getInventory(), costA.getItem()) >= costA.getCount();
                boolean hasB = costB.isEmpty() || countItem(player.getInventory(), costB.getItem()) >= costB.getCount();
                if (!hasA || !hasB) {
                    player.closeContainer();
                    boolean shouldDc = LibrarianTradeFinder.getConfig().autoDisconnect;
                    HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.YELLOW, "librarian-trade-finder.autobuy.missing-items"));
                    stop();
                    if (shouldDc) disconnectAfterFound();
                    return;
                }
                menu.setSelectionHint(recipeIdx);
                menu.tryMoveItems(recipeIdx);
                player.connection.send(new ServerboundSelectTradePacket(recipeIdx));
                if (mc.gameMode != null) {
                    mc.gameMode.handleContainerInput(menu.containerId, 2, 0, ContainerInput.PICKUP, player);
                    for (int s = 3; s < menu.slots.size(); s++) {
                        if (!menu.slots.get(s).hasItem()) {
                            mc.gameMode.handleContainerInput(menu.containerId, s, 0, ContainerInput.PICKUP, player);
                            break;
                        }
                    }
                }
                player.closeContainer();
                boolean shouldDc = LibrarianTradeFinder.getConfig().autoDisconnect;
                HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN, "librarian-trade-finder.autobuy.success"));
                stop();
                if (shouldDc) disconnectAfterFound();
            }

        } else if (state == TradeState.BREAK) {
            BlockPos toPlace = lecternPos.below();
            if (LibrarianTradeFinder.getConfig().legitMode && actionDelay > 0) {
                if (RotationTools.isRotated && !finishedBreakLook) {
                    finishedBreakLook = true;
                    startedBreakLook = false;
                    RotationTools.isRotated = false;
                } else if (!startedBreakLook && !finishedBreakLook) {
                    RotationTools.smoothLookAt(new Vec3(toPlace.getX() + 0.5, toPlace.getY() + 1.0, toPlace.getZ() + 0.5), 3);
                    startedBreakLook = true;
                    return;
                } else if (!finishedBreakLook) {
                    return;
                }
            } else if (LibrarianTradeFinder.getConfig().legitMode) {
                player.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(toPlace.getX() + 0.5, toPlace.getY() + 1.0, toPlace.getZ() + 0.5));
            }
            Inventory inventory = player.getInventory();
            ItemStack mainHand = inventory.getSelectedItem();
            if (mainHand.is(ItemTags.AXES)) {
                int remainingDurability = mainHand.getMaxDamage() - mainHand.getDamageValue();
                if (remainingDurability <= 5 && LibrarianTradeFinder.getConfig().preventAxeBreaking) {
                    stop();
                    HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "librarian-trade-finder.break.axe.breaking"));
                    return;
                }
            }
            if (mc.level != null && mc.level.getBlockState(lecternPos).getBlock() instanceof LecternBlock && mc.gameMode != null) {
                player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
                mc.gameMode.continueDestroyBlock(lecternPos, Direction.UP);
                player.connection.send(ServerboundPunchPacket.INSTANCE);
            } else {
                finishedPlaceLook = false;
                state = TradeState.PLACE;
                if (LibrarianTradeFinder.getConfig().tpToVillager && mc.getConnection() != null) {
                    prevPos = mc.player.position();
                    mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(villager.getX(), villager.getY(), villager.getZ(), true, false));
                }
            }

        } else if (state == TradeState.PLACE) {
            if (LibrarianTradeFinder.getConfig().tpToVillager && mc.getConnection() != null && prevPos != null) {
                mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(prevPos.x, prevPos.y, prevPos.z, true, false));
                prevPos = null;
            }

            BlockPos toPlace = lecternPos.below();
            if (LibrarianTradeFinder.getConfig().legitMode && actionDelay > 0) {
                if (RotationTools.isRotated && !finishedPlaceLook) {
                    finishedPlaceLook = true;
                    startedPlaceLook = false;
                    RotationTools.isRotated = false;
                } else if (!startedPlaceLook && !finishedPlaceLook) {
                    RotationTools.smoothLookAt(new Vec3(toPlace.getX() + 0.5, toPlace.getY() + 1.0, toPlace.getZ() + 0.5), 3);
                    startedPlaceLook = true;
                    return;
                } else if (!finishedPlaceLook) {
                    return;
                }

            } else if (LibrarianTradeFinder.getConfig().legitMode) {
                player.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(toPlace.getX() + 0.5, toPlace.getY() + 1.0, toPlace.getZ() + 0.5));
            }

            if (actionDelay > 0) {
                if (placeDelay > 0) {
                    placeDelay--;
                    return;
                }
                placeDelay = actionDelay;
            }

            if (!mc.player.getOffhandItem().getItem().equals(Items.LECTERN) && mc.gameMode != null) {
                boolean swapped = false;
                if (mc.player.inventoryMenu == mc.player.containerMenu) {
                    for (int i = 9; i < 45; i++) {
                        if (mc.player.getInventory().getItem(i >= 36 ? i - 36 : i).getItem() == Items.LECTERN) {
                            boolean itemInOffhand = !mc.player.getOffhandItem().isEmpty();
                            var container = mc.player.containerMenu;

                            ContainerInput pickupInput = ContainerInput.PICKUP;
                            Int2ObjectMap<HashedStack> emptyChangedSlots = new Int2ObjectOpenHashMap<>();
                            HashedStack emptyCarried = HashedStack.EMPTY;
                            int stateId = container.getStateId();

                            mc.player.connection.send(new ServerboundContainerClickPacket(
                                    container.containerId,
                                    stateId,
                                    (short) i,
                                    (byte) 0,
                                    pickupInput,
                                    emptyChangedSlots,
                                    emptyCarried
                            ));

                            mc.player.connection.send(new ServerboundContainerClickPacket(
                                    container.containerId,
                                    stateId,
                                    (short) 45,
                                    (byte) 0,
                                    pickupInput,
                                    emptyChangedSlots,
                                    emptyCarried
                            ));

                            if (itemInOffhand) {
                                mc.player.connection.send(new ServerboundContainerClickPacket(
                                        container.containerId,
                                        stateId,
                                        (short) i,
                                        (byte) 0,
                                        pickupInput,
                                        emptyChangedSlots,
                                        emptyCarried
                                ));
                            }

                            swapped = true;
                            break;
                        }
                    }
                } else {
                    for (int i = 0; i < 9; i++) {
                        if (mc.player.getInventory().getItem(i).getItem() == Items.LECTERN) {
                            if (i != mc.player.getInventory().getSelectedSlot()) {
                                mc.player.getInventory().setSelectedSlot(i);
                                mc.player.connection.send(new ServerboundSetCarriedItemPacket(i));
                            }

                            mc.player.connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN));
                            swapped = true;
                            break;
                        }
                    }
                }
                if (swapped) {
                    noLecternTicks = 0;
                    return;
                }
                noLecternTicks++;
                if (noLecternTicks > 40) {
                    HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "librarian-trade-finder.place.no-lectern"));
                    stop();
                }
                return;
            }

            noLecternTicks = 0;
            BlockHitResult hit = new BlockHitResult(new Vec3(lecternPos.getX(), lecternPos.getY(),
                    lecternPos.getZ()), Direction.UP, lecternPos.below(), false);
            if (mc.gameMode != null) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.OFF_HAND, hit);
                player.swing(InteractionHand.OFF_HAND, SwingAnimation.DEFAULT, true);
                player.connection.send(ServerboundPunchPacket.INSTANCE);
            }

            finishedCheckLook = false;
            waitingProfessionTicks = 0;
            interactDelay = actionDelay;
            state = TradeState.CHECK;
        } else if (state == TradeState.SELECT_MANUAL) {
            if (villager != null && lecternPos != null) {
                state = TradeState.IDLE;
            }
        }
    }

    private static int countItem(Inventory inventory, Item item) {
        int total = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        ItemStack offhand = inventory.getItem(40);
        if (offhand.is(item)) {
            total += offhand.getCount();
        }
        return total;
    }

    public static void disconnectAfterFound() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return;
        mc.execute(() -> {
            if (mc.getConnection() != null) {
                mc.getConnection().getConnection().disconnect(Component.translatable("librarian-trade-finder.autodisconnect.reason"));
            }
        });
    }
}
