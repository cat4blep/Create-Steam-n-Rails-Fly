/*
 * Steam 'n' Rails
 * Copyright (c) 2026 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.railwayteam.railways.fabric_mixin;

import com.railwayteam.railways.content.shadow_realm.ShadowRealm;
import com.railwayteam.railways.content.shadow_realm.ShadowRealm.RestorationTarget;
import com.simibubi.create.content.trains.entity.TrainRelocationPacket;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Restores stored shadow trains on the server thread before Create looks for a live entity. */
@Mixin(value = TrainRelocationPacket.class, priority = 500, remap = false)
public abstract class MixinAllHandleTrainRelocationShadow {
    // Catnip invokes handle from Fabric's server-thread payload receiver.
    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void railways$restoreShadowTrain(ServerPlayer player, CallbackInfo ci) {
        TrainRelocationPacket packet = (TrainRelocationPacket) (Object) this;
        RestorationTarget target = new RestorationTarget(
            player.level(),
            packet.pos(),
            packet.hoveredBezier(),
            packet.direction(),
            packet.lookAngle()
        );
        ShadowRealm.handleTrainRelocationPacket(player, packet.trainId(), target, ci);
    }
}
