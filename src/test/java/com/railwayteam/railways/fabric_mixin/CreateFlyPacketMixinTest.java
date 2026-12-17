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

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.fabric_mixin.client.MixinAllHandleShadowTrain;
import com.simibubi.create.content.trains.entity.AddTrainPacket;
import com.simibubi.create.content.trains.entity.TrainRelocationPacket;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.io.InputStream;
import java.lang.classfile.AnnotationValue;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;
import java.lang.classfile.instruction.InvokeInstruction;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class CreateFlyPacketMixinTest {
    @Test
    void clientShadowRestoreRunsInCatnipClientReceiver() throws Exception {
        assertTrue(ClientboundPacketPayload.class.isAssignableFrom(AddTrainPacket.class));
        assertShadowInjection(AddTrainPacket.class, LocalPlayer.class,
            MixinAllHandleShadowTrain.class, "railways$beginShadowRestore");
    }

    @Test
    void serverShadowRestoreRunsInCatnipServerReceiver() throws Exception {
        assertTrue(ServerboundPacketPayload.class.isAssignableFrom(TrainRelocationPacket.class));
        assertShadowInjection(TrainRelocationPacket.class, ServerPlayer.class,
            MixinAllHandleTrainRelocationShadow.class, "railways$restoreShadowTrain");
    }

    @Test
    void creativeRelocationWrapsBothTheTrackAndCarriageDistanceChecks() throws Exception {
        assertMixinTarget(MixinAllHandleRelocationRange.class, TrainRelocationPacket.class);
        Method callback = MixinAllHandleRelocationRange.class.getDeclaredMethod(
            "railways$unrestrictRelocationRange", Vec3.class, Position.class, double.class,
            Operation.class, ServerPlayer.class);
        assertFalse(Modifier.isStatic(callback.getModifiers()));
        assertEquals(boolean.class, callback.getReturnType());
        WrapOperation wrapper = callback.getAnnotation(WrapOperation.class);
        assertNotNull(wrapper);
        assertArrayEquals(new String[]{"handle"}, wrapper.method());
        assertEquals(1, wrapper.at().length);
        assertEquals("INVOKE", wrapper.at()[0].value());
        String target = wrapper.at()[0].target();
        long matches = readHandler(TrainRelocationPacket.class, ServerPlayer.class)
            .code().orElseThrow().elementStream()
            .filter(InvokeInstruction.class::isInstance)
            .map(InvokeInstruction.class::cast)
            .filter(invoke -> target.equals("L" + invoke.method().owner().asInternalName()
                + ";" + invoke.method().name().stringValue() + invoke.method().type().stringValue()))
            .count();
        assertEquals(2, matches);
    }

    private static void assertShadowInjection(
        Class<?> packet, Class<?> player, Class<?> mixin, String callbackName
    ) throws Exception {
        assertMixinTarget(mixin, packet);
        MethodModel handler = readHandler(packet, player);
        Method callback = mixin.getDeclaredMethod(callbackName, player, CallbackInfo.class);
        assertFalse(Modifier.isStatic(handler.flags().flagsMask()));
        assertEquals(void.class, callback.getReturnType());
        assertFalse(Modifier.isStatic(callback.getModifiers()));
        Inject injection = callback.getAnnotation(Inject.class);
        assertNotNull(injection);
        assertArrayEquals(new String[]{handler.methodName().stringValue()}, injection.method());
        assertTrue(injection.cancellable(), "Shadow train packets must bypass normal live-train handling");
        assertEquals(1, injection.at().length);
        assertEquals("HEAD", injection.at()[0].value(), "Catnip dispatches before calling handle");
    }

    // Reflecting on the packet's methods also loads carriage types that require Fabric access wideners.
    private static MethodModel readHandler(Class<?> packet, Class<?> player) throws IOException {
        String descriptor = "(" + player.descriptorString() + ")V";
        return readClass(packet).methods().stream()
            .filter(method -> method.methodName().equalsString("handle") && method.methodType().equalsString(descriptor))
            .findFirst().orElseThrow(() -> new AssertionError(packet.getName() + " is missing handle" + descriptor));
    }

    // @Mixin has CLASS retention, so reflection alone cannot check the target.
    private static void assertMixinTarget(Class<?> mixin, Class<?> packet) throws IOException {
        var annotation = readClass(mixin).findAttribute(Attributes.runtimeInvisibleAnnotations())
            .orElseThrow().annotations().stream()
            .filter(a -> a.className().equalsString(Mixin.class.descriptorString()))
            .findFirst().orElseThrow();
        var value = annotation.elements().stream().filter(e -> e.name().equalsString("value"))
            .findFirst().orElseThrow().value();
        var targets = assertInstanceOf(AnnotationValue.OfArray.class, value).values();
        assertEquals(1, targets.size());
        var target = assertInstanceOf(AnnotationValue.OfClass.class, targets.getFirst());
        assertEquals(packet.descriptorString(), target.className().stringValue());
    }

    private static ClassModel readClass(Class<?> type) throws IOException {
        try (InputStream resource = type.getResourceAsStream("/" + type.getName().replace('.', '/') + ".class")) {
            assertNotNull(resource, () -> type + " is missing from the test runtime classpath");
            return ClassFile.of().parse(resource.readAllBytes());
        }
    }
}
