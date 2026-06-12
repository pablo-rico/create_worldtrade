package org.papiricoh.create_worldtrade.station.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.papiricoh.create_worldtrade.station.blockentity.TradeTerminalBlockEntity;
import org.papiricoh.create_worldtrade.station.gui.TradeTerminalMenu;

import javax.annotation.Nullable;

public class TradeTerminalBlock extends BaseEntityBlock {
    public static final MapCodec<TradeTerminalBlock> CODEC = simpleCodec(TradeTerminalBlock::new);

    public TradeTerminalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TradeTerminalBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (level.getBlockEntity(pos) instanceof TradeTerminalBlockEntity terminal) {
            MenuProvider provider = new SimpleMenuProvider(
                    (containerId, inventory, p) -> new TradeTerminalMenu(containerId, inventory, terminal),
                    Component.translatable("block.create_worldtrade.trade_terminal"));
            player.openMenu(provider);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}
