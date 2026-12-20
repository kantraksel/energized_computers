package pl.kantraksel.energized_computers;

import com.mojang.logging.LogUtils;
import dan200.computercraft.shared.ModRegistry;
import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity;
import net.minecraft.core.Direction;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import pl.kantraksel.energized_computers.batteries.BatteryType;
import pl.kantraksel.energized_computers.batteries.BatteryTypeDetails;

@EventBusSubscriber
public class EventBus {
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final BatteryRegistry BATTERY_REGISTRY = new BatteryRegistry();
    public static final ClientBatteryRegistry CLIENT_BATTERY_REGISTRY = new ClientBatteryRegistry();
    public static final BatteryTypeDetails BATTERY_COMPUTER = new BatteryTypeDetails(BatteryType.COMPUTER);
    public static final BatteryTypeDetails BATTERY_POCKET_COMPUTER = new BatteryTypeDetails(BatteryType.POCKET_COMPUTER);
    public static final BatteryTypeDetails BATTERY_TURTLE = new BatteryTypeDetails(BatteryType.TURTLE);

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        ICapabilityProvider<AbstractComputerBlockEntity, Direction, IEnergyStorage> blockEnergyProvider =
                (blockEntity, direction) -> EventBus.BATTERY_REGISTRY.get(blockEntity.getComputerID());

        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModRegistry.BlockEntities.COMPUTER_NORMAL.get(), blockEnergyProvider);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModRegistry.BlockEntities.COMPUTER_ADVANCED.get(), blockEnergyProvider);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModRegistry.BlockEntities.COMPUTER_COMMAND.get(), blockEnergyProvider);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModRegistry.BlockEntities.TURTLE_NORMAL.get(), blockEnergyProvider);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModRegistry.BlockEntities.TURTLE_ADVANCED.get(), blockEnergyProvider);

        event.registerItem(
                Capabilities.EnergyStorage.ITEM,
                (itemStack, unused) -> {
                    Integer id = Utils.getDeviceId(itemStack);
                    if (id == null)
                        return null;
                    return EventBus.BATTERY_REGISTRY.get(id);
                },
                ModRegistry.Items.COMPUTER_NORMAL.get(),
                ModRegistry.Items.COMPUTER_ADVANCED.get(),
                ModRegistry.Items.COMPUTER_COMMAND.get(),
                ModRegistry.Items.POCKET_COMPUTER_NORMAL.get(),
                ModRegistry.Items.TURTLE_NORMAL.get(),
                ModRegistry.Items.TURTLE_ADVANCED.get()
        );

        LOGGER.info("Registered capabilities for CC:Tweaked computers");
    }

    public static void onConfigLoading(ModConfigEvent.Loading event) {
        setupConfig(event.getConfig());
    }

    public static void onConfigReloading(ModConfigEvent.Reloading event) {
        setupConfig(event.getConfig());
    }

    private static void setupConfig(ModConfig config) {
        if (config.getSpec() == Config.SPEC) {
            BATTERY_COMPUTER.setValues(
                    Config.COMPUTER_ENERGY_CAPACITY.get(),
                    Config.COMPUTER_CHARGING_POWER_LIMIT.get(),
                    Config.COMPUTER_POWER.get(),
                    Config.ENABLE_COMPUTER_BATTERY.get()
            );
            BATTERY_POCKET_COMPUTER.setValues(
                    Config.POCKET_COMPUTER_ENERGY_CAPACITY.get(),
                    Config.POCKET_COMPUTER_CHARGING_POWER_LIMIT.get(),
                    Config.POCKET_COMPUTER_POWER.get(),
                    Config.ENABLE_POCKET_COMPUTER_BATTERY.get()
            );
            BATTERY_TURTLE.setValues(
                    Config.TURTLE_ENERGY_CAPACITY.get(),
                    Config.TURTLE_CHARGING_POWER_LIMIT.get(),
                    Config.TURTLE_POWER.get(),
                    Config.ENABLE_TURTLE_BATTERY.get()
            );
            LOGGER.info("Loaded config");
        }
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {

        BATTERY_REGISTRY.loadFromServer(event.getServer());
        LOGGER.info("Loaded mod systems");
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        BATTERY_REGISTRY.onServerStop();
        LOGGER.info("Shutdown mod systems");
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        BATTERY_REGISTRY.onTick();
    }

    @SubscribeEvent
    public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        CLIENT_BATTERY_REGISTRY.onClientStop();
        LOGGER.info("Shutdown mod client systems");
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        CommonItemMethods.appendHoverText(event.getItemStack(), event.getToolTip(), event.getFlags());
    }
}
