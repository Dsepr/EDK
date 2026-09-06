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

package top.r3944realms.eroticdungeongame.core.compat.maid;

import com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.LittleMaidExtension;
import com.github.tartaricacid.touhoulittlemaid.api.entity.data.TaskDataKey;
import com.github.tartaricacid.touhoulittlemaid.entity.data.TaskDataRegister;
import com.github.tartaricacid.touhoulittlemaid.entity.task.TaskManager;
import com.github.tartaricacid.touhoulittlemaid.item.bauble.BaubleManager;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.core.compat.maid.bauble.DungeonFilterBauble;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.DeviceTaskData;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.FilterTaskData;
import top.r3944realms.eroticdungeongame.core.compat.maid.task.BindPlayerToDeviceTask;
import top.r3944realms.eroticdungeongame.core.register.EDGItems;

@LittleMaidExtension
public class LittleMaid implements ILittleMaid {

    public static TaskDataKey<FilterTaskData> FILTER_DATA_KEY;

    public static TaskDataKey<DeviceTaskData> DEVICE_TASK_DATA_KEY;

    @Override
    public void registerTaskData(@NotNull TaskDataRegister register) {
        FILTER_DATA_KEY = register.register(
                EroticDungeon.rl("bind_player_to_device_filter"),
                FilterTaskData.CODEC
        );

        DEVICE_TASK_DATA_KEY = register.register(
                EroticDungeon.rl("device_task_data"),
                DeviceTaskData.CODEC
        );
    }

    @Override
    public void addMaidTask(TaskManager manager) {
        if (ModList.get().isLoaded("superleadrope")) {
            manager.add(new BindPlayerToDeviceTask());
        }

    }

    @Override
    public void bindMaidBauble(BaubleManager manager) {
        manager.bind(EDGItems.FILTER, new DungeonFilterBauble());
    }
}
