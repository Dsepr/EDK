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

package top.r3944realms.eroticdungeongame.content.block.part;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum AdvanceSeatPart implements StringRepresentable {
    /**
     * Override: Left
     */
    HEAD("head"),
    MIDDLE("middle"),
    /**
     * Override: Right
     */
    FOOT("foot"),
    ;
    private final String name;
    AdvanceSeatPart(String name) {
        this.name = name;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.name;
    }
}

