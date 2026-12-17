package com.railwayteam.railways.registry.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CRKeysImplTest {
    @Test
    void mouseAndKeyboardBindingsWithTheSameCodeStayDistinct() {
        KeyMapping menu = new KeyMapping("railways.test.menu", InputConstants.Type.MOUSE,
            InputConstants.MOUSE_BUTTON_4, KeyMapping.Category.MISC);
        MouseButtonEvent mouse4 = new MouseButtonEvent(0, 0, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_4, 0));
        assertTrue(menu.matchesMouse(mouse4));
        assertFalse(CRKeysImpl.matchesKey(menu, InputConstants.KEY_A));

        menu.setKey(InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_A));
        assertTrue(CRKeysImpl.matchesKey(menu, InputConstants.KEY_A));
        assertFalse(menu.matchesMouse(mouse4));

        menu.setKey(InputConstants.UNKNOWN);
        assertFalse(CRKeysImpl.matchesKey(menu, InputConstants.UNKNOWN.getValue()));
    }
}
