package top.r3944realms.eroticdungeongame.content.capability;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.content.register.EDGCapabilities;

public class PlayerDungeonDataProvider implements ICapabilitySerializable<CompoundTag> {
    private final AbstractPlayerDungeonData instance;
    private final LazyOptional<AbstractPlayerDungeonData> optional;

    public PlayerDungeonDataProvider(final Player player) {
        this.instance = new PlayerDungeonData(player);
        this.optional = LazyOptional.of(() -> this.instance);
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction direction) {
        return EDGCapabilities.PLAYER_DUNGEON_DATA_CAP.orEmpty(capability, this.optional);
    }

    @Override
    public CompoundTag serializeNBT() {
        return instance.serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag compoundTag) {
        instance.deserializeNBT(compoundTag);
    }
}
