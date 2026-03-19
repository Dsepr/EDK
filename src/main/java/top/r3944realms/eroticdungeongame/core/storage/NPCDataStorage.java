/*
 *  Copyright 2025-2026 R3944Realms
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

package top.r3944realms.eroticdungeongame.core.storage;

import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.slf4j.Logger;
import top.r3944realms.eroticdungeongame.content.entity.npc.NPCServerPlayer;

import javax.annotation.Nullable;
import java.io.File;

public class NPCDataStorage {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final File npcDir;
    protected final DataFixer fixerUpper;
    public static LevelResource NPC_DATA_DIR =  new LevelResource("npcdata");
    public NPCDataStorage(LevelStorageSource.LevelStorageAccess levelStorageAccess, DataFixer fixerUpper) {
        this.fixerUpper = fixerUpper;
        this.npcDir = levelStorageAccess.getLevelPath(NPC_DATA_DIR).toFile();
        this.npcDir.mkdirs();
    }
    public void save(NPCServerPlayer player) {
        try {
            CompoundTag compoundtag = player.saveWithoutId(new CompoundTag());
            File file1 = File.createTempFile(player.getStringUUID() + "-", ".dat", this.npcDir);
            NbtIo.writeCompressed(compoundtag, file1);
            File file2 = new File(this.npcDir, player.getStringUUID() + ".dat");
            File file3 = new File(this.npcDir, player.getStringUUID() + ".dat_old");
            Util.safeReplaceFile(file2, file1, file3);
            net.minecraftforge.event.ForgeEventFactory.firePlayerSavingEvent(player, npcDir, player.getStringUUID());
        } catch (Exception exception) {
            LOGGER.warn("Failed to save player data for {}", player.getName().getString());
        }

    }

    @Nullable
    public CompoundTag load(NPCServerPlayer npcServerPlayer) {
        CompoundTag compoundtag = null;

        try {
            File file1 = new File(this.npcDir, npcServerPlayer.getStringUUID() + ".dat");
            if (file1.exists() && file1.isFile()) {
                compoundtag = NbtIo.readCompressed(file1);
            }
        } catch (Exception exception) {
            LOGGER.warn("Failed to load player data for {}", npcServerPlayer.getName().getString());
        }

        if (compoundtag != null) {
            int i = NbtUtils.getDataVersion(compoundtag, -1);
            npcServerPlayer.load(DataFixTypes.PLAYER.updateToCurrentVersion(this.fixerUpper, compoundtag, i));
        }
//        net.minecraftforge.event.ForgeEventFactory.firePlayerLoadingEvent(npcServerPlayer, npcDir, npcServerPlayer.getStringUUID());

        return compoundtag;
    }

    public String[] getSeenNPCs() {
        String[] astring = this.npcDir.list();
        if (astring == null) {
            astring = new String[0];
        }

        for(int i = 0; i < astring.length; ++i) {
            if (astring[i].endsWith(".dat")) {
                astring[i] = astring[i].substring(0, astring[i].length() - 4);
            }
        }

        return astring;
    }

    public File getNPCDataFolder() {
        return npcDir;
    }
}
