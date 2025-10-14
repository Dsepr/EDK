package top.r3944realms.eroticdungeongame.content.capability;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import top.r3944realms.lib39.core.sync.NBTSyncData;

public abstract class AbstractPlayerDungeonData extends NBTSyncData {
    protected AbstractPlayerDungeonData(ResourceLocation id) {
        super(id);
    }

    abstract Integer getSeatAnimId();
    abstract void setSeatAnimId(Integer seatAnimId);

    abstract BlockPos getSeatPosition();
    abstract void setSeatPosition(BlockPos seatPosition);
}
