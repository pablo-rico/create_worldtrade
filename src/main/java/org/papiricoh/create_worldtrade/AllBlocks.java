package org.papiricoh.create_worldtrade;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.papiricoh.create_worldtrade.station.block.TradeStationBlock;
import org.papiricoh.create_worldtrade.station.block.TradeTerminalBlock;

public class AllBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, CreateWorldTrade.MODID);

    public static final DeferredHolder<Block, TradeTerminalBlock> TRADE_TERMINAL = BLOCKS.register("trade_terminal",
            () -> new TradeTerminalBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f, 6.0f).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, TradeStationBlock> TRADE_STATION = BLOCKS.register("trade_station",
            () -> new TradeStationBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(3.0f, 6.0f).requiresCorrectToolForDrops()));
}
