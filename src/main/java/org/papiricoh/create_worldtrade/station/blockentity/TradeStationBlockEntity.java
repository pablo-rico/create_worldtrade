package org.papiricoh.create_worldtrade.station.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.papiricoh.create_worldtrade.AllBlockEntities;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * A node of the trade network. Its internal buffer is exposed as an {@link IItemHandler}
 * so Create automation can push goods in (at an origin) or pull goods out (at a
 * destination). Routes move items between two stations' buffers.
 */
public class TradeStationBlockEntity extends BlockEntity {
    public static final int SLOT_COUNT = 9;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    @Nullable
    private UUID owner;

    public TradeStationBlockEntity(BlockPos pos, BlockState state) {
        super(AllBlockEntities.TRADE_STATION.get(), pos, state);
    }

    public IItemHandler getItemHandler() {
        return inventory;
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    @Nullable
    public UUID getOwner() {
        return owner;
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.put("inventory", inventory.serializeNBT(provider));
        if (owner != null) {
            tag.putUUID("owner", owner);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        if (tag.contains("inventory")) {
            inventory.deserializeNBT(provider, tag.getCompound("inventory"));
        }
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }
}
