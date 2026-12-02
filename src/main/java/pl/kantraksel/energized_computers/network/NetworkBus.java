package pl.kantraksel.energized_computers.network;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import pl.kantraksel.energized_computers.Config;
import pl.kantraksel.energized_computers.batteries.BatteryRecord;

@EventBusSubscriber
public class NetworkBus {
    public static final BatteryStateTransmitter BATTERY_STATE_TRANSMITTER = new BatteryStateTransmitter();

    @SubscribeEvent
    public static void registerPayloadHandlers(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(BatteryUpdatePayload.TYPE, BatteryUpdatePayload.CODEC, NetworkBus::handleDeviceEnergyPayload);
    }

    public static void handleDeviceEnergyPayload(BatteryUpdatePayload payload, IPayloadContext context) {
        BATTERY_STATE_TRANSMITTER.applyUpdate(payload.toRecord());
    }

    public static void sendDeviceEnergy(ServerPlayer player, BatteryRecord record) {
        PacketDistributor.sendToPlayer(player, BatteryUpdatePayload.from(record));
    }

    public static void sendDeviceEnergy(BlockEntity entity, BatteryRecord record) {
        if (entity.getLevel() instanceof ServerLevel level) {
            BlockPos pos = entity.getBlockPos();
            int range = Config.BLOCK_ENTITY_TRANSMIT_RANGE.get();
            PacketDistributor.sendToPlayersNear(level, null, pos.getX(), pos.getY(), pos.getZ(), range, BatteryUpdatePayload.from(record));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            BATTERY_STATE_TRANSMITTER.onTick(player);
        }
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        BATTERY_STATE_TRANSMITTER.onTick();
    }
}
