/*
 * Steam 'n' Rails
 * Copyright (c) 2026 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.railwayteam.railways.content.buffer.fabric;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BufferMaterialTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void acceptsBareBlockIdsAndFallsBackForMissingOrInvalidMaterials() {
        var tag = new CompoundTag();
        assertTrue(BufferModel.readItemMaterial(tag).isEmpty());
        tag.putInt("Material", 42);
        assertTrue(BufferModel.readItemMaterial(tag).isEmpty());
        tag.putString("Material", "minecraft:oak_planks");
        assertEquals(Blocks.OAK_PLANKS.defaultBlockState(), BufferModel.readItemMaterial(tag).orElseThrow());
    }

    @ParameterizedTest
    @CsvSource({"Name,Properties", "id,properties"})
    void readsMaterialPropertiesWithoutChangingTheItem(String id, String properties) {
        var state = new CompoundTag();
        state.putString(id, "minecraft:oak_log");
        var axis = new CompoundTag();
        axis.putString("axis", "x");
        state.put(properties, axis);
        var tag = new CompoundTag();
        tag.put("Material", state);
        var original = tag.copy();
        assertEquals(Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X),
            BufferModel.readItemMaterial(tag).orElseThrow());
        assertEquals(original, tag);
    }
}
