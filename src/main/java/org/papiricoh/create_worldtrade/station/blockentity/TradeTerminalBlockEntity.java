package org.papiricoh.create_worldtrade.station.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.papiricoh.create_worldtrade.AllBlockEntities;
import org.papiricoh.create_worldtrade.AllItems;

/**
 * The management block of the trade network. Holds a single deposit slot: credits left
 * here are converted into the player's account balance when the menu is closed.
 */
public class TradeTerminalBlockEntity extends BlockEntity {
    private final ItemStackHandler depositBuffer = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(AllItems.TRADE_CREDIT.get());
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public TradeTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(AllBlockEntities.TRADE_TERMINAL.get(), pos, state);
    }

    public ItemStackHandler getDepositBuffer() {
        return depositBuffer;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.put("deposit", depositBuffer.serializeNBT(provider));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        if (tag.contains("deposit")) {
            depositBuffer.deserializeNBT(provider, tag.getCompound("deposit"));
        }
    }
}
