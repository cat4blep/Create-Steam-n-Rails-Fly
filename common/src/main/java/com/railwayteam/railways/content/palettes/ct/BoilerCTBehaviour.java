package com.railwayteam.railways.content.palettes.ct;

import com.railwayteam.railways.content.palettes.boiler.BoilerBlock;
import com.zurrtum.create.client.foundation.block.connected.CTSpriteShiftEntry;
import com.zurrtum.create.client.foundation.block.connected.ConnectedTextureBehaviour;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class BoilerCTBehaviour extends ConnectedTextureBehaviour.Base {
    private final CTSpriteShiftEntry shift;

    public BoilerCTBehaviour(CTSpriteShiftEntry shift) {
        this.shift = shift;
    }

    @Override
    public CTSpriteShiftEntry getShift(BlockState state, Direction direction, TextureAtlasSprite sprite) {
        return shift;
    }

    @Override
    protected Direction getRightDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
        Axis axis = state.getValue(BlockStateProperties.HORIZONTAL_AXIS);
        if (face.getAxis() == axis)
            return super.getRightDirection(reader, pos, state, face);

        // Every side of the boiler OBJ uses the same UV direction along the shaft.
        // Undo Create's face-relative flip so the right neighbour is always +X or +Z.
        boolean mirrored = face == Direction.DOWN || face.getAxisDirection() == AxisDirection.POSITIVE;
        return Direction.fromAxisAndDirection(axis, mirrored ? AxisDirection.NEGATIVE : AxisDirection.POSITIVE);
    }

    @Override
    public boolean connectsTo(BlockState state, BlockState other, BlockAndTintGetter reader,
                              BlockPos pos, BlockPos otherPos, Direction face) {
        if (!super.connectsTo(state, other, reader, pos, otherPos, face))
            return false;
        return other.getValue(BlockStateProperties.HORIZONTAL_AXIS) == state.getValue(BlockStateProperties.HORIZONTAL_AXIS)
                && other.getValue(BoilerBlock.RAISED) == state.getValue(BoilerBlock.RAISED);
    }
}
