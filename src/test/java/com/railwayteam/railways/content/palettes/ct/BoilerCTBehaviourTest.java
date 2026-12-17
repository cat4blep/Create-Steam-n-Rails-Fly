/*
 * Steam 'n' Rails
 * Copyright (c) 2026 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.railwayteam.railways.content.palettes.ct;

import com.simibubi.create.foundation.block.connected.HorizontalKryppersCTType;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoilerCTBehaviourTest {
    @ParameterizedTest
    @EnumSource(value = Axis.class, names = {"X", "Z"})
    void endBandsStayOnTheOutsideOfEverySideFace(Axis axis) {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        // A vanilla state with the same axis avoids loading Create's placement helpers outside Fabric.
        var boiler = Blocks.NETHER_PORTAL.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_AXIS, axis);
        Direction direction = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
        BlockPos positive = BlockPos.ZERO.relative(direction);
        BlockPos negative = BlockPos.ZERO.relative(direction.getOpposite());

        // The OBJ's flipped V coordinate puts the positive end at the top of the sprite.
        assertTile(boiler, Set.of(), 0);
        assertTile(boiler, Set.of(negative, positive), 1);
        assertTile(boiler, Set.of(positive), 2);
        assertTile(boiler, Set.of(negative), 3);
    }

    private static void assertTile(BlockState boiler, Set<BlockPos> neighbours, int tile) {
        var type = new HorizontalKryppersCTType();
        var behaviour = new BoilerCTBehaviour(null) {
            @Override
            public boolean connectsTo(BlockState state, BlockState other, BlockAndTintGetter reader,
                                      BlockPos pos, BlockPos otherPos, Direction face) {
                return neighbours.contains(otherPos);
            }
        };
        Axis axis = boiler.getValue(BlockStateProperties.HORIZONTAL_AXIS);
        for (Direction face : Direction.values()) {
            if (face.getAxis() == axis)
                continue;
            int context = behaviour.buildContext(BlockAndTintGetter.EMPTY, BlockPos.ZERO, boiler, face, type);
            assertEquals(tile, type.getTextureIndex(context), "Axis " + axis + ", face " + face);
        }
    }
}
