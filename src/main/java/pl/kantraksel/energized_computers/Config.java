package pl.kantraksel.energized_computers;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLE_COMPUTER_BATTERY = BUILDER
            .worldRestart()
            .define("enableComputerBattery", true);

    public static final ModConfigSpec.BooleanValue ENABLE_POCKET_COMPUTER_BATTERY = BUILDER
            .worldRestart()
            .define("enablePocketComputerBattery", true);

    public static final ModConfigSpec.BooleanValue ENABLE_TURTLE_BATTERY = BUILDER
            .worldRestart()
            .define("enableTurtleBattery", true);

    // old: 200 FE/t = 4000W
    // 20 FE/t = 400W
    public static final ModConfigSpec.IntValue COMPUTER_POWER = BUILDER
            .defineInRange("computerPower", 20, 1, Integer.MAX_VALUE);

    // 1 FE/t = 20W
    public static final ModConfigSpec.IntValue POCKET_COMPUTER_POWER = BUILDER
            .defineInRange("pocketComputerPower", 1, 1, Integer.MAX_VALUE);

    // 50 FE/t = 1000W
    public static final ModConfigSpec.IntValue TURTLE_POWER = BUILDER
            .defineInRange("turtlePower", 50, 1, Integer.MAX_VALUE);

    // old: 2.4 MFE = 4000W * 600s (10min)
    // 240 kFE = 400W * 600s (10min)
    public static final ModConfigSpec.IntValue COMPUTER_ENERGY_CAPACITY = BUILDER
            .defineInRange("computerEnergyCapacity", 240000, 1, Integer.MAX_VALUE);

    // 72 kFE = 20W * 3600s (1h)
    public static final ModConfigSpec.IntValue POCKET_COMPUTER_ENERGY_CAPACITY = BUILDER
            .defineInRange("pocketComputerEnergyCapacity", 72000, 1, Integer.MAX_VALUE);

    // 1.2 MFE = 1000W * 1200s (20min)
    public static final ModConfigSpec.IntValue TURTLE_ENERGY_CAPACITY = BUILDER
            .defineInRange("turtleEnergyCapacity", 1200000, 1, Integer.MAX_VALUE);

    // old: 400 FE/t = 2.4 MFE / 300s (5min)
    // 400 FE/t = 240 kFE / 30s
    public static final ModConfigSpec.IntValue COMPUTER_CHARGING_POWER_LIMIT = BUILDER
            .defineInRange("computerChargingPowerLimit", 400, 1, Integer.MAX_VALUE);

    // 60 FE/t = 72 kFE / 60s (1min)
    public static final ModConfigSpec.IntValue POCKET_COMPUTER_CHARGING_POWER_LIMIT = BUILDER
            .defineInRange("pocketComputerChargingPowerLimit", 60, 1, Integer.MAX_VALUE);

    // 400 FE/t = 1.2 MFE / 150s (2.5min)
    public static final ModConfigSpec.IntValue TURTLE_CHARGING_POWER_LIMIT = BUILDER
            .defineInRange("turtleChargingPowerLimit", 400, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue BLOCK_ENTITY_TRANSMIT_RANGE = BUILDER
            .defineInRange("blockEntityTransmitRange", 10, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
