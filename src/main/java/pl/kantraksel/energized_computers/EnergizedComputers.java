package pl.kantraksel.energized_computers;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(EnergizedComputers.MODID)
public class EnergizedComputers {
    public static final String MODID = "energized_computers";

    public EnergizedComputers(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
    }
}

//TODO:
// override block break for peripherals mod
// optimize item/block energy updates to clients
// ACPI: powerOnCurrentRestore(), getPowerOnCurrentRestore(), energy(), maxLevel(), charging()
