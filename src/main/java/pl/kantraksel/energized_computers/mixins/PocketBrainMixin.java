package pl.kantraksel.energized_computers.mixins;

import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.upgrades.UpgradeData;
import dan200.computercraft.shared.computer.core.ServerComputer;
import dan200.computercraft.shared.pocket.core.PocketBrain;
import dan200.computercraft.shared.pocket.core.PocketHolder;
import dan200.computercraft.shared.pocket.core.PocketServerComputer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.kantraksel.energized_computers.BatteryRegistry;
import pl.kantraksel.energized_computers.EventBus;
import pl.kantraksel.energized_computers.batteries.BatteryType;

@Mixin(value = PocketBrain.class, remap = false)
public class PocketBrainMixin {
    @Final
    @Shadow
    private PocketServerComputer computer;

    @Inject(method = "<init>", at = @At("RETURN"))
    public void constructor(PocketHolder holder, @Nullable UpgradeData<IPocketUpgrade> upgrade, int colour, ServerComputer.Properties properties, CallbackInfo ci) {
        int computerID = computer.getID();
        if (computerID < 0)
            return;
        EventBus.BATTERY_REGISTRY.getOrCreate(computerID, BatteryType.POCKET_COMPUTER);
        BatteryRegistry.LOGGER.debug("Created server pocket computer instance {}", computerID);
    }
}
