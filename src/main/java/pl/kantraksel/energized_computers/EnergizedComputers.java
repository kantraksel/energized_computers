package pl.kantraksel.energized_computers;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import pl.kantraksel.energized_computers.network.NetworkBus;
import pl.kantraksel.energized_computers.network.PlayerSyncState;

import java.util.function.Supplier;

@Mod(EnergizedComputers.MODID)
public class EnergizedComputers {
    public static final String MODID = "energized_computers";

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);
    public static final Supplier<AttachmentType<PlayerSyncState>> PLAYER_SYNC_STATE = ATTACHMENT_TYPES.register(
            String.format("%s_sync_state", MODID), () -> AttachmentType.builder(PlayerSyncState::new).build());

    public EnergizedComputers(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        ATTACHMENT_TYPES.register(modEventBus);
        modEventBus.addListener(NetworkBus::registerPayloadHandlers);
        modEventBus.addListener(EventBus::registerCapabilities);
        modEventBus.addListener(EventBus::onConfigLoading);
        modEventBus.addListener(EventBus::onConfigReloading);
    }
}

//TODO:
// ACPI: powerOnCurrentRestore(), getPowerOnCurrentRestore(), energy(), maxLevel(), charging()
