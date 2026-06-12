package org.papiricoh.create_worldtrade.faction;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.LinkedHashMap;
import java.util.Map;

/** Persists NPC factions and their evolving market prices. Seeds a default faction. */
public class FactionSavedData extends SavedData {
    private static final String NAME = "create_worldtrade_factions";

    private final Map<String, Faction> factions = new LinkedHashMap<>();

    public static FactionSavedData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                new Factory<>(FactionSavedData::seeded, FactionSavedData::load), NAME);
    }

    public Map<String, Faction> getFactions() {
        return factions;
    }

    public Faction get(String id) {
        return factions.get(id);
    }

    private static FactionSavedData seeded() {
        FactionSavedData data = new FactionSavedData();
        Faction guild = new Faction("merchants_guild", "Merchants Guild");
        guild.list(Items.IRON_INGOT, 8, Faction.REFERENCE_STOCK);
        guild.list(Items.GOLD_INGOT, 12, Faction.REFERENCE_STOCK);
        guild.list(Items.DIAMOND, 40, 16);
        guild.list(Items.WHEAT, 1, 256);
        data.factions.put(guild.id(), guild);
        data.setDirty();
        return data;
    }

    public static FactionSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        FactionSavedData data = new FactionSavedData();
        ListTag list = tag.getList("factions", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            Faction faction = Faction.load(list.getCompound(i));
            data.factions.put(faction.id(), faction);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        factions.values().forEach(faction -> list.add(faction.save()));
        tag.put("factions", list);
        return tag;
    }
}
