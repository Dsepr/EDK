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

package top.r3944realms.eroticdungeongame.content.entity.npc.v1;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.RemotePlayer;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.util.IEDGClientPacketListener;

public class NPCRemotePlayer extends RemotePlayer implements INPCPlayer {
    private PlayerInfo npcPlayerInfo;
    public NPCRemotePlayer(ClientLevel clientLevel, GameProfile gameProfile) {
        super(clientLevel, gameProfile);
    }

    @Nullable
    @Override
    protected PlayerInfo getPlayerInfo() {
        if (this.npcPlayerInfo == null) {
            if (Minecraft.getInstance().getConnection() instanceof IEDGClientPacketListener iedgClientPacketListener) {
                this.npcPlayerInfo = iedgClientPacketListener.getNPCPlayerInfo(this.getUUID());
            }
        }
        return this.npcPlayerInfo;
    }
}
