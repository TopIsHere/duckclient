package com.duckclient.gui;

import com.duckclient.DuckConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * Simple vertical list of toggle buttons. Pressing a button flips the
 * matching DuckConfig field and reopens the screen so the label updates -
 * a bit blunt, but avoids depending on Button's live-label-update API,
 * which has moved around a lot across recent versions.
 */
public class DuckConfigScreen extends Screen {
	private final Screen parent;

	public DuckConfigScreen(Screen parent) {
		super(Component.literal("Duck Client Settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int centerX = this.width / 2;
		int y = this.height / 2 - 112;
		int buttonWidth = 220;
		int buttonHeight = 20;
		int gap = 4;

		addToggle(centerX, y, buttonWidth, buttonHeight, "Show FPS", DuckConfig.showFps, v -> DuckConfig.showFps = v);
		y += buttonHeight + gap;

		addToggle(centerX, y, buttonWidth, buttonHeight, "Show Ping", DuckConfig.showPing, v -> DuckConfig.showPing = v);
		y += buttonHeight + gap;

		addToggle(centerX, y, buttonWidth, buttonHeight, "Show Coordinates", DuckConfig.showCoords, v -> DuckConfig.showCoords = v);
		y += buttonHeight + gap;

		addToggle(centerX, y, buttonWidth, buttonHeight, "Show CPS", DuckConfig.showCps, v -> DuckConfig.showCps = v);
		y += buttonHeight + gap;

		addToggle(centerX, y, buttonWidth, buttonHeight, "Show Keystrokes", DuckConfig.showKeystrokes, v -> DuckConfig.showKeystrokes = v);
		y += buttonHeight + gap;

		addToggle(centerX, y, buttonWidth, buttonHeight, "Hit Indicator", DuckConfig.showHitIndicator, v -> DuckConfig.showHitIndicator = v);
		y += buttonHeight + gap;

		Minecraft client = Minecraft.getInstance();
		boolean perfOn = DuckConfig.performance.isEnabled();
		this.addRenderableWidget(Button.builder(
				Component.literal("Performance Mode: " + (perfOn ? "ON" : "OFF")),
				btn -> {
					DuckConfig.performance.toggle(client);
					client.setScreen(new DuckConfigScreen(this.parent));
				}
		).bounds(centerX - buttonWidth / 2, y, buttonWidth, buttonHeight).build());
		y += buttonHeight + gap;

		this.addRenderableWidget(Button.builder(
				Component.literal("Edit HUD Layout..."),
				btn -> client.setScreen(new DuckHudEditScreen(this.parent))
		).bounds(centerX - buttonWidth / 2, y, buttonWidth, buttonHeight).build());
		y += buttonHeight + gap * 3;

		this.addRenderableWidget(Button.builder(
				Component.literal("Done"),
				btn -> this.onClose()
		).bounds(centerX - buttonWidth / 2, y, buttonWidth, buttonHeight).build());
	}

	private void addToggle(int centerX, int y, int width, int height, String label, boolean current, Consumer<Boolean> setter) {
		this.addRenderableWidget(Button.builder(
				Component.literal(label + ": " + (current ? "ON" : "OFF")),
				btn -> {
					setter.accept(!current);
					DuckConfig.save();
					Minecraft.getInstance().setScreen(new DuckConfigScreen(this.parent));
				}
		).bounds(centerX - width / 2, y, width, height).build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		int centerX = this.width / 2;
		String title = this.getTitle().getString();
		int titleWidth = this.minecraft.font.width(title);
		graphics.text(this.minecraft.font, title, centerX - titleWidth / 2, this.height / 2 - 134, 0xFFFFFFFF, true);
	}

	@Override
	public void onClose() {
		this.minecraft.setScreen(this.parent);
	}
}
