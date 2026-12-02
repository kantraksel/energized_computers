package pl.kantraksel.energized_computers.mixins;

import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.upgrades.UpgradeData;
import dan200.computercraft.shared.computer.core.ComputerFamily;
import dan200.computercraft.shared.pocket.core.PocketBrain;
import dan200.computercraft.shared.pocket.core.PocketHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.kantraksel.energized_computers.EventBus;
import pl.kantraksel.energized_computers.batteries.BatteryType;

import javax.annotation.Nullable;

@Mixin(value = PocketBrain.class, remap = false)
public class PocketBrainMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    public void constructor(PocketHolder holder, int computerID, @Nullable String label, ComputerFamily family, @Nullable UpgradeData<IPocketUpgrade> upgrade, CallbackInfo ci) {
        if (computerID < 0)
            return;
        EventBus.BATTERY_REGISTRY.getOrCreate(computerID, BatteryType.POCKET_COMPUTER);
    }
}
