package pl.kantraksel.energized_computers;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;
import pl.kantraksel.energized_computers.batteries.BatteryType;
import pl.kantraksel.energized_computers.batteries.ClientBattery;

import java.util.List;

public class CommonItemMethods {
    public static boolean isBarVisible(@NotNull ItemStack stack, BatteryType type) {
        Integer id = Utils.getDeviceId(stack);
        if (id == null || id < 0)
            return false;
        ClientBattery battery = EventBus.CLIENT_BATTERY_REGISTRY.getOrCreate(id, type);
        return battery.isAvailable();
    }

    public static int getBarWidth(@NotNull ItemStack stack) {
        Integer id = Utils.getDeviceId(stack);
        if (id == null)
            return 0;
        ClientBattery battery = EventBus.CLIENT_BATTERY_REGISTRY.get(id);
        if (battery == null)
            return 0;
        return Math.round(13.0f * Math.min(((float)battery.getEnergyStored()) / ((float)battery.getMaxEnergyStored()), 1.0f));
    }

    public static int getBarColor() {
        return ClientConfig.ITEM_BAR_COLOR.get();
    }

    public static void appendHoverText(ItemStack stack, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        Integer id = Utils.getDeviceId(stack);
        if (id == null)
            return;
        ClientBattery battery = EventBus.CLIENT_BATTERY_REGISTRY.get(id);
        if (battery == null)
            return;

        MutableComponent label = battery.getType() == EventBus.BATTERY_POCKET_COMPUTER ?
                Utils.createBatteryLabel(battery, tooltipFlag.isAdvanced()) : Utils.createEnergyLabel(battery);

        if (tooltipComponents.size() < 3)
            tooltipComponents.add(label);
        else
            tooltipComponents.add(tooltipComponents.size() - 2, label);
    }
}
