package org.papiricoh.create_worldtrade.route;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.papiricoh.create_worldtrade.station.blockentity.TradeStationBlockEntity;

/** Cuts every route attached to a trade station when that station is broken. */
public class RouteBreakHandler {
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos pos = event.getPos();
        if (!(level.getBlockEntity(pos) instanceof TradeStationBlockEntity)) return;

        GlobalPos station = GlobalPos.of(level.dimension(), pos);
        boolean cut = RouteSavedData.get(level).removeByStation(station);
        if (cut && event.getPlayer() != null) {
            event.getPlayer().sendSystemMessage(Component.translatable("message.create_worldtrade.route_cut"));
        }
    }
}
