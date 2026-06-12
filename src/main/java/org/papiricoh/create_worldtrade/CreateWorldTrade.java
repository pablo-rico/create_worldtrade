package org.papiricoh.create_worldtrade;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.papiricoh.create_worldtrade.route.RouteTickHandler;
import org.papiricoh.create_worldtrade.station.gui.TradeTerminalScreen;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(CreateWorldTrade.MODID)
public class CreateWorldTrade {

    public static final String MODID = "create_worldtrade";
    private static final Logger LOGGER = LogUtils.getLogger();

    public CreateWorldTrade(IEventBus modEventBus, ModContainer modContainer) {
        AllDataComponents.DATA_COMPONENTS.register(modEventBus);

        AllBlocks.BLOCKS.register(modEventBus);
        AllItems.ITEMS.register(modEventBus);
        AllBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        AllMenus.MENUS.register(modEventBus);
        AllCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(Config::onLoad);
        modEventBus.addListener(AllCapabilities::registerCapabilities);

        // Server-side route processing (delivery scheduling + bandit interception).
        NeoForge.EVENT_BUS.register(RouteTickHandler.class);
        // Cutting routes when a station/terminal is broken.
        NeoForge.EVENT_BUS.register(org.papiricoh.create_worldtrade.route.RouteBreakHandler.class);
        // /worldtrade command (balance, market, sell, routes).
        NeoForge.EVENT_BUS.register(org.papiricoh.create_worldtrade.command.WorldTradeCommands.class);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(CreateWorldTrade::onRegisterScreens);
        }

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        LOGGER.info("Create: World Trade loaded");
    }

    private static void onRegisterScreens(final RegisterMenuScreensEvent event) {
        event.register(AllMenus.TRADE_TERMINAL.get(), TradeTerminalScreen::new);
    }
}
