/*
 * Steam 'n' Rails
 * Copyright (c) 2026 The Railways Team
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

package com.railwayteam.railways.registry.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.railwayteam.railways.content.shadow_realm.ShadowRealm;
import com.railwayteam.railways.mixin.AccessorGlobalRailwayManager;
import com.railwayteam.railways.mixin_interfaces.IShadowTrain;
import com.railwayteam.railways.mixin_interfaces.RailwaySavedDataDuck;
import com.railwayteam.railways.registry.CRPackets;
import com.railwayteam.railways.util.packet.ShadowTrainRestorePacket;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.AddTrainPacket;
import com.simibubi.create.content.trains.entity.Train;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.hasPermission;
import static net.minecraft.commands.Commands.literal;

public class ShadowRealmCommand {
    public static ArgumentBuilder<CommandSourceStack, ?> register() {
        return literal("shadow_realm")
            .requires(hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
            .then(banish())
            .then(restore())
            .then(kill());
    }

    private static ArgumentBuilder<CommandSourceStack, ?> banish() {
        return literal("banish")
            .then(argument("train", UuidArgument.uuid())
                .then(argument("key", IdentifierArgument.id())
                    .executes(ctx -> $banish(
                        ctx.getSource(),
                        UuidArgument.getUuid(ctx, "train"),
                        IdentifierArgument.getId(ctx, "key")
                    ))));
    }

    private static int $banish(CommandSourceStack source, UUID trainId, Identifier shadowKey) throws CommandSyntaxException {
        Train train = Create.RAILWAYS.trains.get(trainId);
        if (train == null) {
            source.sendFailure(Component.literal("No Train with id " + trainId.toString()
                .substring(0, 5) + "[...] was found"));
            return 0;
        }

        IShadowTrain shadowTrain = (IShadowTrain) train;
        if (shadowTrain.railways$isShadow()) {
            source.sendFailure(Component.literal("Train '").append(train.name)
                .append("' is already a shadow train"));
            return 0;
        }

        if (!ShadowRealm.hasRestorableSnapshot(train)) {
            source.sendFailure(Component.literal("Cannot banish '").append(train.name)
                .append("'. Carriage data is incomplete."));
            return 0;
        }

        ShadowRealm.banishTrain(train, shadowKey);

        source.sendSuccess(() -> Component.literal("Train '").append(train.name)
            .append("' banished to the shadow realm"), true);
        return 1;
    }

    private static ArgumentBuilder<CommandSourceStack, ?> restore() {
        return literal("restore")
            .then(storedKeyArgument()
                .executes(ctx -> $restore(
                    ctx.getSource(),
                    IdentifierArgument.getId(ctx, "key")
                )));
    }

    private static int $restore(CommandSourceStack source, Identifier shadowKey) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();

        var savedData = ((AccessorGlobalRailwayManager) Create.RAILWAYS).railways$getSavedData();
        UUID trainId = ((RailwaySavedDataDuck) savedData).railways$getShadowKeys().get(shadowKey);
        if (trainId == null) {
            source.sendFailure(Component.literal("No shadow train with key '" + shadowKey + "' was found"));
            return 0;
        }

        Train train = ((RailwaySavedDataDuck) savedData).railway$getShadowTrains().get(trainId);
        if (train == null) {
            source.sendFailure(Component.literal("Shadow train with key '" + shadowKey + "' has disappeared"));
            return 0;
        }

        if (!ShadowRealm.hasRestorableSnapshot(train)) {
            source.sendFailure(ShadowRealm.incompleteSnapshotMessage(train));
            return 0;
        }

        // The marker is deliberately sent first. AddTrainPacket then supplies the train through
        // Create Beta's registry-aware Train.STREAM_CODEC without duplicating its wire format.
        CRPackets.PACKETS.sendTo(player, new ShadowTrainRestorePacket(train.id));
        CRPackets.PACKETS.sendTo(player, new AddTrainPacket(train));

        source.sendSuccess(() -> Component.literal("Use a wrench on a track to restore '").append(train.name).append("'"), true);
        return 1;
    }
    
    private static ArgumentBuilder<CommandSourceStack, ?> kill() {
        return literal("kill")
            .then(storedKeyArgument()
                .executes(ctx -> $kill(
                    ctx.getSource(),
                    IdentifierArgument.getId(ctx, "key")
                )));
    }

    private static int $kill(CommandSourceStack source, Identifier shadowKey) {
        var savedData = ((AccessorGlobalRailwayManager) Create.RAILWAYS).railways$getSavedData();
        UUID trainId = ((RailwaySavedDataDuck) savedData).railways$getShadowKeys().get(shadowKey);
        if (trainId == null) {
            source.sendFailure(Component.literal("No shadow train with key '" + shadowKey + "' was found"));
            return 0;
        }

        Train train = ((RailwaySavedDataDuck) savedData).railway$getShadowTrains().get(trainId);
        if (train == null) {
            source.sendFailure(Component.literal("Shadow train with key '" + shadowKey + "' has disappeared"));
            return 0;
        }

        ((RailwaySavedDataDuck) savedData).railway$getShadowTrains().remove(trainId);
        ((RailwaySavedDataDuck) savedData).railways$getShadowKeys().remove(shadowKey);
        savedData.setDirty();

        source.sendSuccess(() -> Component.literal("Shadow train '").append(train.name).append("' has been permanently removed"), true);
        return 1;
    }

    private static RequiredArgumentBuilder<CommandSourceStack, Identifier> storedKeyArgument() {
        return argument("key", IdentifierArgument.id())
            .suggests(SuggestionProviders.serverOnly((server, context, builder) -> {
                var savedData = ((AccessorGlobalRailwayManager) Create.RAILWAYS).railways$getSavedData();
                if (savedData == null) return Suggestions.empty();
                var shadowKeys = ((RailwaySavedDataDuck) savedData).railways$getShadowKeys();
                return SuggestionContext.suggestResource(shadowKeys.keySet(), builder);
            }));
    }
}
