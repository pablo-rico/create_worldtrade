package org.papiricoh.create_worldtrade;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.papiricoh.create_worldtrade.station.gui.TradeTerminalMenu;

public class AllMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, CreateWorldTrade.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<TradeTerminalMenu>> TRADE_TERMINAL =
            MENUS.register("trade_terminal", () -> new MenuType<>(
                    (containerId, inventory) -> new TradeTerminalMenu(containerId, inventory, null),
                    FeatureFlags.DEFAULT_FLAGS));
}
