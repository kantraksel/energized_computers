package pl.kantraksel.energized_computers.network;

import dan200.computercraft.shared.computer.items.AbstractComputerItem;
import dan200.computercraft.shared.pocket.items.PocketComputerItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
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
        if (item instanceof PocketComputerItem || item instanceof AbstractComputerItem) {
            Integer deviceId = Utils.getDeviceId(stack);
            if (deviceId == null) {
                return;
            }
            Battery battery = EventBus.BATTERY_REGISTRY.get(deviceId);
            if (battery == null) {
                return;
            }
            NetworkBus.sendDeviceEnergy(player, battery.toRecord());
        }
    }

    public void queueUpdate(int id, BlockEntity entity) {
        queuedUpdates.add(new BlockEntityUpdate(id, entity));
    }

    public void onTick() {
        for (BlockEntityUpdate update : queuedUpdates) {
            Battery battery = EventBus.BATTERY_REGISTRY.get(update.id);
            if (battery == null)
                return;
            NetworkBus.sendDeviceEnergy(update.entity, battery.toRecord());
        }
        queuedUpdates.clear();
    }

    public void applyUpdate(BatteryRecord record) {
        EventBus.CLIENT_BATTERY_REGISTRY.setValues(record);
    }

    private record BlockEntityUpdate(int id, BlockEntity entity) {
    }
}
