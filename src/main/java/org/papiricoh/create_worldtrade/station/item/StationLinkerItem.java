package org.papiricoh.create_worldtrade.station.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import org.papiricoh.create_worldtrade.route.RouteManager;
import org.papiricoh.create_worldtrade.route.RouteSavedData;
import org.papiricoh.create_worldtrade.route.TradeRoute;
import org.papiricoh.create_worldtrade.station.blockentity.TradeStationBlockEntity;

import java.util.List;

/**
 * Right-click a trade station to set it as the route origin, then right-click another to
 * create the route. Sneak + right-click a station to cut all routes attached to it.
 */
public class StationLinkerItem extends Item {
    private static final String ORIGIN_KEY = "linker_origin";

    public StationLinkerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)
                || !(level.getBlockEntity(pos) instanceof TradeStationBlockEntity)
                || context.getPlayer() == null) {
            return InteractionResult.PASS;
        }

        ItemStack linker = context.getItemInHand();
        GlobalPos station = GlobalPos.of(serverLevel.dimension(), pos);

        if (context.getPlayer().isShiftKeyDown()) {
            boolean cut = RouteSavedData.get(serverLevel).removeByStation(station);
            feedback(context, cut ? "message.create_worldtrade.route_cut"
                    : "message.create_worldtrade.route_none");
            clearOrigin(linker);
            return InteractionResult.CONSUME;
        }

        GlobalPos origin = readOrigin(linker);
        if (origin == null) {
            writeOrigin(linker, station);
            feedback(context, "message.create_worldtrade.origin_set");
            return InteractionResult.CONSUME;
        }

        if (origin.equals(station)) {
            feedback(context, "message.create_worldtrade.same_station");
            return InteractionResult.CONSUME;
        }

        TradeRoute route = RouteManager.createRoute(serverLevel, context.getPlayer().getUUID(), origin, station);
        clearOrigin(linker);
        context.getPlayer().sendSystemMessage(Component.translatable(
                "message.create_worldtrade.route_created", route.deliveryDelayTicks() / 20));
        return InteractionResult.CONSUME;
    }

    private static void feedback(UseOnContext context, String key) {
        if (context.getPlayer() != null) {
            context.getPlayer().sendSystemMessage(Component.translatable(key));
        }
    }

    private static GlobalPos readOrigin(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return null;
        CompoundTag tag = data.copyTag();
        if (!tag.contains(ORIGIN_KEY)) return null;
        CompoundTag o = tag.getCompound(ORIGIN_KEY);
        ResourceKey<Level> dim = ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
                ResourceLocation.parse(o.getString("dim")));
        return GlobalPos.of(dim, new BlockPos(o.getInt("x"), o.getInt("y"), o.getInt("z")));
    }

    private static void writeOrigin(ItemStack stack, GlobalPos pos) {
        CompoundTag o = new CompoundTag();
        o.putString("dim", pos.dimension().location().toString());
        o.putInt("x", pos.pos().getX());
        o.putInt("y", pos.pos().getY());
        o.putInt("z", pos.pos().getZ());
        stack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.put(ORIGIN_KEY, o)));
    }

    private static void clearOrigin(ItemStack stack) {
        stack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.remove(ORIGIN_KEY)));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        GlobalPos origin = readOrigin(stack);
        if (origin != null) {
            tooltip.add(Component.translatable("item.create_worldtrade.station_linker.origin",
                    origin.pos().getX(), origin.pos().getY(), origin.pos().getZ()).withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("item.create_worldtrade.station_linker.hint")
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
