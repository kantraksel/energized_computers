package pl.kantraksel.energized_computers.batteries;

import org.jetbrains.annotations.Nullable;

public class ClientBattery {
    private BatteryTypeDetails typeDetails;
    private int energy;

    public ClientBattery() {
    }

    public int getEnergyStored() {
        return energy;
    }

    public int getMaxEnergyStored() {
        return typeDetails != null ? typeDetails.getCapacity() : 0;
    }

    public void setEnergy(int value) {
        energy = value;
    }

    public @Nullable BatteryTypeDetails getType() {
        return typeDetails;
    }

    public void setType(BatteryTypeDetails typeDetails) {
        this.typeDetails = typeDetails;
    }

    public boolean isAvailable() {
        return typeDetails != null && typeDetails.isEnabled();
    }
}
