package org.papiricoh.create_worldtrade;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.papiricoh.create_worldtrade.economy.TradeCreditItem;
import org.papiricoh.create_worldtrade.station.item.StationLinkerItem;

public class AllItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, CreateWorldTrade.MODID);

    // Block items
    public static final DeferredHolder<Item, BlockItem> TRADE_TERMINAL = ITEMS.register("trade_terminal",
            () -> new BlockItem(AllBlocks.TRADE_TERMINAL.value(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> TRADE_STATION = ITEMS.register("trade_station",
            () -> new BlockItem(AllBlocks.TRADE_STATION.value(), new Item.Properties()));

    // Currency item. The stored credit value lives in a data component so a single
    // item can represent several denominations (x1, x10, x100, ...).
    public static final DeferredHolder<Item, TradeCreditItem> TRADE_CREDIT = ITEMS.register("trade_credit",
            () -> new TradeCreditItem(new Item.Properties().stacksTo(64)
                    .component(AllDataComponents.CREDIT_VALUE.get(), 1)));

    // Tool used to link two trade stations into a route (and to sever them).
    public static final DeferredHolder<Item, StationLinkerItem> STATION_LINKER = ITEMS.register("station_linker",
            () -> new StationLinkerItem(new Item.Properties().stacksTo(1)));
}
