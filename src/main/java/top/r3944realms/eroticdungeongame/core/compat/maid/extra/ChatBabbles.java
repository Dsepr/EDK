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

package top.r3944realms.eroticdungeongame.core.compat.maid.extra;

import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleData;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.implement.TextChatBubbleData;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.google.common.collect.Lists;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatBabbles {
    public static final Map<String, List<ChatBabble>> babbles = new HashMap<>();

    public record ChatBabble(String key, String type) {
        public static ChatBabble EMPTY = new ChatBabble("message.eroticdungeongame.empty", "common");
    }

    static {
        babbles.put("idle", Lists.newArrayList());
        babbles.put("find", Lists.newArrayList());
        babbles.put("toward", Lists.newArrayList());
        babbles.put("capture", Lists.newArrayList());
        babbles.put("no_vaild_device", Lists.newArrayList());
        babbles.put("bind", Lists.newArrayList());
        babbles.put("found_device", Lists.newArrayList());
        babbles.put("no_device_retry", Lists.newArrayList());
        babbles.put("no_device_still_looking", Lists.newArrayList());
        babbles.put("device_search_giveup", Lists.newArrayList());
        babbles.put("searching_device", Lists.newArrayList());
        babbles.put("reading_device", Lists.newArrayList());
        babbles.put("device_invalid", Lists.newArrayList());
        babbles.put("no_device_data", Lists.newArrayList());
        babbles.put("no_player_leashed", Lists.newArrayList());
        babbles.put("device_lost", Lists.newArrayList());
        babbles.put("leashed_player", Lists.newArrayList());
        babbles.put("task_complete", Lists.newArrayList());

        chatCommonBabble("capture", "message.eroticdungeongame.capture.1");
        chatCommonBabble("capture", "message.eroticdungeongame.capture.2");
        chatCommonBabble("capture", "message.eroticdungeongame.capture.3");
        chatMasterBabble("capture", "message.eroticdungeongame.capture.master.1");
        chatCommonBabble("find", "message.eroticdungeongame.find.1");
        chatCommonBabble("toward", "message.eroticdungeongame.toward.1");
        chatCommonBabble("no_vaild_device", "message.eroticdungeongame.device_not_found.1");
        chatCommonBabble("bind", "message.eroticdungeongame.bind.1");
        chatCommonBabble("idle", "message.eroticdungeongame.idle.1");
        chatMasterBabble("idle", "message.eroticdungeongame.idle.master.1");
        chatMasterBabble("idle", "message.eroticdungeongame.idle.master.2");

        // 找到设备
        chatCommonBabble("found_device", "message.eroticdungeongame.found_device.1");
        chatCommonBabble("found_device", "message.eroticdungeongame.found_device.2");
        chatCommonBabble("found_device", "message.eroticdungeongame.found_device.3");

        // 设备查找重试
        chatCommonBabble("no_device_retry", "message.eroticdungeongame.no_device_retry.1");
        chatCommonBabble("no_device_retry", "message.eroticdungeongame.no_device_retry.2");
        chatCommonBabble("no_device_retry", "message.eroticdungeongame.no_device_retry.3");

        // 还在寻找中
        chatCommonBabble("no_device_still_looking", "message.eroticdungeongame.no_device_still_looking.1");
        chatCommonBabble("no_device_still_looking", "message.eroticdungeongame.no_device_still_looking.2");

        // 放弃查找
        chatCommonBabble("device_search_giveup", "message.eroticdungeongame.device_search_giveup.1");
        chatMasterBabble("device_search_giveup", "message.eroticdungeongame.device_search_giveup.master.1");

        // 正在搜索设备
        chatCommonBabble("searching_device", "message.eroticdungeongame.searching_device.1");

        // 读取设备
        chatCommonBabble("reading_device", "message.eroticdungeongame.reading_device.1");

        // 设备无效
        chatCommonBabble("device_invalid", "message.eroticdungeongame.device_invalid.1");
        chatMasterBabble("device_invalid", "message.eroticdungeongame.device_invalid.master.1");

        // 没有设备数据
        chatCommonBabble("no_device_data", "message.eroticdungeongame.no_device_data.1");

        // 没有拴住的玩家
        chatCommonBabble("no_player_leashed", "message.eroticdungeongame.no_player_leashed.1");

        // 设备丢失
        chatCommonBabble("device_lost", "message.eroticdungeongame.device_lost.1");
        chatMasterBabble("device_lost", "message.eroticdungeongame.device_lost.master.1");

        // 已拴住玩家
        chatCommonBabble("leashed_player", "message.eroticdungeongame.leashed_player.1");
        chatCommonBabble("leashed_player", "message.eroticdungeongame.leashed_player.2");

        // 任务完成
        chatCommonBabble("task_complete", "message.eroticdungeongame.task_complete.1");
        chatMasterBabble("task_complete", "message.eroticdungeongame.task_complete.master.1");
    }

    public static void chatMasterBabble(String type, String message) {
        babbles.computeIfPresent(type, (s, chatBabbles) -> {
            ChatBabble master = new ChatBabble(message, "master");
            chatBabbles.add(master);
            return chatBabbles;
        });
    }

    public static void chatCommonBabble(String type, String message) {
        babbles.computeIfPresent(type, (s, chatBabbles) -> {
            ChatBabble master = new ChatBabble(message, "common");
            chatBabbles.add(master);
            return chatBabbles;
        });
    }

    public static ChatBabble getRandomBabble(String type, @NotNull EntityMaid maid) {
        List<ChatBabble> chatBabbles = babbles.get(type);
        return chatBabbles == null || chatBabbles.isEmpty() ? ChatBabble.EMPTY : chatBabbles.get(maid.getRandom().nextInt(chatBabbles.size()));
    }

    public static @NotNull Component getRandomBabbleComponent(String type, @NotNull EntityMaid maid) {
        Component component;
        Component ownerName = (maid.getOwner() != null)
                ? maid.getOwner().getName()
                : Component.literal("Master");
        ChatBabble randomBabble = getRandomBabble(type, maid);
        if (randomBabble.type.equals("master")) {
            component = Component.translatable(randomBabble.key, ownerName);
        } else {
            component = Component.translatable(randomBabble.key);
        }
        return component;
    }

    @Contract(value = "_, _ -> new", pure = true)
    public static @NotNull TextChatBubbleData createTextChatBubbleData(int existTick, Component text) {
        return TextChatBubbleData.create(existTick, text, TextChatBubbleData.TYPE_2, IChatBubbleData.DEFAULT_PRIORITY);
    }
}