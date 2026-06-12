package org.papiricoh.create_worldtrade.route;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** A directed link that ships goods from an origin station to a destination station. */
public class TradeRoute {
    private final UUID id;
    private final UUID owner;
    private final GlobalPos origin;
    private final GlobalPos destination;
    private final int deliveryDelayTicks;
    private final List<Shipment> inTransit = new ArrayList<>();

    public TradeRoute(UUID id, UUID owner, GlobalPos origin, GlobalPos destination, int deliveryDelayTicks) {
        this.id = id;
        this.owner = owner;
        this.origin = origin;
        this.destination = destination;
        this.deliveryDelayTicks = deliveryDelayTicks;
    }

    public UUID id() { return id; }
    public UUID owner() { return owner; }
    public GlobalPos origin() { return origin; }
    public GlobalPos destination() { return destination; }
    public int deliveryDelayTicks() { return deliveryDelayTicks; }
    public List<Shipment> inTransit() { return inTransit; }

    public boolean touches(GlobalPos pos) {
        return origin.equals(pos) || destination.equals(pos);
    }

    /** A batch of goods travelling along the route, arriving at a fixed game time. */
    public record Shipment(ItemStack stack, long arrivalGameTime) {}

    // --- Serialization ---

    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("id", id);
        tag.putUUID("owner", owner);
        tag.put("origin", saveGlobalPos(origin));
        tag.put("destination", saveGlobalPos(destination));
        tag.putInt("delay", deliveryDelayTicks);
        ListTag shipments = new ListTag();
        for (Shipment shipment : inTransit) {
            CompoundTag s = new CompoundTag();
            s.put("stack", shipment.stack().save(registries, new CompoundTag()));
            s.putLong("arrival", shipment.arrivalGameTime());
            shipments.add(s);
        }
        tag.put("shipments", shipments);
        return tag;
    }

    public static TradeRoute load(CompoundTag tag, HolderLookup.Provider registries) {
        TradeRoute route = new TradeRoute(
                tag.getUUID("id"),
                tag.getUUID("owner"),
                loadGlobalPos(tag.getCompound("origin")),
                loadGlobalPos(tag.getCompound("destination")),
                tag.getInt("delay"));
        ListTag shipments = tag.getList("shipments", Tag.TAG_COMPOUND);
        for (int i = 0; i < shipments.size(); i++) {
            CompoundTag s = shipments.getCompound(i);
            ItemStack stack = ItemStack.parseOptional(registries, s.getCompound("stack"));
            if (!stack.isEmpty()) {
                route.inTransit.add(new Shipment(stack, s.getLong("arrival")));
            }
        }
        return route;
    }

    private static CompoundTag saveGlobalPos(GlobalPos pos) {
        CompoundTag tag = new CompoundTag();
        tag.putString("dim", pos.dimension().location().toString());
        tag.putInt("x", pos.pos().getX());
        tag.putInt("y", pos.pos().getY());
        tag.putInt("z", pos.pos().getZ());
        return tag;
    }

    private static GlobalPos loadGlobalPos(CompoundTag tag) {
        ResourceKey<Level> dim = ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.parse(tag.getString("dim")));
        return GlobalPos.of(dim, new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z")));
    }
}
