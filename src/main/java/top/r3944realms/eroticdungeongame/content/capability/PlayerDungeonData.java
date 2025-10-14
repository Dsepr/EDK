package top.r3944realms.eroticdungeongame.content.capability;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.register.EDGCapabilities;
import top.r3944realms.lib39.core.network.NetworkHandler;
import top.r3944realms.lib39.core.network.toClient.SyncNBTDataS2CPack;

public final class PlayerDungeonData extends AbstractPlayerDungeonData {
    public final Player player;

    PlayerDungeonData(Player player) {
        super(EroticDungeon.rl(EDGCapabilities.DUNGEON_DATA));
        this.player = player;
    }

    @Override
    public CompoundTag serializeNBT() {
        return null;
    }

    @Override
    public void deserializeNBT(CompoundTag compoundTag) {

    }

    @Override
    public void checkIfDirtyThenUpdate() {
        if (isDirty()) {
            NetworkHandler.sendToPlayer(new SyncNBTDataS2CPack(player.getId(), id(), this), (ServerPlayer)player);
        }
    }

    @Override
    public Integer getSeatAnimId() {
        return 0;
    }

    @Override
    public void setSeatAnimId(Integer seatAnimId) {

    }

    @Override
    public BlockPos getSeatPosition() {
        return null;
    }

    @Override
    public void setSeatPosition(BlockPos seatPosition) {

    }



}
