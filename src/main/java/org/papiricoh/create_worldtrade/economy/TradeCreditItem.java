package org.papiricoh.create_worldtrade.economy;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.papiricoh.create_worldtrade.AllDataComponents;
import org.papiricoh.create_worldtrade.AllItems;

import java.util.List;

/**
 * Physical currency. The denomination (how many credits a single item is worth) is
 * stored in the {@code credit_value} data component, so x1 / x10 / x100 coins are all
 * the same item with a different component value.
 */
public class TradeCreditItem extends Item {
    public TradeCreditItem(Properties properties) {
        super(properties);
    }

    /** Creates a credit stack of the given denomination (count 1). */
    public static ItemStack of(int value) {
        ItemStack stack = new ItemStack(AllItems.TRADE_CREDIT.get());
        stack.set(AllDataComponents.CREDIT_VALUE.get(), Math.max(1, value));
        return stack;
    }

    /** Total monetary worth of a stack = denomination * count. */
    public static long worth(ItemStack stack) {
        if (!stack.is(AllItems.TRADE_CREDIT.get())) {
            return 0;
        }
        return (long) denomination(stack) * stack.getCount();
    }

    public static int denomination(ItemStack stack) {
        Integer value = stack.get(AllDataComponents.CREDIT_VALUE.get());
        return value == null ? 1 : value;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.create_worldtrade.trade_credit.value", denomination(stack))
                .withStyle(ChatFormatting.GOLD));
    }
}
