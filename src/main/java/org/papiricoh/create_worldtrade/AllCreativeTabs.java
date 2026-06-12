package org.papiricoh.create_worldtrade;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.papiricoh.create_worldtrade.economy.TradeCreditItem;

public class AllCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateWorldTrade.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> WORLD_TRADE_TAB =
            CREATIVE_MODE_TABS.register("world_trade_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.create_worldtrade.world_trade_tab"))
                    .icon(() -> TradeCreditItem.of(100))
                    .displayItems((parameters, output) -> {
                        output.accept(AllItems.TRADE_TERMINAL.value());
                        output.accept(AllItems.TRADE_STATION.value());
                        output.accept(AllItems.STATION_LINKER.value());
                        // Currency denominations.
                        output.accept(TradeCreditItem.of(1));
                        output.accept(TradeCreditItem.of(10));
                        output.accept(TradeCreditItem.of(100));
                    }).build());
}
