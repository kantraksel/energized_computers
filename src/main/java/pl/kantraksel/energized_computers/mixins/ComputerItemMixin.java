package pl.kantraksel.energized_computers.mixins;

import dan200.computercraft.shared.computer.blocks.AbstractComputerBlock;
import dan200.computercraft.shared.computer.items.AbstractComputerItem;
import dan200.computercraft.shared.computer.items.ComputerItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import pl.kantraksel.energized_computers.CommonItemMethods;
import pl.kantraksel.energized_computers.batteries.BatteryType;

import java.util.List;

@Mixin(value = ComputerItem.class, remap = false)
public class ComputerItemMixin extends AbstractComputerItem {
    public ComputerItemMixin(AbstractComputerBlock<?> block, Properties settings) {
        super(block, settings);
    }

    @Override
    public boolean isBarVisible(@NotNull ItemStack stack) {
        return CommonItemMethods.isBarVisible(stack, BatteryType.COMPUTER);
    }

    @Override
    public int getBarWidth(@NotNull ItemStack stack) {
        return CommonItemMethods.getBarWidth(stack);
    }

    @Override
    public int getBarColor(@NotNull ItemStack stack) {
        return CommonItemMethods.getBarColor();
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        CommonItemMethods.appendHoverText(stack, tooltipComponents);
    }
}
