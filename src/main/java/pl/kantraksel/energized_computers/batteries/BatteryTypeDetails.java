package pl.kantraksel.energized_computers.batteries;

public class BatteryTypeDetails {
    private final BatteryType type;
    private BatteryTypeRecord record;

    public BatteryTypeDetails(BatteryType type) {
        this.type = type;
        this.record = new BatteryTypeRecord(0, 0, 0);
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

    public void setValues(int capacity, int chargingPowerLimit, int devicePower) {
        this.record = new BatteryTypeRecord(capacity, chargingPowerLimit, devicePower);
    }

    private record BatteryTypeRecord(int capacity, int chargingPowerLimit, int devicePower) {
    }
}
