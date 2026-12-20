package pl.kantraksel.energized_computers.batteries;

import net.neoforged.neoforge.energy.IEnergyStorage;

public final class Battery implements IEnergyStorage {
    private final int id;
    private final BatteryTypeDetails typeDetails;

    private boolean changePending;
    private int energy;
    private int chargedThisTick;

    public Battery(int id, BatteryTypeDetails typeDetails) {
        this.id = id;
        this.typeDetails = typeDetails;
        this.changePending = false;
        this.energy = 0;
        this.chargedThisTick = 0;
    }

    public int getId() {
        return id;
    }

    @Override
    public boolean canReceive() {
        return true;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        int transfer = Math.min(maxReceive, typeDetails.getChargingPowerLimit() - chargedThisTick);
        // receive as much energy as possible (Math.min), but do not remove excessive energy if capacity changed
        transfer = Math.clamp(typeDetails.getCapacity() - energy, 0, transfer);
        if (!simulate) {
            energy += transfer;
            chargedThisTick += transfer;
            changePending = true;
        }
        return transfer;
    }

    @Override
    public boolean canExtract() {
        return true;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        int transfer = Math.clamp(maxExtract, 0, energy);
        if (!simulate) {
            energy -= transfer;
            changePending = true;
        }
        return transfer;
    }

    @Override
    public int getEnergyStored() {
        return energy;
    }

    @Override
    public int getMaxEnergyStored() {
        return typeDetails.getCapacity();
    }

    public void setEnergy(int value) {
        if (energy == value)
            return;
        // do NOT limit loaded energy by capacity - overcharge is fine
        energy = Math.max(value, 0);
        changePending = true;
    }

    public boolean commitChange() {
        boolean commited = changePending;
        changePending = false;
        chargedThisTick = 0;
        return commited;
    }

    public boolean drain() {
        if (hasSufficientPower())
        {
            extractEnergy(typeDetails.getDevicePower(), false);
            return true;
        }
        return false;
    }

    public boolean hasSufficientPower() {
        return energy >= typeDetails.getDevicePower();
    }

    public BatteryRecord toRecord() {
        return new BatteryRecord(id, energy);
    }

    public BatteryType getType() {
        return typeDetails.getType();
    }

    public boolean isAvailable() {
        return typeDetails.isEnabled();
    }
}
