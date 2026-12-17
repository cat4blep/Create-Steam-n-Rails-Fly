/*
 * Steam 'n' Rails
 * Copyright (c) 2026 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.railwayteam.railways.base.datafix;

import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StructurePaletteTest {
    @ParameterizedTest
    @ValueSource(strings = {
        "/assets/railways/ponder/conductor.nbt",
        "/assets/railways/ponder/conductor_redstone.nbt",
        "/assets/railways/ponder/coupler.nbt",
        "/assets/railways/ponder/coupler_alignment.nbt",
        "/assets/railways/ponder/door_modes.nbt",
        "/assets/railways/ponder/semaphore.nbt",
        "/assets/railways/ponder/switch.nbt",
        "/data/railways/structure/handcar/assembly.nbt",
        "/data/railways/structure/palettes_showcase.nbt"
    })
    void packagedTemplateUsesCurrentBlockStateKeys(String resource) throws IOException {
        try (var stream = StructurePaletteTest.class.getResourceAsStream(resource)) {
            assertNotNull(stream, resource);
            var template = NbtIo.readCompressed(stream, NbtAccounter.create(4 * 1024 * 1024));
            var palette = template.getList("palette").orElseThrow();
            assertFalse(palette.isEmpty());
            for (int i = 0; i < palette.size(); i++) {
                var state = palette.getCompound(i).orElseThrow();
                assertFalse(state.getStringOr("id", "").isEmpty(), state::toString);
                assertFalse(state.contains("Name") || state.contains("Properties"), state::toString);
            }
            template.getList("blocks").orElseThrow().compoundStream().forEach(block -> {
                int index = block.getIntOr("state", -1);
                assertTrue(index >= 0 && index < palette.size(), block::toString);
            });
        }
    }
}
