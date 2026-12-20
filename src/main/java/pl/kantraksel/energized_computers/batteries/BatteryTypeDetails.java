package pl.kantraksel.energized_computers.batteries;

public class BatteryTypeDetails {
    private final BatteryType type;
    private BatteryTypeRecord record;
    private boolean enabled;

    public BatteryTypeDetails(BatteryType type) {
        this.type = type;
        this.record = new BatteryTypeRecord(0, 0, 0);
        enabled = true;
    }

    public BatteryType getType() {
        return type;
    }

    public int getCapacity() {
        return record.capacity();
    }

    public int getChargingPowerLimit() {
        return record.chargingPowerLimit();
    }

    public int getDevicePower() {
        return record.devicePower();
    }

    public void setValues(int capacity, int chargingPowerLimit, int devicePower, boolean enabled) {
        this.record = new BatteryTypeRecord(capacity, chargingPowerLimit, devicePower);
        this.enabled = enabled;
    }

    private record BatteryTypeRecord(int capacity, int chargingPowerLimit, int devicePower) {
    }

    public boolean isEnabled() {
        return enabled;
    }
}
