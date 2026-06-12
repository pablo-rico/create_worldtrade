package org.papiricoh.create_worldtrade;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.papiricoh.create_worldtrade.station.blockentity.TradeStationBlockEntity;
import org.papiricoh.create_worldtrade.station.blockentity.TradeTerminalBlockEntity;

public class AllBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CreateWorldTrade.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TradeTerminalBlockEntity>> TRADE_TERMINAL =
            BLOCK_ENTITIES.register("trade_terminal", () -> BlockEntityType.Builder.of(
                    TradeTerminalBlockEntity::new, AllBlocks.TRADE_TERMINAL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TradeStationBlockEntity>> TRADE_STATION =
            BLOCK_ENTITIES.register("trade_station", () -> BlockEntityType.Builder.of(
                    TradeStationBlockEntity::new, AllBlocks.TRADE_STATION.get()).build(null));
}
