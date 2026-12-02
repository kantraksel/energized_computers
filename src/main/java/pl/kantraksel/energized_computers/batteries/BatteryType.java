package pl.kantraksel.energized_computers.batteries;

public enum BatteryType {
    _UNKNOWN,
    COMPUTER,
    POCKET_COMPUTER,
    TURTLE;

    public int toInt() {
        switch (this) {
            case COMPUTER -> {
                return 1;
            }
            case POCKET_COMPUTER -> {
                return 2;
            }
            case TURTLE -> {
                return 3;
            }
            default -> {
                return 0;
            }
        }
    }

    public static BatteryType fromInt(int value) {
        switch (value) {
            case 1 -> {
                return COMPUTER;
            }
            case 2 -> {
                return POCKET_COMPUTER;
            }
            case 3 -> {
                return TURTLE;
            }
            default -> {
                return _UNKNOWN;
            }
        }
    }
}
