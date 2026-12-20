package pl.kantraksel.energized_computers.mixins;

import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity;
import dan200.computercraft.shared.computer.blocks.ComputerBlockEntity;
import dan200.computercraft.shared.computer.core.ComputerFamily;
import dan200.computercraft.shared.computer.core.ServerComputer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.kantraksel.energized_computers.BatteryRegistry;
import pl.kantraksel.energized_computers.EventBus;
import pl.kantraksel.energized_computers.batteries.BatteryType;
import pl.kantraksel.energized_computers.network.NetworkBus;

@Mixin(value = ComputerBlockEntity.class, remap = false)
public abstract class ComputerBlockEntityMixin extends AbstractComputerBlockEntity {
    public ComputerBlockEntityMixin(BlockEntityType<? extends AbstractComputerBlockEntity> type, BlockPos pos, BlockState state, ComputerFamily family) {
        super(type, pos, state, family);
    }

    @Inject(method = "loadServer", at = @At("RETURN"))
    public void loadServer(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        int id = getComputerID();
        if (id < 0)
            return;
        EventBus.BATTERY_REGISTRY.getOrCreate(id, BatteryType.COMPUTER);
        BatteryRegistry.LOGGER.debug("Loaded server computer {}", id);
    }

    @Inject(method = "loadClient", at = @At("RETURN"))
    public void loadClient(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        int id = getComputerID();
        if (id < 0)
            return;
        EventBus.CLIENT_BATTERY_REGISTRY.getOrCreate(id, BatteryType.COMPUTER);
        BatteryRegistry.LOGGER.debug("Loaded client computer {}", id);
    }

    @Override
    protected void serverTick() {
        super.serverTick();
        Level level = getLevel();
        if (level == null || level.isClientSide)
            return;
        int id = getComputerID();
        if (id < 0)
            return;
        NetworkBus.BATTERY_STATE_TRANSMITTER.queueUpdate(id, this);
    }

    @Inject(method = "createComputer", at = @At("RETURN"))
    protected void createComputer(int id, CallbackInfoReturnable<ServerComputer> ci) {
        EventBus.BATTERY_REGISTRY.getOrCreate(id, BatteryType.COMPUTER);
        BatteryRegistry.LOGGER.debug("Created server computer instance {}", id);
    }
}
