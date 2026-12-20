package pl.kantraksel.energized_computers;

import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.Nullable;
import pl.kantraksel.energized_computers.batteries.*;

import java.util.TreeMap;

public final class ClientBatteryRegistry {
    private final TreeMap<Integer, ClientBattery> registry = new TreeMap<>();

    public void onClientStop() {
        registry.clear();
    }

    public @Nullable ClientBattery get(int id) {
        ClientBattery battery = registry.get(id);
        return battery.isAvailable() ? battery : null;
    }

    public ClientBattery getOrCreate(int id, BatteryType type) {
        ClientBattery battery = registry.computeIfAbsent(id, k -> new ClientBattery());
        if (battery.getType() == null) {
            switch (type) {
                case COMPUTER -> battery.setType(EventBus.BATTERY_COMPUTER);
                case POCKET_COMPUTER -> battery.setType(EventBus.BATTERY_POCKET_COMPUTER);
                case TURTLE -> battery.setType(EventBus.BATTERY_TURTLE);
                default -> throw new NotImplementedException("Computer type not implemented");
            }
        }
        return battery;
    }

    public void setValues(BatteryRecord record) {
        ClientBattery battery = registry.computeIfAbsent(record.id(), k -> new ClientBattery());
        battery.setEnergy(record.energy());
    }
}
