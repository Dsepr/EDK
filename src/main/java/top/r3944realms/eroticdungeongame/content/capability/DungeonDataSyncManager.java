package top.r3944realms.eroticdungeongame.content.capability;

import top.r3944realms.lib39.core.sync.ISyncManager;

import java.util.HashSet;
import java.util.Set;

public class DungeonDataSyncManager implements ISyncManager<AbstractPlayerDungeonData> {
    public static Set<AbstractPlayerDungeonData> playerDungeons = new HashSet<>();
    @Override
    public Set<AbstractPlayerDungeonData> getSyncSet() {
        return playerDungeons;
    }
}
