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

package top.r3944realms.eroticdungeongame.datagen.value;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.block.type.*;
import top.r3944realms.eroticdungeongame.core.register.EDGBlocks;
import top.r3944realms.eroticdungeongame.core.register.EDGItems;
import top.r3944realms.eroticdungeongame.core.register.EDGSoundEvents;
import top.r3944realms.eroticdungeongame.util.ColorContent;
import top.r3944realms.eroticdungeongame.util.WoodTypeHelper;
import top.r3944realms.lib39.datagen.value.ILangKeyValue;
import top.r3944realms.lib39.datagen.value.ILangKeyValueCollection;
import top.r3944realms.lib39.datagen.value.LangKeyValue;
import top.r3944realms.lib39.datagen.value.ModPartEnum;
import top.r3944realms.lib39.util.lang.Pair;
import top.r3944realms.lib39.util.lang.Tuple;

import java.util.ArrayList;
import java.util.List;

public enum EDGLangKey implements ILangKeyValueCollection {
    INSTANCE;
    /**
     * The Lang key values.
     */
    final List<LangKeyValue> langKeyValues = new ArrayList<>();
    EDGLangKey () {
        initLangKeyValues();
    }

    public void initLangKeyValues() {
        initKey();
        initEntityKeyValues();
        initBlockAndBlockItemLangKeyValues();
    }

    private void initKey() {
        LangKeyValue mod = LangKeyValue.ofKey(EroticDungeon.MOD_ID + ".name", ModPartEnum.DEFAULT,
                "Erotic Dungeon", "地牢游戏", "地牢游戲", "牢戯"
        );
        addLang(
                mod
        );
        addLang(
                LangKeyValue.ofSupplier(EDGItems.WHIP, ModPartEnum.ITEM,
                        "Whip", "鞭子", "鞭子", "鞭"
                )
        );
        addLang(
                LangKeyValue.ofKey(EDGSoundEvents.getSubTitleTranslateKey("lock"), ModPartEnum.SOUND,
                        "Lock", "上锁", "上鎖", "鎖"
                )
        );
        addLang(
                LangKeyValue.ofKey(EDGSoundEvents.getSubTitleTranslateKey("unlock"), ModPartEnum.SOUND,
                        "Unlock", "解锁", "解鎖", "解"
                )
        );
        addLang(
                LangKeyValue.ofKey(EDGSoundEvents.getSubTitleTranslateKey("whip"), ModPartEnum.SOUND,
                        "Whip Hit", "鞭子击打", "鞭子擊打", "鞭擊"
                )
        );
        addLang(
                LangKeyValue.ofKey(EDGSoundEvents.getSubTitleTranslateKey("in"), ModPartEnum.SOUND,
                        "Piston Sound", "活塞声", "活塞聲", "塞聲"
                )
        );
        addLang(
                LangKeyValue.ofKey(EDGSoundEvents.getSubTitleTranslateKey("out"), ModPartEnum.SOUND,
                        "Piston Sound", "活塞声", "活塞聲", "塞聲"
                )
        );
        addLang(
                LangKeyValue.ofKey(ModPartEnum.ENCHANTMENT.getFullKey(EroticDungeon.MOD_ID, "carrot_and_stick"), ModPartEnum.ENCHANTMENT,
                        "Carrot And Stick", "恩威并施", "恩威並施", "恩威並施"
                )
        );
        LangKeyValue dungeonTable = LangKeyValue.ofSupplier(EDGBlocks.DUNGEON_CRAFTING_TABLE, ModPartEnum.BLOCK,
                "Dungeon Crafting Table", "地牢工作台", "地牢工作台", "牢戯製物案"
        );


       addLang(LangKeyValue.ofKey(ModPartEnum.MESSAGE.getFullKey(EroticDungeon.MOD_ID, "love_machine"), ModPartEnum.MESSAGE,
               "Right click with a feather to adjust settings",
               "使用羽毛右键方块来调整设置",
               "使用羽毛右鍵方塊來調整設置",
               "以羽右擊方石，可調其設"
        ));
        addLang(LangKeyValue.ofKey("eroticdungeongame.message.quit.failed.locked", ModPartEnum.MESSAGE,
                "Failed to unride the device / release player: this device is locked",
                "退出设备 / 或释放玩家失敗：设备已上锁",
                "退出設備 / 或釋放玩家失敗：设备已上鎖",
                "离机 / 釋人未遂：已鎖"
        ));
        addLang(LangKeyValue.ofKey("eroticdungeongame.message.key.success.locked", ModPartEnum.MESSAGE,
                "Successfully locked the device",
                "成功锁定设备",
                "成功鎖定設備",
                "機關已閉"
        ));

        addLang(LangKeyValue.ofKey("eroticdungeongame.message.key.failed.mismatch", ModPartEnum.MESSAGE,
                "This key is mismatched with the current device",
                "此钥匙与当前设备不匹配",
                "此鑰匙與當前設備不匹配",
                "鑰機不契"
        ));
        addLang(LangKeyValue.ofSupplier(EDGItems.DEVICE_KEY, ModPartEnum.ITEM,
                "Device Key",
                "设备钥匙",
                "設備鑰匙",
                "机钥"
        ));
        addLang(LangKeyValue.ofKey(ModPartEnum.MESSAGE.getFullKey(EroticDungeon.MOD_ID, "dungeon_key_01"), ModPartEnum.MESSAGE,
                "Hold key in main hand and Right Click to lock the corresponding device",
                "主手持有钥匙右键锁定对应设备",
                "主手持有鑰匙右鍵鎖定對應設備",
                "主手持鑰，右擊，可鎖對應之機"
        ));
        addLang(LangKeyValue.ofKey(
                ModPartEnum.DESCRIPTION.getFullKey(EroticDungeon.MOD_ID, "key_content"),ModPartEnum.DESCRIPTION,
                "Device Key: ",
                "设备钥匙: ",
                "設備鑰匙: ",
                "机钥: "
        ));

        addLang(LangKeyValue.ofKey(ModPartEnum.MESSAGE.getFullKey(EroticDungeon.MOD_ID, "dungeon_key_02"), ModPartEnum.MESSAGE,
                "Hold key in main hand and Right Click to lock or unlock the corresponding device",
                "主手持有钥匙右键锁定或解锁对应设备",
                "主手持有鑰匙右鍵鎖定解鎖對應設備",
                "主手持鑰，右擊，可鎖啓對應之機"
        ));

        addLang(LangKeyValue.ofKey(ModPartEnum.MESSAGE.getFullKey(EroticDungeon.MOD_ID, "dungeon_key_03"), ModPartEnum.MESSAGE,
                "Hold key in main hand and press designated key to exit device/release player",
                "主手持有钥匙按下指定按键即可退出设备/或释放玩家",
                "主手持有鑰匙按下指定按鍵即可退出設備/或釋放玩家",
                "主手持鑰，按定鍵，可離開機/釋人"
        ));

        addLang(LangKeyValue.ofKey("eroticdungeongame.message.key.success.unlock", ModPartEnum.MESSAGE,
                "Successfully unlocked the device",
                "成功解锁设备",
                "成功解鎖設備",
                "機關已啓"
        ));
        addLang(LangKeyValue.ofKey("key.eroticdungeongame.quit", ModPartEnum.MESSAGE,
                "Unride the device/ Release player",
                "退出设备 / 释放玩家",
                "退出设备 / 釋放玩家",
                "离机 / 釋人"
        ));
        addLang(LangKeyValue.ofKey(
                "mount.eroticdungeongame.seat.onboard", ModPartEnum.MESSAGE,
                "Press %s to Exit",
                "按%s离开",
                "按%s離開",
                "按%s離開"
        ));
        addLang(LangKeyValue.copyOf("key.categories.eroticdungeongame", ModPartEnum.MESSAGE,
            mod
        ));

        addLang(
                LangKeyValue.ofKey("stat."+ EroticDungeon.MOD_ID + ".interact_with_dungeon_crafting_table", ModPartEnum.DESCRIPTION,
                        "Interactions with Dungeon Crafting Table", "与地牢工作台交互", "與地牢工作台交互", "操持地牢造物案"
                )
        );
        addLang(
                LangKeyValue.copyOf(EDGItems.DUNGEON_CRAFTING_TABLE, ModPartEnum.ITEM,
                        dungeonTable
                )
        );
        LangKeyValue loveMachine = LangKeyValue.ofSupplier(EDGBlocks.END_ROD_LOVE_MACHINE, ModPartEnum.BLOCK,
                "Love Machine", "爱机", "愛機", "戲械"
        );
        addLang(loveMachine);
        addLang(LangKeyValue.copyOf(EDGBlocks.LIGHTNING_ROD_LOVE_MACHINE, ModPartEnum.BLOCK,
                loveMachine
        ));
        addLang(
                LangKeyValue.copyOf(EDGItems.END_ROD_LOVE_MACHINE, ModPartEnum.ITEM,
                        loveMachine
                )
        );
        addLang(LangKeyValue.copyOf(EDGItems.LIGHTNING_ROD_LOVE_MACHINE, ModPartEnum.ITEM,
                loveMachine
        ));
        addLang(
                LangKeyValue.copyOf(ModPartEnum.CONTAINER.getFullKey(EroticDungeon.MOD_ID, "crafting_table"), ModPartEnum.CONTAINER,
                        dungeonTable
                )
        );
        addLang(
                LangKeyValue.copyOf("emi.category." + EroticDungeon.MOD_ID + ".dungeon_crafting_table", ModPartEnum.TITLE,
                        dungeonTable
                )
        );
        addLang(
                LangKeyValue.ofKey("entity.minecraft.villager." + EroticDungeon.MOD_ID + ".dungeon_craftsman", ModPartEnum.ENTITY,
                        "Dungeon Craftsman", "地牢工匠", "地牢工匠" ,"牢戯匠"
                )
        );
        // 偏移配置 GUI 翻译
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_config.title", ModPartEnum.GUI,
                        "Offset Configuration", "偏移设置", "偏移設置", "偏移設定"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_config.speed", ModPartEnum.GUI,
                        "Speed", "速度", "速度", "速度"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_config.offset_x", ModPartEnum.GUI,
                        "Offset X", "X轴偏移", "X軸偏移", "X軸偏移"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_config.offset_y", ModPartEnum.GUI,
                        "Offset Y", "Y轴偏移", "Y軸偏移", "Y軸偏移"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_config.offset_z", ModPartEnum.GUI,
                        "Offset Z", "Z轴偏移", "Z軸偏移", "Z軸偏移"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_config.enable_offset", ModPartEnum.GUI,
                        "Enable Offset", "启用偏移", "啟用偏移", "啟用偏移"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_config.apply", ModPartEnum.GUI,
                        "Apply", "应用", "應用", "應用"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_config.reset", ModPartEnum.GUI,
                        "Reset", "重置", "重置", "重置"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_config.close", ModPartEnum.GUI,
                        "Close", "关闭", "關閉", "關閉"
                )
        );

        // 偏移配置工具提示
        addLang(
                LangKeyValue.ofKey("tooltip.eroticdungeon.love_machine.config", ModPartEnum.MESSAGE,
                        "Sneak + Right-click to configure offset", "潜行+右键配置偏移", "潛行+右鍵配置偏移", "潛行+右鍵配置偏移"
                )
        );

        // 偏移配置消息
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.hint", ModPartEnum.MESSAGE,
                        "Drag to rotate 3D view", "拖拽旋转3D视角", "拖拽旋轉3D視角", "拖拽旋轉3D視角"
                )
        );
        addLang(
                LangKeyValue.ofKey("message.eroticdungeon.config_saved", ModPartEnum.MESSAGE,
                        "Offset configuration saved", "偏移设置已保存", "偏移設置已保存", "偏移設定已保存"
                )
        );
        addLang(
                LangKeyValue.ofKey("message.eroticdungeon.config_reset", ModPartEnum.MESSAGE,
                        "Offset configuration reset to default", "偏移设置已重置为默认", "偏移設置已重置為預設", "偏移設定已重置為預設"
                )
        );

        // 偏移范围提示
        addLang(
                LangKeyValue.ofKey("tooltip.eroticdungeon.offset_range", ModPartEnum.MESSAGE,
                        "Range: 0.0 - 1.0", "范围: 0.0 - 1.0", "範圍: 0.0 - 1.0", "範圍: 0.0 - 1.0"
                )
        );
        addLang(
                LangKeyValue.ofKey("tooltip.eroticdungeon.speed_range", ModPartEnum.MESSAGE,
                        "Range: 0.001 - 0.1", "范围: 0.001 - 0.1", "範圍: 0.001 - 0.1", "範圍: 0.001 - 0.1"
                )
        );

        // 偏移模式
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_mode.linear", ModPartEnum.GUI,
                        "Linear", "线性", "線性", "線性"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_mode.sine", ModPartEnum.GUI,
                        "Sine Wave", "正弦波", "正弦波", "正弦波"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_mode.circular", ModPartEnum.GUI,
                        "Circular", "圆形", "圓形", "圓形"
                )
        );

        // 偏移方向
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_direction.forward", ModPartEnum.GUI,
                        "Forward", "向前", "向前", "向前"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_direction.backward", ModPartEnum.GUI,
                        "Backward", "向后", "向後", "向後"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.offset_direction.bidirectional", ModPartEnum.GUI,
                        "Bidirectional", "双向", "雙向", "雙向"
                )
        );
// 状态指示
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.status.enabled", ModPartEnum.GUI,
                        "Enabled", "已启用", "已啟用", "已啟用"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.status.disabled", ModPartEnum.GUI,
                        "Disabled", "已禁用", "已禁用", "已禁用"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.status.active", ModPartEnum.GUI,
                        "Active", "激活", "激活", "激活"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.status.inactive", ModPartEnum.GUI,
                        "Inactive", "未激活", "未激活", "未激活"
                )
        );
        // 预览标签
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview", ModPartEnum.GUI,
                        "Preview", "预览", "預覽", "預覽"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.rotate_left", ModPartEnum.GUI,
                        "Rotate Left", "左旋转", "左旋轉", "左旋轉"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.rotate_right", ModPartEnum.GUI,
                        "Rotate Right", "右旋转", "右旋轉", "右旋轉"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.rotate_up", ModPartEnum.GUI,
                        "Rotate Up", "上旋转", "上旋轉", "上旋轉"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.rotate_down", ModPartEnum.GUI,
                        "Rotate Down", "下旋转", "下旋轉", "下旋轉"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.reset_view", ModPartEnum.GUI,
                        "Reset View", "重置视角", "重置視角", "重置視角"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.zoom_in", ModPartEnum.GUI,
                        "Zoom In", "放大", "放大", "放大"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.zoom_out", ModPartEnum.GUI,
                        "Zoom Out", "缩小", "縮小", "縮小"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.toggle_grid", ModPartEnum.GUI,
                        "Toggle Grid", "切换网格", "切換網格", "切換網格"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.toggle_axes", ModPartEnum.GUI,
                        "Toggle Axes", "切换坐标轴", "切換座標軸", "切換座標軸"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.toggle_planes", ModPartEnum.GUI,
                        "Toggle Planes", "切换平面", "切換平面", "切換平面"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.perspective_top", ModPartEnum.GUI,
                        "Top View", "顶视图", "頂視圖", "頂視圖"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.perspective_front", ModPartEnum.GUI,
                        "Front View", "前视图", "前視圖", "前視圖"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.perspective_side", ModPartEnum.GUI,
                        "Side View", "侧视图", "側視圖", "側視圖"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.perspective_iso", ModPartEnum.GUI,
                        "Isometric View", "等轴测图", "等軸測圖", "等軸測圖"
                )
        );
        // 坐标轴标签
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.axis.x", ModPartEnum.GUI,
                        "X", "X轴", "X軸", "X軸"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.axis.y", ModPartEnum.GUI,
                        "Y", "Y轴", "Y軸", "Y軸"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.axis.z", ModPartEnum.GUI,
                        "Z", "Z轴", "Z軸", "Z軸"
                )
        );

// 方向指示
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.direction.positive", ModPartEnum.GUI,
                        "+", "+方向", "+方向", "+方向"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.direction.negative", ModPartEnum.GUI,
                        "-", "-方向", "-方向", "-方向"
                )
        );

// 预览相关
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.3d_preview", ModPartEnum.GUI,
                        "3D Preview", "3D预览", "3D預覽", "3D預覽"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.preview.coordinates", ModPartEnum.GUI,
                        "Coordinates", "坐标", "座標", "座標"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.slider.min", ModPartEnum.MESSAGE,
                        "Minimum", "最小值", "最小值", "最小值"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.slider.max", ModPartEnum.MESSAGE,
                        "Maximum", "最大值", "最大值", "最大值"
                )
        );
        addLang(
                LangKeyValue.ofKey("gui.eroticdungeon.slider.default", ModPartEnum.MESSAGE,
                        "Default", "默认值", "預設值", "預設值"
                )
        );

        // 输入验证消息
        addLang(
                LangKeyValue.ofKey("message.eroticdungeon.invalid_value", ModPartEnum.MESSAGE,
                        "Invalid value. Please enter a number between %s and %s",
                        "无效值。请输入 %s 到 %s 之间的数字",
                        "無效值。請輸入 %s 到 %s 之間的數字",
                        "無效值。請輸入 %s 到 %s 之間的數字"
                )
        );
        addLang(
                LangKeyValue.ofKey("death.attack.fucked_0", ModPartEnum.MESSAGE,
                        "%s was fucked to die",
                        "%s 被艹死了",
                        "%s 被艹死了",
                        "%s 尋歡卒"
                )
        );
        addLang(
                LangKeyValue.ofKey("death.attack.fucked_1", ModPartEnum.MESSAGE,
                        "%s was killed by being stabbed",
                        "%s 被插死了",
                        "%s 被插死了",
                        "%s 極樂卒"
                )
        );
        addLang(
                LangKeyValue.ofKey("death.attack.fucked_0.entity", ModPartEnum.MESSAGE,
                        "%s was fucked to die by %s",
                        "%s 被 %s 艹死了",
                        "%s 被 %s 艹死了",
                        "%s 與 %s 尋歡卒"
                )
        );
        addLang(
                LangKeyValue.ofKey("death.attack.fucked_1.entity", ModPartEnum.MESSAGE,
                        "%s was killed by being stabbed with %s",
                        "%s 被 %s 插死了",
                        "%s 被 %s 插死了",
                        "%s 與 %s 極樂卒"
                )
        );
        addLang(
                LangKeyValue.ofKey("death.attack.whip_0", ModPartEnum.MESSAGE,
                        "%s was whipped to death",
                        "%s 被鞭打致死",
                        "%s 被鞭打致死",
                        "%s 鞭刑卒"
                )
        );

        addLang(
                LangKeyValue.ofKey("death.attack.whip_1", ModPartEnum.MESSAGE,
                        "%s couldn't survive the whipping",
                        "%s 没能承受住鞭刑",
                        "%s 沒能承受住鞭刑",
                        "%s 鞭責卒"
                )
        );

        addLang(
                LangKeyValue.ofKey("death.attack.whip_2", ModPartEnum.MESSAGE,
                        "%s collapsed under the lash",
                        "%s 倒在了鞭下",
                        "%s 倒在了鞭下",
                        "%s 鞭下卒"
                )
        );
        addLang(
                LangKeyValue.ofKey("death.attack.whip_0.entity", ModPartEnum.MESSAGE,
                        "%s was whipped to death by %s",
                        "%s 被 %s 鞭打致死",
                        "%s 被 %s 鞭打致死",
                        "%s 與 %s 鞭刑卒"
                )
        );

        addLang(
                LangKeyValue.ofKey("death.attack.whip_1.entity", ModPartEnum.MESSAGE,
                        "%s was mercilessly whipped by %s",
                        "%s 被 %s 無情地鞭打致死",
                        "%s 被 %s 無情地鞭打致死",
                        "%s 與 %s 苛責卒"
                )
        );

        addLang(
                LangKeyValue.ofKey("death.attack.whip_2.entity", ModPartEnum.MESSAGE,
                        "%s collapsed under %s's whip",
                        "%s 倒在了 %s 的鞭下",
                        "%s 倒在了 %s 的鞭下",
                        "%s 與 %s 鞭下卒"
                )
        );



    }
    private void initEntityKeyValues() {
        addLang(
                LangKeyValue.ofKey(ModPartEnum.ENTITY.getFullKey(EroticDungeon.MOD_ID, "seat"), ModPartEnum.ENTITY,
                    "Seat", "座椅", "座椅", "座"
                )
        );
    }

    private void initBlockAndBlockItemLangKeyValues() {
        for (RackBlock rackBlock : EDGBlocks.getRackBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(rackBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> rackBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Rack",
                    woodNameTranslation.get(1) + "拉肢架",
                    woodNameTranslation.get(2) + "拉肢架",
                    woodNameTranslation.get(3) + "拉肢架"
            );
            addLang(keyValue);
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.RACK_ITEMS.get(rackBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (CuffBedBlock cuffedBlock : EDGBlocks.getCuffedBlocks()) {
            Tuple colorNameTranslation = ColorContent.getColorNameTranslation(cuffedBlock.getColor());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> cuffedBlock, ModPartEnum.BLOCK,
                    colorNameTranslation.get(0) + " Cuff Bed",
                    colorNameTranslation.get(1) + "拘束床",
                    colorNameTranslation.get(2) + "拘束床",
                    colorNameTranslation.get(3) + "拘束床"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.CUFF_BED_ITEMS.get(cuffedBlock.getColor()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (CruxBlock cruxBlock : EDGBlocks.getCruxBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(cruxBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> cruxBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Crux",
                    woodNameTranslation.get(1) + "十字架",
                    woodNameTranslation.get(2) + "十字架",
                    woodNameTranslation.get(3) + "十字架"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.CRUX_ITEMS.get(cruxBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (PetrineCrossBlock petrineCrossBlock : EDGBlocks.getPetrineCrossBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(petrineCrossBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> petrineCrossBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Petrine Cross",
                    woodNameTranslation.get(1) + "彼得十字架",
                    woodNameTranslation.get(2) + "彼得十字架",
                    woodNameTranslation.get(3) + "十字架"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.PETRINE_CROSS_ITEMS.get(petrineCrossBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (XCrossBlock xCrossBlock : EDGBlocks.getXCrossBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(xCrossBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> xCrossBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " X Cross",
                    woodNameTranslation.get(1) + "X形十字架",
                    woodNameTranslation.get(2) + "X形十字架",
                    woodNameTranslation.get(3) + "乂形架"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.X_CROSS_ITEMS.get(xCrossBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (SpanishDonkeyBlock spanishDonkeyBlock : EDGBlocks.getSpanishDonkeyBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(spanishDonkeyBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> spanishDonkeyBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Spanish Donkey",
                    woodNameTranslation.get(1) + "木马",
                    woodNameTranslation.get(2) + "木馬",
                    woodNameTranslation.get(3) + "木驢"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.SPANISH_DONKEY_ITEMS.get(spanishDonkeyBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (PilloryBlock pilloryBlock : EDGBlocks.getPilloryBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(pilloryBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> pilloryBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Pillory",
                    woodNameTranslation.get(1) + "颈手枷",
                    woodNameTranslation.get(2) + "頸手枷",
                    woodNameTranslation.get(3) + "枷鎖"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.PILLORY_ITEMS.get(pilloryBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (WallRackBlock wallRackBlock : EDGBlocks.getWallRackBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(wallRackBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> wallRackBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Wall Rack",
                    woodNameTranslation.get(1) + "壁挂拉肢架",
                    woodNameTranslation.get(2) + "壁掛拉肢架",
                    woodNameTranslation.get(3) + "牆架"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.WALL_RACK_ITEMS.get(wallRackBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }

        for (HangingPostBlock hangingPostBlock : EDGBlocks.getHangingPostBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(hangingPostBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> hangingPostBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Hanging Post",
                    woodNameTranslation.get(1) + "悬挂架",
                    woodNameTranslation.get(2) + "懸挂架",
                    woodNameTranslation.get(3) + "絞刑架"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.HANGING_POST_ITEMS.get(hangingPostBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (ProneBenchBlock proneBenchBlock : EDGBlocks.getProneBenchBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(proneBenchBlock.getWoodType());
            Tuple colorNameTranslation = ColorContent.getColorNameTranslation(proneBenchBlock.getColor());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> proneBenchBlock, ModPartEnum.BLOCK,
                    colorNameTranslation.get(0) + " " + woodNameTranslation.get(0) + " Prone Bench",
                    "" + colorNameTranslation.get(1) + woodNameTranslation.get(1) + "俯卧凳",
                    "" + colorNameTranslation.get(2) + woodNameTranslation.get(2) + "俯卧凳",
                    "" + colorNameTranslation.get(3) + woodNameTranslation.get(3) + "刑凳"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.PRONE_BENCH_ITEMS.get(Pair.of(proneBenchBlock.getColor(), proneBenchBlock.getWoodType())), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (CuffPoleBlock cuffPoleBlock : EDGBlocks.getCuffPoleBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(cuffPoleBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> cuffPoleBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Cuff Pole",
                    woodNameTranslation.get(1) + "锁链柱",
                    woodNameTranslation.get(2) + "鎖鏈柱",
                    woodNameTranslation.get(3) + "刑柱"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.CUFF_POLE_ITEMS.get(cuffPoleBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        {
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    EDGItems.IRON_CAGE_ITEM, ModPartEnum.ITEM,
                    "Iron Cage", "铁笼", "鐵籠", "籠"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGBlocks.IRON_CAGE, ModPartEnum.BLOCK,
                            keyValue
                    )
            );
        }
    }

    @Contract(pure = true)
    @Override
    public @Unmodifiable List<? extends ILangKeyValue> getValues() {
        return List.copyOf(langKeyValues);
    }

    /**
     * Add lang.
     *
     * @param keyValue the key value
     */
    public void addLang(LangKeyValue keyValue) {
        langKeyValues.add(keyValue);
    }

    /**
     * Clear.
     */
    public void clear() {
        langKeyValues.clear();
    }
}
