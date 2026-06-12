package org.papiricoh.create_worldtrade.route;

import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.papiricoh.create_worldtrade.station.blockentity.TradeStationBlockEntity;

import java.util.Iterator;
import java.util.List;

/**
 * Drives every route once per overworld tick: pulls goods from origin buffers into
 * shipments, and delivers shipments whose arrival time has come — rolling a bandit
 * interception chance on the way. Uses the overworld game time as a single, persisted,
 * offline-friendly clock.
 */
public class RouteTickHandler {
    private static final int PULL_INTERVAL = 20; // pull one slot per second per route

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        MinecraftServer server = level.getServer();
        // Only run on the overworld so each route is processed exactly once.
        if (level != server.overworld()) return;

        long now = level.getGameTime();
        RouteSavedData data = RouteSavedData.get(level);
        boolean pulling = now % PULL_INTERVAL == 0;

        for (TradeRoute route : data.getRoutes()) {
            if (pulling) {
                tryPull(server, route, now);
            }
            deliver(server, data, route, now);
        }
    }

    private static void tryPull(MinecraftServer server, TradeRoute route, long now) {
        TradeStationBlockEntity origin = stationAt(server, route.origin());
        if (origin == null) return;
        IItemHandler handler = origin.getItemHandler();
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack extracted = handler.extractItem(slot, handler.getStackInSlot(slot).getMaxStackSize(), false);
            if (!extracted.isEmpty()) {
                route.inTransit().add(new TradeRoute.Shipment(extracted, now + route.deliveryDelayTicks()));
                RouteSavedData.get(server.overworld()).setDirty();
                return; // one batch per pull
            }
        }
    }

    private static void deliver(MinecraftServer server, RouteSavedData data, TradeRoute route, long now) {
        List<TradeRoute.Shipment> shipments = route.inTransit();
        Iterator<TradeRoute.Shipment> it = shipments.iterator();
        boolean changed = false;
        while (it.hasNext()) {
            TradeRoute.Shipment shipment = it.next();
            if (shipment.arrivalGameTime() > now) continue;

            if (server.overworld().getRandom().nextDouble() < RouteManager.banditChance(route.origin(), route.destination())) {
                notifyOwner(server, route, Component.translatable("message.create_worldtrade.route_raided"));
                it.remove();
                changed = true;
                continue;
            }

            TradeStationBlockEntity dest = stationAt(server, route.destination());
            if (dest == null) {
                // Destination not loaded; retry next tick by leaving the shipment queued.
                continue;
            }
            ItemStack leftover = ItemHandlerHelper.insertItemStacked(dest.getItemHandler(), shipment.stack(), false);
            if (!leftover.isEmpty()) {
                // Destination full: keep the leftover queued, arriving immediately next tick.
                shipments.set(shipments.indexOf(shipment), new TradeRoute.Shipment(leftover, now));
                break;
            }
            it.remove();
            changed = true;
        }
        if (changed) data.setDirty();
    }

    private static TradeStationBlockEntity stationAt(MinecraftServer server, GlobalPos pos) {
        ServerLevel level = server.getLevel(pos.dimension());
        if (level == null || !level.hasChunkAt(pos.pos())) return null;
        return level.getBlockEntity(pos.pos()) instanceof TradeStationBlockEntity station ? station : null;
    }

    private static void notifyOwner(MinecraftServer server, TradeRoute route, Component message) {
        ServerPlayer player = server.getPlayerList().getPlayer(route.owner());
        if (player != null) {
            player.sendSystemMessage(message);
        }
    }
}
