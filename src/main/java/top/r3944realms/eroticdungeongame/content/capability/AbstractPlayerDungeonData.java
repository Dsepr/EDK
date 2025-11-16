/*
 * *
 *  * Copyright (c) 2025 R3944Realms. All rights reserved.
 *  *
 *  * This work is licensed under the Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License.
 *  * To view a copy of this license, visit http://creativecommons.org/licenses/by-nc-sa/4.0/
 *  * or send a letter to Creative Commons, PO Box 1866, Mountain View, CA 94042, USA.
 *  *
 *  * 本作品采用知识共享署名-非商业性使用-相同方式共享 4.0 国际许可协议进行许可。
 *
 */

package top.r3944realms.eroticdungeongame.content.capability;

import net.minecraft.resources.ResourceLocation;
import top.r3944realms.lib39.core.sync.NBTEntitySyncData;

import java.util.UUID;

public sealed abstract class AbstractPlayerDungeonData extends NBTEntitySyncData permits PlayerDungeonData {
    protected AbstractPlayerDungeonData(ResourceLocation id) {
        super(id);
    }
    abstract public UUID getPlayerUUID();
    abstract public Integer getSeatAnimId();
    abstract public void setSeatAnimId(Integer seatAnimId);
    abstract public Integer getSeatEntityId();
    abstract public void setSeatEntityId(Integer seatEntityId);
    public void removeSeatAnimId() {
        setSeatAnimId(null);
    }
    public void removeSeatEntityId() {
        setSeatEntityId(null);
    }
}
