package org.papiricoh.create_worldtrade.economy;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Per-player credit balances, persisted on the overworld's data storage so the economy
 * survives restarts and works whether or not the player is online.
 */
public class EconomySavedData extends SavedData {
    private static final String NAME = "create_worldtrade_economy";

    private final Map<UUID, Long> balances = new HashMap<>();

    public static EconomySavedData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                new Factory<>(EconomySavedData::new, EconomySavedData::load), NAME);
    }

    public long getBalance(UUID player) {
        return balances.getOrDefault(player, 0L);
    }

    public void deposit(UUID player, long amount) {
        if (amount <= 0) return;
        balances.merge(player, amount, Long::sum);
        setDirty();
    }

    /** Removes up to {@code amount}; returns true only if the full amount was available. */
    public boolean withdraw(UUID player, long amount) {
        if (amount <= 0) return true;
        long current = getBalance(player);
        if (current < amount) return false;
        balances.put(player, current - amount);
        setDirty();
        return true;
    }

    public static EconomySavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        EconomySavedData data = new EconomySavedData();
        ListTag list = tag.getList("balances", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            data.balances.put(entry.getUUID("player"), entry.getLong("amount"));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        balances.forEach((player, amount) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("player", player);
            entry.putLong("amount", amount);
            list.add(entry);
        });
        tag.put("balances", list);
        return tag;
    }
}
