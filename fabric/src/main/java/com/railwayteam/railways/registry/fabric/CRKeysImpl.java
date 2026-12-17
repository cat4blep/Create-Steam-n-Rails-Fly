/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2024 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.railwayteam.railways.registry.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public class CRKeysImpl {
    public static void registerKeyBinding(KeyMapping keyMapping) {
        KeyMappingHelper.registerKeyMapping(keyMapping);
    }

    public static int getBoundCode(KeyMapping keyMapping) {
        return KeyMappingHelper.getBoundKeyOf(keyMapping).getValue();
    }

    public static boolean matchesKey(KeyMapping keyMapping, int keyCode) {
        // SDL mouse buttons 4 and 5 share their numeric codes with the A and B keys.
        return keyMapping.matches(InputConstants.Type.KEYBOARD.getOrCreate(keyCode));
    }

    public static boolean isMouseBound(KeyMapping keyMapping) {
        return KeyMappingHelper.getBoundKeyOf(keyMapping).getType() == InputConstants.Type.MOUSE;
    }
}
