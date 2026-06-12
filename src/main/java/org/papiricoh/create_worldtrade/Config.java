package org.papiricoh.create_worldtrade;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.IntValue TICKS_PER_BLOCK = BUILDER
            .comment("How many ticks of delivery delay are added per block of distance between stations.")
            .defineInRange("ticksPerBlock", 2, 0, 200);

    private static final ModConfigSpec.IntValue MIN_DELIVERY_TICKS = BUILDER
            .comment("Minimum delivery delay in ticks regardless of distance.")
            .defineInRange("minDeliveryTicks", 100, 0, 24000);

    private static final ModConfigSpec.DoubleValue BANDIT_CHANCE_PER_1000_BLOCKS = BUILDER
            .comment("Probability (0-1) that a shipment is intercepted by bandits, per 1000 blocks of distance.")
            .defineInRange("banditChancePer1000Blocks", 0.15, 0.0, 1.0);

    static final ModConfigSpec SPEC = BUILDER.build();

    public static int ticksPerBlock;
    public static int minDeliveryTicks;
    public static double banditChancePer1000Blocks;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        ticksPerBlock = TICKS_PER_BLOCK.get();
        minDeliveryTicks = MIN_DELIVERY_TICKS.get();
        banditChancePer1000Blocks = BANDIT_CHANCE_PER_1000_BLOCKS.get();
    }
}
