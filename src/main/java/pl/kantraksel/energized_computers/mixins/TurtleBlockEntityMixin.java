package pl.kantraksel.energized_computers.mixins;

import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity;
import dan200.computercraft.shared.computer.core.ComputerFamily;
import dan200.computercraft.shared.turtle.blocks.TurtleBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.checkerframework.common.aliasing.qual.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.kantraksel.energized_computers.EventBus;
import pl.kantraksel.energized_computers.batteries.Battery;
import pl.kantraksel.energized_computers.batteries.BatteryType;
import pl.kantraksel.energized_computers.network.NetworkBus;

@Mixin(value = TurtleBlockEntity.class, remap = false)
public abstract class TurtleBlockEntityMixin extends AbstractComputerBlockEntity {
    @Unique
    private Battery battery;

    public TurtleBlockEntityMixin(BlockEntityType<? extends AbstractComputerBlockEntity> type, BlockPos pos, BlockState state, ComputerFamily family) {
        super(type, pos, state, family);
    }

    @Inject(method = "loadServer", at = @At("RETURN"))
    public void loadServer(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        int id = getComputerID();
        if (id < 0)
            return;
        battery = EventBus.BATTERY_REGISTRY.getOrCreate(id, BatteryType.TURTLE);
    }

    @Inject(method = "loadClient", at = @At("RETURN"))
    public void loadClient(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        int id = getComputerID();
        if (id < 0)
            return;
        EventBus.CLIENT_BATTERY_REGISTRY.getOrCreate(id, BatteryType.TURTLE);
    }

    @Inject(method = "serverTick", at = @At("RETURN"))
    protected void serverTick(CallbackInfo ci) {
        if (battery == null)
            return;
        Level level = getLevel();
        if (level == null || level.isClientSide)
            return;
        NetworkBus.BATTERY_STATE_TRANSMITTER.queueUpdate(battery.getId(), this);
    }
}
