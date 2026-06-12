package org.papiricoh.create_worldtrade.station.gui;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.papiricoh.create_worldtrade.AllItems;
import org.papiricoh.create_worldtrade.AllMenus;
import org.papiricoh.create_worldtrade.economy.EconomySavedData;
import org.papiricoh.create_worldtrade.economy.TradeCreditItem;
import org.papiricoh.create_worldtrade.station.blockentity.TradeTerminalBlockEntity;

import javax.annotation.Nullable;

public class TradeTerminalMenu extends AbstractContainerMenu {
    private static final int DEPOSIT_SLOTS = 1;

    @Nullable
    private final TradeTerminalBlockEntity terminal;
    private final ContainerData balance;
    private final Player player;

    public TradeTerminalMenu(int containerId, Inventory playerInventory, @Nullable TradeTerminalBlockEntity terminal) {
        super(AllMenus.TRADE_TERMINAL.get(), containerId);
        this.terminal = terminal;
        this.player = playerInventory.player;

        IItemHandler deposit = terminal != null ? terminal.getDepositBuffer() : new ItemStackHandler(DEPOSIT_SLOTS);
        addSlot(new SlotItemHandler(deposit, 0, 80, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(AllItems.TRADE_CREDIT.get());
            }
        });
        addPlayerInventorySlots(playerInventory);

        // Balance display: server reads the live balance, the client mirrors the synced value.
        this.balance = new SimpleContainerData(1) {
            @Override
            public int get(int index) {
                if (player instanceof ServerPlayer sp && sp.level() instanceof ServerLevel serverLevel) {
                    long bal = EconomySavedData.get(serverLevel).getBalance(sp.getUUID());
                    return (int) Math.min(Integer.MAX_VALUE, bal);
                }
                return super.get(index);
            }
        };
        addDataSlots(balance);
    }

    public int getBalance() {
        return balance.get(0);
    }

    private void addPlayerInventorySlots(Inventory inv) {
        int startY = 84;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, startY + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inv, col, 8 + col * 18, startY + 58));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < DEPOSIT_SLOTS) {
            if (!moveItemStackTo(stack, DEPOSIT_SLOTS, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(AllItems.TRADE_CREDIT.get())) {
            if (!moveItemStackTo(stack, 0, DEPOSIT_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        // Convert any deposited credits into the account balance (server-side).
        if (terminal != null && player instanceof ServerPlayer sp && sp.level() instanceof ServerLevel serverLevel) {
            ItemStackHandler buffer = terminal.getDepositBuffer();
            long total = 0;
            for (int i = 0; i < buffer.getSlots(); i++) {
                ItemStack stack = buffer.getStackInSlot(i);
                total += TradeCreditItem.worth(stack);
                buffer.setStackInSlot(i, ItemStack.EMPTY);
            }
            if (total > 0) {
                EconomySavedData.get(serverLevel).deposit(sp.getUUID(), total);
            }
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return terminal == null || player.blockPosition().closerThan(terminal.getBlockPos(), 8.0);
    }

    @Nullable
    public BlockPos getTerminalPos() {
        return terminal != null ? terminal.getBlockPos() : null;
    }
}
