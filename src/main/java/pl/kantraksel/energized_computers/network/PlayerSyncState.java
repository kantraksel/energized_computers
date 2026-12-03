package pl.kantraksel.energized_computers.network;

import pl.kantraksel.energized_computers.batteries.BatteryRecord;

import java.util.HashMap;

public class PlayerSyncState {
    public final HashMap<Integer, BatteryRecord> records = new HashMap<>();
}
