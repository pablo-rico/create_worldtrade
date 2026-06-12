package org.papiricoh.create_worldtrade.route;

import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import org.papiricoh.create_worldtrade.Config;

import java.util.UUID;

/** Helpers for creating routes and deriving distance-based cost/time. */
public class RouteManager {

    /** Straight-line distance between two stations, or {@link Double#MAX_VALUE} across dimensions. */
    public static double distance(GlobalPos a, GlobalPos b) {
        if (!a.dimension().equals(b.dimension())) {
            return Double.MAX_VALUE;
        }
        return Math.sqrt(a.pos().distSqr(b.pos()));
    }

    public static int deliveryDelayTicks(GlobalPos origin, GlobalPos destination) {
        double dist = distance(origin, destination);
        if (dist == Double.MAX_VALUE) {
            // Inter-dimensional shipments take a flat, long time.
            return Config.minDeliveryTicks + 6000;
        }
        return Config.minDeliveryTicks + (int) Math.round(dist * Config.ticksPerBlock);
    }

    /** Probability (0-1) a shipment is intercepted by bandits, scaled with distance. */
    public static double banditChance(GlobalPos origin, GlobalPos destination) {
        double dist = distance(origin, destination);
        if (dist == Double.MAX_VALUE) {
            dist = 4000;
        }
        return Math.min(0.9, Config.banditChancePer1000Blocks * (dist / 1000.0));
    }

    public static TradeRoute createRoute(ServerLevel level, UUID owner, GlobalPos origin, GlobalPos destination) {
        TradeRoute route = new TradeRoute(UUID.randomUUID(), owner, origin, destination,
                deliveryDelayTicks(origin, destination));
        RouteSavedData.get(level).add(route);
        return route;
    }
}
