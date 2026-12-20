package pl.kantraksel.energized_computers.mixins;

import dan200.computercraft.core.computer.Computer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.kantraksel.energized_computers.EventBus;
import pl.kantraksel.energized_computers.batteries.Battery;

@Mixin(value = Computer.class, remap = false)
public abstract class ComputerMixin {
    @Unique private Battery battery;

    @Shadow private int id;
    @Shadow private boolean startRequested;
    @Shadow public abstract void shutdown();
    @Shadow public abstract boolean isOn();

    private boolean hasInsufficientPower() {
        return battery != null && battery.isAvailable() && !battery.hasSufficientPower();
    }

    @Inject(method = "turnOn", at = @At("HEAD"), cancellable = true)
    public void turnOn(CallbackInfo ci) {
        if (hasInsufficientPower())
            ci.cancel();
    }

    @Inject(method = "reboot", at = @At("HEAD"), cancellable = true)
    public void reboot(CallbackInfo ci) {
        if (hasInsufficientPower())
            ci.cancel();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    public void tick(CallbackInfo ci) {
        if (battery == null) {
            battery = EventBus.BATTERY_REGISTRY.get(id);
        }
        if (battery != null && battery.isAvailable() && isOn() && !battery.drain()) {
            startRequested = false;
            shutdown();
        }
    }
}
