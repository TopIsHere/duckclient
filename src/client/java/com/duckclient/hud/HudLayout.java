package com.duckclient.hud;

/** Layout numbers shared between the HUD renderer and the drag-to-move editor. */
public final class HudLayout {
	public static final int LINE_HEIGHT = 10;
	public static final int KEY_BOX = 18;
	public static final int KEY_GAP = 2;
	public static final int PADDING = 3;

	private HudLayout() {
	}

	public static int keysWidth() {
		return KEY_BOX * 3 + KEY_GAP * 2;
	}

	public static int keysHeight(boolean withCps) {
		int wasd = KEY_BOX * 2 + KEY_GAP;
		return withCps ? wasd + LINE_HEIGHT + 2 : wasd;
	}
}
