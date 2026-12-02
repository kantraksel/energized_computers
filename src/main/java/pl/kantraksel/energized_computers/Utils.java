package pl.kantraksel.energized_computers;

import dan200.computercraft.shared.ModRegistry;
import dan200.computercraft.shared.util.NonNegativeId;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import pl.kantraksel.energized_computers.batteries.ClientBattery;

public class Utils {
    public static Integer getDeviceId(ItemStack stack) {
        NonNegativeId value = stack.get(ModRegistry.DataComponents.COMPUTER_ID.get());
        return value != null ? value.id() : null;
    }

    public static MutableComponent createEnergyLabel(String labelKey, ClientBattery battery) {
        float level = (float)battery.getEnergyStored() / (float)battery.getMaxEnergyStored();

        String valueText = String.format("%s/%s", formatEnergyValue(battery.getEnergyStored()), formatEnergyValue(battery.getMaxEnergyStored()));
        return createEnergyLabel(labelKey, valueText, level);
    }

    public static MutableComponent createBatteryLabel(String labelKey, ClientBattery battery, boolean advanced) {
        float level = (float)battery.getEnergyStored() / (float)battery.getMaxEnergyStored();

        String valueText;
        if (advanced) {
            valueText = String.format("%d %% (%s/%s)", (int)(level * 100.0f), formatEnergyValue(battery.getEnergyStored()), formatEnergyValue(battery.getMaxEnergyStored()));
        } else {
            valueText = String.format("%d %%", (int)(level * 100.0f));
        }
        return createEnergyLabel(labelKey, valueText, level);
    }

    private static String formatEnergyValue(int value) {
        if (value < 1000)
            return String.format("%d FE", value);

        float fValue = value / 1000.0f;
        if (fValue < 1000.0f)
            return String.format("%.1f kFE", fValue);

        fValue = fValue / 1000.0f;
        if (fValue < 1000.0f)
            return String.format("%.1f MFE", fValue);

        fValue = fValue / 1000.0f;
        return String.format("%.1f GFE", fValue);
    }

    private static MutableComponent createEnergyLabel(String labelKey, String valueText, float level) {
        Integer valueColor = level > ClientConfig.ENERGY_LOW_THRESHOLD.get() ? ClientConfig.LABEL_ENERGY_VALUE_COLOR.get() : ClientConfig.LABEL_ENERGY_VALUE_LOW_COLOR.get();
        MutableComponent value = Component.literal(valueText).withStyle(Style.EMPTY.withColor(valueColor));

        Integer labelColor = ClientConfig.LABEL_ENERGY_PREFIX_COLOR.get();
        String label = String.format("%s.tooltip.%s", EnergizedComputers.MODID, labelKey);
        return Component.translatable(label, value).withStyle(Style.EMPTY.withColor(labelColor));
    }
}
