package pl.kantraksel.energized_computers.network;

import dan200.computercraft.shared.pocket.items.PocketComputerItem;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import pl.kantraksel.energized_computers.Config;
import pl.kantraksel.energized_computers.EnergizedComputers;
import pl.kantraksel.energized_computers.EventBus;
import pl.kantraksel.energized_computers.Utils;
import pl.kantraksel.energized_computers.batteries.Battery;
import pl.kantraksel.energized_computers.batteries.BatteryRecord;

import java.util.HashSet;
import java.util.Set;

public class BatteryStateTransmitter {
    private final Set<BlockEntityUpdate> queuedUpdates = new HashSet<>();

    public void onTick(ServerPlayer player) {
        if (player.containerMenu != player.inventoryMenu) {
            for (ItemStack stack : player.containerMenu.getItems()) {
                sendItemUpdate(player, stack);
            }
            sendItemUpdate(player, player.containerMenu.getCarried());
        }

        for (ItemStack stack : player.inventoryMenu.getItems()) {
            sendItemUpdate(player, stack);
        }
        sendItemUpdate(player, player.inventoryMenu.getCarried());
    }

    private void sendItemUpdate(ServerPlayer player, ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof PocketComputerItem || Utils.isComputerItem(stack)) {
            Integer deviceId = Utils.getDeviceId(stack);
            if (deviceId == null) {
                return;
            }
            Battery battery = EventBus.BATTERY_REGISTRY.get(deviceId);
            if (battery == null) {
                return;
            }
            sendChangedValue(player, battery.toRecord());
        }
    }

    public void queueUpdate(int id, BlockEntity entity) {
        queuedUpdates.add(new BlockEntityUpdate(id, entity));
    }

    public void onTick() {
        int range = Config.BLOCK_ENTITY_TRANSMIT_RANGE.get();
        int rangeSqr = range * range;

        for (BlockEntityUpdate update : queuedUpdates) {
            Battery battery = EventBus.BATTERY_REGISTRY.get(update.id);
            if (battery == null)
                return;
            BatteryRecord batteryRecord = battery.toRecord();

            if (update.entity.getLevel() instanceof ServerLevel level) {
                BlockPos pos = update.entity.getBlockPos();
                ResourceKey<Level> dimension = level.dimension();
                for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
                    if (player.level().dimension() == dimension) {
                        Vec3 playerPos = player.position();
                        if (pos.distToLowCornerSqr(playerPos.x, playerPos.y, playerPos.z) <= rangeSqr) {
                            sendChangedValue(player, batteryRecord);
                        }
                    }
                }
            }
        }
        queuedUpdates.clear();
    }

    private void sendChangedValue(ServerPlayer player, BatteryRecord batteryRecord) {
        PlayerSyncState state = player.getData(EnergizedComputers.PLAYER_SYNC_STATE);
        BatteryRecord record = state.records.get(batteryRecord.id());
        if (record == null || !record.equals(batteryRecord)) {
            state.records.put(batteryRecord.id(), batteryRecord);
            NetworkBus.sendDeviceEnergy(player, batteryRecord);
        }
    }

    public void applyUpdate(BatteryRecord record) {
        EventBus.CLIENT_BATTERY_REGISTRY.setValues(record);
    }

    private record BlockEntityUpdate(int id, BlockEntity entity) {
    }
}
