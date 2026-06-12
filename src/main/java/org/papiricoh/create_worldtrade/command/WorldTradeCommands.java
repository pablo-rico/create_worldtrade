package org.papiricoh.create_worldtrade.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.papiricoh.create_worldtrade.economy.EconomySavedData;
import org.papiricoh.create_worldtrade.faction.Faction;
import org.papiricoh.create_worldtrade.faction.FactionSavedData;
import org.papiricoh.create_worldtrade.route.RouteSavedData;

/**
 * Player-facing entry point for the systems that don't have a GUI yet: check balance,
 * browse a faction's prices, sell the held stack, and list your routes.
 */
public class WorldTradeCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("worldtrade")
                .then(Commands.literal("balance").executes(ctx -> balance(ctx.getSource())))
                .then(Commands.literal("routes").executes(ctx -> routes(ctx.getSource())))
                .then(Commands.literal("market")
                        .then(Commands.argument("faction", StringArgumentType.word())
                                .executes(ctx -> market(ctx.getSource(), StringArgumentType.getString(ctx, "faction")))))
                .then(Commands.literal("sell")
                        .then(Commands.argument("faction", StringArgumentType.word())
                                .executes(ctx -> sell(ctx.getSource(), StringArgumentType.getString(ctx, "faction"))))));
    }

    private static int balance(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        long bal = EconomySavedData.get((ServerLevel) player.level()).getBalance(player.getUUID());
        source.sendSuccess(() -> Component.translatable("gui.create_worldtrade.balance", bal), false);
        return 1;
    }

    private static int routes(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        int count = RouteSavedData.get(source.getServer().overworld()).routesForOwner(player.getUUID()).size();
        source.sendSuccess(() -> Component.translatable("message.create_worldtrade.route_count", count), false);
        return count;
    }

    private static int market(CommandSourceStack source, String factionId) {
        Faction faction = FactionSavedData.get(source.getServer().overworld()).get(factionId);
        if (faction == null) {
            source.sendFailure(Component.translatable("message.create_worldtrade.faction_unknown", factionId));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("== " + faction.name() + " =="), false);
        faction.basePrices().keySet().forEach(key -> {
            Item item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(key);
            source.sendSuccess(() -> Component.literal(" " + key + ": buy " + faction.buyPrice(item)
                    + " / sell " + faction.sellPrice(item) + " (stock " + faction.getStock(item) + ")"), false);
        });
        return 1;
    }

    private static int sell(CommandSourceStack source, String factionId) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = (ServerLevel) player.level();
        Faction faction = FactionSavedData.get(source.getServer().overworld()).get(factionId);
        if (faction == null) {
            source.sendFailure(Component.translatable("message.create_worldtrade.faction_unknown", factionId));
            return 0;
        }
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty() || !faction.trades(held.getItem())) {
            source.sendFailure(Component.translatable("message.create_worldtrade.faction_no_buy"));
            return 0;
        }
        Item item = held.getItem();
        int qty = held.getCount();
        long unit = faction.sellPrice(item);
        long total = unit * qty;
        faction.onPlayerSold(item, qty);
        FactionSavedData.get(source.getServer().overworld()).setDirty();
        held.shrink(qty);
        EconomySavedData.get(level).deposit(player.getUUID(), total);
        source.sendSuccess(() -> Component.translatable("message.create_worldtrade.sold", qty, total), false);
        return 1;
    }
}
