package org.papiricoh.create_worldtrade.route;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Persists every trade route on the server (stored on the overworld data storage). */
public class RouteSavedData extends SavedData {
    private static final String NAME = "create_worldtrade_routes";

    private final List<TradeRoute> routes = new ArrayList<>();

    public static RouteSavedData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                new Factory<>(RouteSavedData::new, RouteSavedData::load), NAME);
    }

    public List<TradeRoute> getRoutes() {
        return routes;
    }

    public void add(TradeRoute route) {
        routes.add(route);
        setDirty();
    }

    /** Removes (cuts) every route whose origin or destination is the given station. */
    public boolean removeByStation(GlobalPos station) {
        boolean removed = routes.removeIf(route -> route.touches(station));
        if (removed) setDirty();
        return removed;
    }

    public List<TradeRoute> routesForOwner(UUID owner) {
        return routes.stream().filter(r -> owner.equals(r.owner())).toList();
    }

    public static RouteSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        RouteSavedData data = new RouteSavedData();
        ListTag list = tag.getList("routes", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            data.routes.add(TradeRoute.load(list.getCompound(i), registries));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (TradeRoute route : routes) {
            list.add(route.save(registries));
        }
        tag.put("routes", list);
        return tag;
    }
}
