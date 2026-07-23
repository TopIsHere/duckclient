package com.duckclient.feature;

/**
 * Counts how many times the HUD element renders per second. The HUD
 * renders once per frame, so this doubles as an FPS counter without
 * needing to reach into Minecraft's internal (and version-fragile)
 * frame counter field.
 */
public class FrameTracker {
	private long windowStart = System.currentTimeMillis();
	private int framesThisWindow = 0;
	private int lastFps = 0;

	public void onFrame() {
		framesThisWindow++;
		long now = System.currentTimeMillis();
		if (now - windowStart >= 1000) {
			lastFps = framesThisWindow;
			framesThisWindow = 0;
			windowStart = now;
		}
	}

	public int getFps() {
		return lastFps;
	}
}
