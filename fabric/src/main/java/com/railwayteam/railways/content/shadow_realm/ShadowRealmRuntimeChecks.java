/*
 * Steam 'n' Rails
 * Copyright (c) 2026 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.railwayteam.railways.content.shadow_realm;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.mixin.AccessorCarriage;
import com.railwayteam.railways.mixin.AccessorGlobalRailwayManager;
import com.railwayteam.railways.mixin_interfaces.IShadowTrain;
import com.railwayteam.railways.mixin_interfaces.RailwaySavedDataDuck;
import com.railwayteam.railways.util.Utils;
import com.railwayteam.railways.util.packet.ShadowTrainRestorePacket;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllEntityTypes;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.RailwaySavedData;
import com.simibubi.create.content.trains.entity.AddTrainPacket;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageBogey;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.graph.DimensionPalette;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.commands.ParseContext;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Development probes for persistence, commands, marker packets, and Create's train stream codec. */
public final class ShadowRealmRuntimeChecks {
    private static boolean registered;
    private static boolean checked;

    private ShadowRealmRuntimeChecks() {
    }

    public static void register() {
        if (registered || !Utils.isDevEnv()) {
            return;
        }
        registered = true;
        ServerLifecycleEvents.SERVER_STARTED.register(ShadowRealmRuntimeChecks::run);
    }

    private static void run(MinecraftServer server) {
        if (checked) {
            return;
        }
        checked = true;

        checkCommands(server);
        checkStorageDuck();
        checkMarkerPacket();
        checkCarriageSnapshots();
        checkTrainPersistenceAndNetworkCodec(server);
        Railways.LOGGER.info(
            "Shadow Realm storage, commands, persistence, marker packet, and AddTrain train-codec checks passed"
        );
    }

    private static void checkCommands(MinecraftServer server) {
        var parser = server.getCommands().parseBox();
        var source = server.createCommandSourceStack(server.overworld());
        var gamemaster = ParseContext.of(source.withPermission(LevelBasedPermissionSet.GAMEMASTER));
        var moderator = ParseContext.of(source.withPermission(LevelBasedPermissionSet.MODERATOR));
        // Unpack the command chains without executing any of them.
        for (String root : List.of("railways", "snr")) {
            for (String args : List.of(
                "fill_paint 0 0 0 1 1 1 light_blue replace red where minecraft:stone",
                "count_paint 0 0 0 1 1 1 blue where minecraft:stone",
                "shadow_realm restore railways:runtime_shadow_probe"
            )) {
                String command = root + " " + args;
                try {
                    parser.parse(command, gamemaster).unpack();
                } catch (CommandSyntaxException e) {
                    throw new IllegalStateException("Could not parse /" + command, e);
                }
                try {
                    parser.parse(command, moderator).unpack();
                    throw new IllegalStateException("Moderator unexpectedly allowed to use /" + command);
                } catch (CommandSyntaxException expected) {
                    // Only gamemasters and higher should see the command.
                }
            }
        }
    }

    private static void checkStorageDuck() {
        RailwaySavedData savedData = ((AccessorGlobalRailwayManager) Create.RAILWAYS).railways$getSavedData();
        require(savedData != null, "RailwaySavedData was unavailable after server start");
        RailwaySavedDataDuck shadowData = (RailwaySavedDataDuck) savedData;
        require(shadowData.railway$getShadowTrains() != null, "shadow train map was not initialized");
        require(shadowData.railways$getShadowKeys() != null, "shadow key map was not initialized");
    }

    private static void checkCarriageSnapshots() {
        // Use detached carriages only. No entity is spawned or added to the railway manager.
        var first = new Carriage(new CarriageBogey(AllBlocks.SMALL_BOGEY.get(), false, new CompoundTag()), null, 0);
        var second = new Carriage(new CarriageBogey(AllBlocks.SMALL_BOGEY.get(), false, new CompoundTag()), null, 0);
        var train = new Train(UUID.randomUUID(), null, null, List.of(first, second), List.of(5), false, 0);
        var firstTag = ((AccessorCarriage) first).railways$getSerialisedEntity();
        var secondTag = ((AccessorCarriage) second).railways$getSerialisedEntity();
        var contraption = new CompoundTag();
        contraption.putString("Type", "create:carriage");
        firstTag.putString("id", AllEntityTypes.CARRIAGE_CONTRAPTION.getId().toString());
        firstTag.store("TrainId", UUIDUtil.CODEC, train.id);
        firstTag.put("Contraption", contraption);
        require(!ShadowRealm.hasRestorableSnapshot(train), "accepted a train with one missing carriage");
        secondTag.merge(firstTag);
        require(ShadowRealm.hasRestorableSnapshot(train), "rejected saved carriage headers");
        secondTag.remove("Contraption");
        require(!ShadowRealm.hasRestorableSnapshot(train), "accepted an empty carriage entity");
    }

    private static void checkMarkerPacket() {
        UUID id = UUID.fromString("4f0974af-5398-4496-95d2-48adf1292547");
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            new ShadowTrainRestorePacket(id).write(buffer);
            require(new ShadowTrainRestorePacket(buffer).trainId().equals(id),
                "shadow restore marker packet UUID round-trip failed");
            require(!buffer.isReadable(), "shadow restore marker packet left unread bytes");
        } finally {
            buffer.release();
        }
    }

    private static void checkTrainPersistenceAndNetworkCodec(MinecraftServer server) {
        UUID id = UUID.fromString("1f1fab18-a36e-4eb2-97ac-32abe070cd87");
        Identifier shadowKey = Railways.asResource("runtime_shadow_probe");
        Train original = new Train(id, null, null, List.of(), List.of(), false, 3);
        ((IShadowTrain) original).railways$setShadow(shadowKey);

        DimensionPalette dimensions = new DimensionPalette();
        var persisted = Train.encode(original, NbtOps.INSTANCE, NbtOps.INSTANCE.empty(), dimensions).getOrThrow();
        Train persistedRoundTrip = Train.decode(NbtOps.INSTANCE, persisted, Map.of(), dimensions);
        require(shadowKey.equals(((IShadowTrain) persistedRoundTrip).railways$getShadowKey()),
            "ShadowKey was not preserved by Train persistence encoding");

        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(
            Unpooled.buffer(),
            server.registryAccess()
        );
        try {
            AddTrainPacket.STREAM_CODEC.encode(buffer, new AddTrainPacket(original));
            AddTrainPacket decoded = AddTrainPacket.STREAM_CODEC.decode(buffer);
            require(decoded.train().id.equals(id), "AddTrainPacket/Train.STREAM_CODEC changed the train UUID");
            require(decoded.train().mapColorIndex == 3,
                "AddTrainPacket/Train.STREAM_CODEC changed basic train metadata");
            require(!buffer.isReadable(), "AddTrainPacket train codec left unread bytes");
        } finally {
            buffer.release();
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("Shadow Realm runtime check failed: " + message);
        }
    }
}
