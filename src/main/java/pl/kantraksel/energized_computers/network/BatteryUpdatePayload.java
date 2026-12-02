package pl.kantraksel.energized_computers.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import pl.kantraksel.energized_computers.EnergizedComputers;
import pl.kantraksel.energized_computers.batteries.BatteryRecord;

public record BatteryUpdatePayload(int id, int energy) implements CustomPacketPayload {
    public static final Type<BatteryUpdatePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(EnergizedComputers.MODID, "device_energy_payload"));

    public static final StreamCodec<ByteBuf, BatteryUpdatePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            BatteryUpdatePayload::id,
            ByteBufCodecs.VAR_INT,
            BatteryUpdatePayload::energy,
            BatteryUpdatePayload::new
    );

    @Override
    public @NotNull Type<BatteryUpdatePayload> type() {
        return TYPE;
    }

    public BatteryRecord toRecord() {
        return new BatteryRecord(id, energy);
    }

    public static BatteryUpdatePayload from(BatteryRecord record) {
        return new BatteryUpdatePayload(record.id(), record.energy());
    }
}
