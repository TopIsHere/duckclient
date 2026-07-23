package com.duckclient.feature;

import net.minecraft.client.Minecraft;

/**
 * "Performance Mode" toggle state.
 *
 * Earlier versions of this tried to flip Minecraft's own entityShadows/
 * particles render settings directly. That broke twice in a row against
 * 26.1.x - Mojang made those Options fields private in this version and
 * the new public accessor names aren't reliably documented yet anywhere
 * I could verify. Rather than guess a third time and risk another failed
 * build, this now just tracks on/off state safely.
 *
 * If you want the real settings flip back: open your build/reports (or
 * decompile client.jar with a tool like Vineflower) to find the current
 * public getter names on net.minecraft.client.Options for entityShadows
 * and particles, then wire apply()/revert() below to call them. Until
 * then, this is a places-to-hook-into stub rather than a functioning
 * graphics toggle - the settings menu will show it, but it currently
 * doesn't change anything in-game.
 */
public class PerformanceProfile {
	private boolean enabled = false;

	public boolean isEnabled() {
		return enabled;
	}

	public void toggle(Minecraft client) {
		enabled = !enabled;
	}
}
