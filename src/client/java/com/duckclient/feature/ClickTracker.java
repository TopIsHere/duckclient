package com.duckclient.feature;

import net.minecraft.client.Minecraft;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Tracks left/right click timestamps in a rolling 1-second window so the
 * HUD can show attack CPS and use/block CPS. Pure client-side observation
 * of key state - it never sends extra input, so it can't be mistaken for
 * autoclicking.
 */
public class ClickTracker {
	private static final long WINDOW_MS = 1000;

	private final Deque<Long> attackClicks = new ArrayDeque<>();
	private final Deque<Long> useClicks = new ArrayDeque<>();

	private boolean wasAttackDown = false;
	private boolean wasUseDown = false;

	public void tick(Minecraft client) {
		if (client.options == null) return;

		long now = System.currentTimeMillis();

		boolean attackDown = client.options.keyAttack.isDown();
		if (attackDown && !wasAttackDown) {
			attackClicks.addLast(now);
		}
		wasAttackDown = attackDown;

		boolean useDown = client.options.keyUse.isDown();
		if (useDown && !wasUseDown) {
			useClicks.addLast(now);
		}
		wasUseDown = useDown;

		prune(attackClicks, now);
		prune(useClicks, now);
	}

	private void prune(Deque<Long> clicks, long now) {
		while (!clicks.isEmpty() && now - clicks.peekFirst() > WINDOW_MS) {
			clicks.pollFirst();
		}
	}

	public int getAttackCps() {
		return attackClicks.size();
	}

	public int getUseCps() {
		return useClicks.size();
	}
}
