package org.papiricoh.create_worldtrade;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class AllCapabilities {
    // Exposes the trade station buffer as an IItemHandler so Create funnels, belts and
    // packagers can insert/extract goods to be shipped along a route.
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                AllBlockEntities.TRADE_STATION.get(),
                (station, direction) -> station.getItemHandler()
        );
    }
}
