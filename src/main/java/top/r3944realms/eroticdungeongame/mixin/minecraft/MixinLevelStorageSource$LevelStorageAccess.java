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

package top.r3944realms.eroticdungeongame.mixin.minecraft;

import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import top.r3944realms.eroticdungeongame.core.storage.NPCDataStorage;
import top.r3944realms.eroticdungeongame.util.IEDGLevelStorageAccess;

@Mixin(LevelStorageSource.LevelStorageAccess.class)
public abstract class MixinLevelStorageSource$LevelStorageAccess implements IEDGLevelStorageAccess {

    @Shadow protected abstract void checkLock();

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public NPCDataStorage createNPCPlayerDataStorage() {
        this.checkLock();
        return new NPCDataStorage(LevelStorageSource.LevelStorageAccess.class.cast(this), DataFixers.getDataFixer());
    }
}
