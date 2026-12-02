package pl.kantraksel.energized_computers;

import net.minecraft.ChatFormatting;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ClientConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue ITEM_BAR_COLOR = BUILDER
            .defineInRange("itemBarColor", Mth.hsvToRgb(1.0f / 3.0f, 1.0f, 1.0f), 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue LABEL_ENERGY_PREFIX_COLOR = BUILDER
            .defineInRange("energyPrefixColor", ChatFormatting.GREEN.getColor(), 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue LABEL_ENERGY_VALUE_COLOR = BUILDER
            .defineInRange("energyValueColor", ChatFormatting.GRAY.getColor(), 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue LABEL_ENERGY_VALUE_LOW_COLOR = BUILDER
            .defineInRange("energyValueLowColor", ChatFormatting.RED.getColor(), 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue ENERGY_LOW_THRESHOLD = BUILDER
            .defineInRange("energyLowThreshold", 10, 0, 100);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
