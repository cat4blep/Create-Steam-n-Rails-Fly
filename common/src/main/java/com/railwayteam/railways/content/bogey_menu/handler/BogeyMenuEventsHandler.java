package com.railwayteam.railways.content.bogey_menu.handler;

import com.railwayteam.railways.annotation.multiloader.MultiLoaderEvent;
import com.railwayteam.railways.content.bogey_menu.BogeyMenuScreen;
import com.railwayteam.railways.registry.CRKeys;
import com.railwayteam.railways.util.EntityUtils;
import com.simibubi.create.AllBlocks;
import net.createmod.catnip.gui.ScreenOpener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.GameType;

public class BogeyMenuEventsHandler {
	public static int COOLDOWN = 0;
	private static boolean wasPressed;

	@MultiLoaderEvent
	public static void clientTick() {
		boolean pressed = CRKeys.BOGEY_MENU.isPressed();
		if (COOLDOWN > 0 && !pressed)
			COOLDOWN--;
		if (pressed && !wasPressed && CRKeys.BOGEY_MENU.isMouseBound())
			tryOpen();
		wasPressed = pressed;
	}

	@MultiLoaderEvent
	public static void onKeyInput(int key, boolean pressed) {
		if (pressed && CRKeys.BOGEY_MENU.matchesKey(key))
			tryOpen();
	}

	private static void tryOpen() {
		Minecraft mc = Minecraft.getInstance();
		if (COOLDOWN > 0 || mc.gui.screen() != null)
			return;
		if (mc.gameMode == null || mc.gameMode.getPlayerMode() == GameType.SPECTATOR)
			return;

		LocalPlayer player = mc.player;
		if (player == null || !EntityUtils.isHoldingItem(player, item -> item == AllBlocks.RAILWAY_CASING.asItem()))
			return;

		ScreenOpener.open(new BogeyMenuScreen());
	}
}
