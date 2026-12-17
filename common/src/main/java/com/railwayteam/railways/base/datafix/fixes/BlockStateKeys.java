/*
 * Steam 'n' Rails
 * Copyright (c) 2026 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.railwayteam.railways.base.datafix.fixes;

import com.mojang.serialization.Dynamic;
import net.minecraft.world.level.block.state.StateHolder;

/** Vanilla upgrades world data before Railways runs. Create's own saved train palettes can still use the old keys. */
enum BlockStateKeys {
    LEGACY("Name", "Properties"),
    CURRENT(StateHolder.ID_TAG, StateHolder.PROPERTIES_TAG);

    final String id;
    final String properties;

    BlockStateKeys(String id, String properties) {
        this.id = id;
        this.properties = properties;
    }

    static BlockStateKeys of(Dynamic<?> state) {
        return state.get(CURRENT.id).result().isPresent() ? CURRENT : LEGACY;
    }
}
