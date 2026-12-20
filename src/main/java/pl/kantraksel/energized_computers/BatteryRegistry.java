package pl.kantraksel.energized_computers;

import com.mojang.logging.LogUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import pl.kantraksel.energized_computers.batteries.*;

import java.util.TreeMap;

public final class BatteryRegistry extends SavedData {
    public static final Logger LOGGER = LogUtils.getLogger();
    private final TreeMap<Integer, Battery> registry = new TreeMap<>();

    public BatteryRegistry load(@NotNull CompoundTag compoundTag, @NotNull HolderLookup.Provider provider) {
        ListTag listTag = compoundTag.getList("Items", ListTag.TAG_COMPOUND);
        for (int i = 0; i < listTag.size(); ++i) {
            CompoundTag tag = listTag.getCompound(i);

            int id = tag.getInt("Id");
            int type = tag.getInt("Type");
            int energy = tag.getInt("Energy");

            Battery battery;
            try {
                battery = getOrCreate(id, BatteryType.fromInt(type));
            } catch (NotImplementedException e) {
                LOGGER.warn("Failed to load battery {} of type {} - loading battery as type {}", id, type, BatteryType.COMPUTER);
                battery = create(id, BatteryType.COMPUTER);
            }
            battery.setEnergy(energy);
            LOGGER.info("Loaded battery {} of type {} (from {})", id, battery.getType(), type);
        }

        LOGGER.info("Loaded BatteryRegistry");
        return this;
    }

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag compoundTag, @NotNull HolderLookup.Provider provider) {
        ListTag listTag = new ListTag();
        for (Integer id : registry.keySet()) {
            Battery battery = registry.get(id);

            CompoundTag tag = new CompoundTag();
            tag.putInt("Id", id);
            tag.putInt("Type", battery.getType().toInt());
            tag.putInt("Energy", battery.getEnergyStored());
            listTag.add(tag);
            LOGGER.info("Saved battery {} of type {} (as {})", id, battery.getType(), battery.getType().toInt());
        }
        compoundTag.put("Items", listTag);

        LOGGER.info("Saved BatteryRegistry");
        return compoundTag;
    }

    public void loadFromServer(MinecraftServer server) {
        ServerLevel level = server.overworld();
        level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(() -> this, this::load), EnergizedComputers.MODID + "_BatteryRegistry");
    }

    public void onServerStop() {
        registry.clear();
    }

    public void onTick() {
        for (Battery battery : registry.values()) {
            if (battery.commitChange()) {
                setDirty();
            }
        }
    }

    public @Nullable Battery get(int id) {
        Battery battery = registry.get(id);
        return battery.isAvailable() ? battery : null;
    }

    public Battery getOrCreate(int id, BatteryType type) {
        Battery battery = registry.get(id);
        if (battery != null) {
            return battery;
        }
        return create(id, type);
    }

    public Battery create(int id, BatteryType type) {
        Battery battery;
        switch (type) {
            case COMPUTER -> battery = new Battery(id, EventBus.BATTERY_COMPUTER);
            case POCKET_COMPUTER -> battery = new Battery(id, EventBus.BATTERY_POCKET_COMPUTER);
            case TURTLE -> battery = new Battery(id, EventBus.BATTERY_TURTLE);
            default -> throw new NotImplementedException("Computer type not implemented");
        }

        registry.put(id, battery);
        LOGGER.info("Created battery {} of type {}", id, type);
        setDirty();
        return battery;
    }
}
