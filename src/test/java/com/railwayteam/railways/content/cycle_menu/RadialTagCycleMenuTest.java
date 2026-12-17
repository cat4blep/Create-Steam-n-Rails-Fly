package com.railwayteam.railways.content.cycle_menu;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RadialTagCycleMenuTest {
    @Test
    void onlyLeftClickSelectsAnOccupiedHeadstockSlot() {
        var left = click(InputConstants.MOUSE_BUTTON_LEFT);
        assertTrue(RadialTagCycleMenu.isSelectionClick(left, 0, 7));
        assertTrue(RadialTagCycleMenu.isSelectionClick(left, 6, 7));
        assertFalse(RadialTagCycleMenu.isSelectionClick(left, -1, 7));
        assertFalse(RadialTagCycleMenu.isSelectionClick(left, 7, 7));
        assertFalse(RadialTagCycleMenu.isSelectionClick(click(InputConstants.MOUSE_BUTTON_RIGHT), 1, 7));
        assertFalse(RadialTagCycleMenu.isSelectionClick(click(InputConstants.MOUSE_BUTTON_MIDDLE), 1, 7));
    }

    private static MouseButtonEvent click(int button) {
        return new MouseButtonEvent(0, 0, new MouseButtonInfo(button, 0));
    }
}
