package com.duckclient.hud;

import com.duckclient.DuckConfig;
import com.duckclient.feature.ClickTracker;
import com.duckclient.feature.FrameTracker;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;

/**
 * Draws the Duck Client overlay. Each panel (FPS, ping, coords, keystrokes)
 * has its own independently-movable position in DuckConfig, set via the
 * HUD editor (DuckHudEditScreen). CPS is drawn as part of the keystroke
 * panel, directly under the WASD box, rather than as its own line.
 */
public class DuckHud {
	static final int TEXT_COLOR = 0xFFFFFFFF;
	static final int BG_COLOR = 0x80000000;
	private static final long HIT_FLASH_MS = 150;

	public final FrameTracker frames = new FrameTracker();
	public final ClickTracker clicks = new ClickTracker();

	private long hitFlashUntil = 0;

	/** Called from the attack-entity hook in DuckClientClient. */
	public void flashHit() {
		hitFlashUntil = System.currentTimeMillis() + HIT_FLASH_MS;
	}

	public void render(GuiGraphicsExtractor context, DeltaTracker tickDelta) {
		frames.onFrame();

		Minecraft client = Minecraft.getInstance();

		// Hit indicator is a combat cue, not an info readout, so it draws
		// even if the player has toggled the rest of the HUD off with `]`.
		if (DuckConfig.showHitIndicator && System.currentTimeMillis() < hitFlashUntil) {
			drawHitIndicator(context, client);
		}

		if (!DuckConfig.hudEnabled) return;
		if (client.player == null || client.options == null) return;

		if (DuckConfig.showFps) {
			drawLine(context, client, "FPS: " + frames.getFps(), DuckConfig.fpsX, DuckConfig.fpsY);
		}

		if (DuckConfig.showPing) {
			int ping = getPing(client);
			// If getPing() below doesn't compile against your exact 26.1.x
			// build, see the README - this is the one spot most likely to
			// need a one-line fix depending on the final networking API.
			drawLine(context, client, "Ping: " + (ping >= 0 ? ping + "ms" : "n/a"), DuckConfig.pingX, DuckConfig.pingY);
		}

		if (DuckConfig.showCoords) {
			LocalPlayer p = client.player;
			String coords = String.format("XYZ: %.1f / %.1f / %.1f", p.getX(), p.getY(), p.getZ());
			drawLine(context, client, coords, DuckConfig.coordsX, DuckConfig.coordsY);
		}

		if (DuckConfig.showKeystrokes) {
			clicks.tick(client);
			drawKeystrokes(context, client, DuckConfig.keysX, DuckConfig.keysY);
		}
	}

	private void drawLine(GuiGraphicsExtractor context, Minecraft client, String text, int x, int y) {
		context.text(client.font, text, x, y, TEXT_COLOR, true);
	}

	private void drawKeystrokes(GuiGraphicsExtractor context, Minecraft client, int x, int y) {
		int box = HudLayout.KEY_BOX;
		int gap = HudLayout.KEY_GAP;

		KeyMapping up = client.options.keyUp;
		KeyMapping left = client.options.keyLeft;
		KeyMapping down = client.options.keyDown;
		KeyMapping right = client.options.keyRight;

		// W above A S D
		drawKey(context, client, "W", x + box + gap, y, up.isDown(), box);
		drawKey(context, client, "A", x, y + box + gap, left.isDown(), box);
		drawKey(context, client, "S", x + box + gap, y + box + gap, down.isDown(), box);
		drawKey(context, client, "D", x + (box + gap) * 2, y + box + gap, right.isDown(), box);

		if (DuckConfig.showCps) {
			int cpsY = y + box * 2 + gap + 2;
			String cpsText = clicks.getAttackCps() + " / " + clicks.getUseCps() + " cps";
			int textWidth = client.font.width(cpsText);
			int cpsX = x + HudLayout.keysWidth() / 2 - textWidth / 2;
			drawLine(context, client, cpsText, cpsX, cpsY);
		}
	}

	private void drawKey(GuiGraphicsExtractor context, Minecraft client, String label, int x, int y, boolean down, int size) {
		int fill = down ? 0xA0FFFFFF : BG_COLOR;
		context.fill(x, y, x + size, y + size, fill);
		int textColor = down ? 0xFF000000 : TEXT_COLOR;
		int textX = x + size / 2 - client.font.width(label) / 2;
		int textY = y + size / 2 - client.font.lineHeight / 2;
		context.text(client.font, label, textX, textY, textColor, false);
	}

	/**
	 * Best-effort ping lookup via the tab-list player entry. Wrapped in a
	 * try/catch because the exact networking class names for 26.1.x
	 * weren't fully documented yet at the time this was written - if it
	 * throws/doesn't compile, swap the body for whatever
	 * Minecraft.getInstance().getConnection().getPlayerInfo(uuid) exposes
	 * on your installed build (check docs.fabricmc.net -> Networking).
	 */
	private int getPing(Minecraft client) {
		try {
			var connection = client.getConnection();
			if (connection == null || client.player == null) return -1;
			var info = connection.getPlayerInfo(client.player.getUUID());
			return info != null ? info.getLatency() : -1;
		} catch (Throwable t) {
			return -1;
		}
	}

	private void drawHitIndicator(GuiGraphicsExtractor context, Minecraft client) {
		int cx = client.getWindow().getGuiScaledWidth() / 2;
		int cy = client.getWindow().getGuiScaledHeight() / 2;
		int size = 12;
		int thickness = 2;
		int color = 0xD0FF4444;

		// square outline around the crosshair, drawn as 4 thin bars
		context.fill(cx - size, cy - size, cx + size, cy - size + thickness, color);
		context.fill(cx - size, cy + size - thickness, cx + size, cy + size, color);
		context.fill(cx - size, cy - size, cx - size + thickness, cy + size, color);
		context.fill(cx + size - thickness, cy - size, cx + size, cy + size, color);
	}
}
