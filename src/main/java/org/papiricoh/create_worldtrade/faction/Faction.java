package org.papiricoh.create_worldtrade.faction;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.HashMap;
import java.util.Map;

/**
 * An NPC trading faction with a simple supply/demand model: each commodity has a base
 * price and a current stock. The more stock the faction holds, the cheaper it is (and
 * the less it pays to buy more); scarcity pushes prices up.
 */
public class Faction {
    /** Stock level at which a commodity trades at exactly its base price. */
    public static final int REFERENCE_STOCK = 64;
    private static final double MIN_MULT = 0.25;
    private static final double MAX_MULT = 4.0;

    private final String id;
    private String name;
    private final Map<ResourceLocation, Double> basePrice = new HashMap<>();
    private final Map<ResourceLocation, Integer> stock = new HashMap<>();

    public Faction(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String id() { return id; }
    public String name() { return name; }
    public Map<ResourceLocation, Double> basePrices() { return basePrice; }

    public void list(Item item, double price, int initialStock) {
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
        basePrice.put(key, price);
        stock.put(key, initialStock);
    }

    public boolean trades(Item item) {
        return basePrice.containsKey(BuiltInRegistries.ITEM.getKey(item));
    }

    private double multiplier(ResourceLocation key) {
        int s = Math.max(1, stock.getOrDefault(key, 0));
        return Math.max(MIN_MULT, Math.min(MAX_MULT, (double) REFERENCE_STOCK / s));
    }

    /** Price the player pays to buy one unit from the faction. */
    public long buyPrice(Item item) {
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
        Double base = basePrice.get(key);
        if (base == null) return 0;
        return Math.max(1, Math.round(base * multiplier(key)));
    }

    /** Price the faction pays the player to sell one unit (slightly below buy price). */
    public long sellPrice(Item item) {
        return Math.max(1, Math.round(buyPrice(item) * 0.8));
    }

    public int getStock(Item item) {
        return stock.getOrDefault(BuiltInRegistries.ITEM.getKey(item), 0);
    }

    /** Player buys {@code qty} from faction: stock drops (prices rise). */
    public void onPlayerBought(Item item, int qty) {
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
        stock.merge(key, -qty, Integer::sum);
        if (stock.get(key) < 0) stock.put(key, 0);
    }

    /** Player sells {@code qty} to faction: stock rises (prices fall). */
    public void onPlayerSold(Item item, int qty) {
        stock.merge(BuiltInRegistries.ITEM.getKey(item), qty, Integer::sum);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", id);
        tag.putString("name", name);
        ListTag entries = new ListTag();
        for (var e : basePrice.entrySet()) {
            CompoundTag entry = new CompoundTag();
            entry.putString("item", e.getKey().toString());
            entry.putDouble("base", e.getValue());
            entry.putInt("stock", stock.getOrDefault(e.getKey(), 0));
            entries.add(entry);
        }
        tag.put("commodities", entries);
        return tag;
    }

    public static Faction load(CompoundTag tag) {
        Faction faction = new Faction(tag.getString("id"), tag.getString("name"));
        ListTag entries = tag.getList("commodities", Tag.TAG_COMPOUND);
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entry = entries.getCompound(i);
            ResourceLocation key = ResourceLocation.parse(entry.getString("item"));
            faction.basePrice.put(key, entry.getDouble("base"));
            faction.stock.put(key, entry.getInt("stock"));
        }
        return faction;
    }
}
