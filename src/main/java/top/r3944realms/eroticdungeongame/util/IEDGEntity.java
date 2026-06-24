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

package top.r3944realms.eroticdungeongame.util;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.HashMap;
import java.util.Map;

public interface IEDGEntity {
    default void releaseEntityFromEDGDevice(long lock) {
        releaseEntityFromEDGDevice(lock, false);
    }
    default void releaseEntityFromEDGDevice(boolean force) {
        releaseEntityFromEDGDevice(-1, force);
    }
    void releaseEntityFromEDGDevice(long lock, boolean force);

    default void releaseEntityFromEDGDevice() {
        releaseEntityFromEDGDevice(false);
    }
    default ExtraData<?> getExtraEDGData() {
        return ExtraData.EMPTY;
    }

    interface ExtraData<T> {
        ExtraData<Void> EMPTY = new ExtraData<>() {
            final Map<String, Void> extraData = new HashMap<>(0);

            @Contract(pure = true)
            @Override
            public @NotNull @Unmodifiable Map<String, Void> getExtraDataMap() {
                return extraData;
            }

            @Override
            public Void setExtraData(String key, Void value) {
                return extraData.put(key, value);
            }

            @Override
            public void clear() {
                extraData.clear();
            }
        };

        Map<String, T> getExtraDataMap();

        T setExtraData(String key, T value);

        void clear();

        default T getExtraData(String key) {
            return getExtraDataMap().get(key);
        }
    }
}
