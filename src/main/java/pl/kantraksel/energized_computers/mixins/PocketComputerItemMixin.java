package pl.kantraksel.energized_computers.mixins;

import dan200.computercraft.shared.pocket.items.PocketComputerItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.kantraksel.energized_computers.CommonItemMethods;
import pl.kantraksel.energized_computers.batteries.BatteryType;

import java.util.List;

@Mixin(value = PocketComputerItem.class, remap = false)
public class PocketComputerItemMixin extends Item {
    public PocketComputerItemMixin(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isBarVisible(@NotNull ItemStack stack) {
        return CommonItemMethods.isBarVisible(stack, BatteryType.POCKET_COMPUTER);
    }

    @Override
    public int getBarWidth(@NotNull ItemStack stack) {
        return CommonItemMethods.getBarWidth(stack);
    }

    @Override
    public int getBarColor(@NotNull ItemStack stack) {
        return CommonItemMethods.getBarColor();
    }

    @Inject(method = "appendHoverText", at = @At("RETURN"))
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag, CallbackInfo ci) {
        CommonItemMethods.appendHoverTextBattery(stack, tooltipComponents, tooltipFlag);
    }
}
