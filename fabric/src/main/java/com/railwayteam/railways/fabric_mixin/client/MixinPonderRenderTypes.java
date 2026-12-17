/*
 * Steam 'n' Rails
 * Copyright (c) 2026 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.railwayteam.railways.fabric_mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.createmod.catnip.render.PonderRenderTypes;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PonderRenderTypes.class)
public abstract class MixinPonderRenderTypes {
    // All entity block layers share this step, including the translucent OIT variants.
    // Bind UV1 so Iris never samples stale overlay data on moving contraptions.
    @ModifyExpressionValue(method = "<clinit>", at = @At(value = "INVOKE", target =
        "Lnet/minecraft/client/renderer/rendertype/RenderSetup$RenderSetupBuilder;affectsCrumbling()Lnet/minecraft/client/renderer/rendertype/RenderSetup$RenderSetupBuilder;"))
    private static RenderSetup.RenderSetupBuilder railways$bindEntityOverlay(RenderSetup.RenderSetupBuilder builder) {
        return builder.useOverlay();
    }
}
