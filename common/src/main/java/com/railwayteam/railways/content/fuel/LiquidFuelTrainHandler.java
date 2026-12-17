/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2024 The Railways Team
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

package com.railwayteam.railways.content.fuel;

import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.multiloader.PlatformAbstractionHelper;
import com.railwayteam.railways.multiloader.fabric.PlatformAbstractionHelperImpl;
import com.railwayteam.railways.util.FluidUtils;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageWrapper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

public class LiquidFuelTrainHandler {
    public static int handleFuelDraining(MountedFluidStorageWrapper fluidFuels) {
        return com.railwayteam.railways.content.fuel.fabric.LiquidFuelTrainHandlerImpl.handleFuelDraining(fluidFuels);
    }

    public static int handleFuelDraining(MountedFluidStorageWrapper fluidFuels, ServerLevel level) {
        return com.railwayteam.railways.content.fuel.fabric.LiquidFuelTrainHandlerImpl.handleFuelDraining(
            fluidFuels,
            level
        );
    }

    public static int handleFuelChecking(Object o) {
        return handleFuelChecking(o, null);
    }

    public static int handleFuelChecking(Object o, @Nullable ServerLevel level) {
        int burnTime;

        Fluid fluid = FluidUtils.getFluid(o);

        LiquidFuelType fuelType = getType(fluid);

        if (fuelType != null) {
            burnTime = fuelType.getInvalid() ? 0 : fuelType.getFuelTicks();
        } else {
            // Each drain consumes a tenth of a bucket at one quarter of its furnace burn time.
            burnTime = bucketBurnTime(fluid, level) / 40;
        }

        return burnTime;
    }

    private static int bucketBurnTime(Fluid fluid, @Nullable ServerLevel level) {
        Item bucket = BuiltInRegistries.ITEM.getValue(fluid.getBucket());
        if (bucket == null)
            return 0;
        return level == null
            ? PlatformAbstractionHelper.getBurnTime(bucket)
            : PlatformAbstractionHelperImpl.getBurnTime(bucket, level);
    }

    public static boolean isFuel(Fluid fluid) {
        return getType(fluid) != null || bucketBurnTime(fluid, null) > 0;
    }

    public static boolean isFuelForTanks(Fluid fluid) {
        // If realistic fuel tanks are enabled, check if the fluid/item is valid fuel
        return !CRConfigs.server().realism.realisticFuelTanks.get() || isFuel(fluid);
    }

    public static LiquidFuelType getType(Fluid fluid) {
        LiquidFuelType fuelType = LiquidFuelManager.isInTag(fluid);

        if (fuelType == null) {
            fuelType = LiquidFuelManager.getTypeForFluid(fluid);
        }

        return fuelType;
    }
}
