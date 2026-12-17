package com.railwayteam.railways.registry;

import com.mojang.blaze3d.platform.InputConstants;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.registry.fabric.CRKeysImpl;
import com.simibubi.create.foundation.utility.ControlsUtil;
import net.minecraft.client.KeyMapping;
import org.lwjgl.sdl.SDLMouse;

import java.util.HashSet;
import java.util.Set;

public enum CRKeys {
    BOGEY_MENU("bogey_menu", InputConstants.KEY_LALT), // 26.3: SDL scancodes
    CYCLE_MENU("cycle_menu", InputConstants.KEY_LALT);

    public static final Set<KeyMapping> NON_CONFLICTING_KEYMAPPINGS = new HashSet<>();
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Railways.asResource("railways"));

    private final String description;
    private final int key;
    private KeyMapping keybind;

    CRKeys(String description, int defaultKey) {
        this.description = Railways.MOD_ID + ".keyinfo." + description;
        this.key = defaultKey;
    }

    public static void register() {
        for (CRKeys key : values()) {
            key.keybind = new KeyMapping(key.description, key.key, CATEGORY);
            NON_CONFLICTING_KEYMAPPINGS.add(key.keybind);
            CRKeysImpl.registerKeyBinding(key.keybind);
        }
    }

    public static void fixBinds() {
        for (CRKeys key : values()) {
            if (key.keybind == null || key.keybind.isUnbound())
                continue;
            key.keybind.setDown(ControlsUtil.isActuallyPressed(key.keybind));
        }
    }

    public KeyMapping getKeybind() {
        return keybind;
    }

    public boolean isPressed() {
        return keybind != null && keybind.isDown();
    }

    public String getBoundKey() {
        return keybind == null ? "" : keybind.getTranslatedKeyMessage().getString().toUpperCase();
    }

    public int getBoundCode() {
        return keybind == null ? InputConstants.UNKNOWN.getValue() : CRKeysImpl.getBoundCode(keybind);
    }

    public boolean matchesKey(int keyCode) {
        return keybind != null && CRKeysImpl.matchesKey(keybind, keyCode);
    }

    public boolean isMouseBound() {
        return keybind != null && CRKeysImpl.isMouseBound(keybind);
    }

    public static boolean isKeyDown(int key) {
        return InputConstants.isKeyDown(key);
    }

    public static boolean isMouseButtonDown(int button) {
        if (button < InputConstants.MOUSE_BUTTON_LEFT || button > InputConstants.MOUSE_BUTTON_8)
            return false;
        // SDL reports button 1 in the least significant bit.
        return (SDLMouse.SDL_GetMouseState(null, null) & (1 << (button - 1))) != 0;
    }

    public static boolean ctrlDown() {
        return isKeyDown(InputConstants.KEY_LCONTROL) || isKeyDown(InputConstants.KEY_RCONTROL);
    }

    public static boolean shiftDown() {
        return isKeyDown(InputConstants.KEY_LSHIFT) || isKeyDown(InputConstants.KEY_RSHIFT);
    }

    public static boolean altDown() {
        return isKeyDown(InputConstants.KEY_LALT) || isKeyDown(InputConstants.KEY_RALT);
    }
}
