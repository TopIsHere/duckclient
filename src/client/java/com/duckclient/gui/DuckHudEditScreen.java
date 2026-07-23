package com.duckclient.gui;

import com.duckclient.DuckConfig;
import com.duckclient.hud.HudLayout;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Drag-to-move editor for the HUD panels. Doesn't render live gameplay
 * behind it (keeps this simple and reliable) - instead shows labeled
 * placeholder boxes matching each panel's real size, which you drag to
 * the position you want. Close it and the real HUD picks up the new spot.
 */
public class DuckHudEditScreen extends Screen {

	private enum Kind { FPS, PING, COORDS, KEYS }

	private final Screen parent;
	private final List<Panel> panels = new ArrayList<>();
	private Panel dragging;
	private int dragOffsetX, dragOffsetY;

	public DuckHudEditScreen(Screen parent) {
		super(Component.literal("Edit Duck HUD"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		panels.clear();
		panels.add(new Panel(Kind.FPS, "FPS", 70, HudLayout.LINE_HEIGHT + HudLayout.PADDING));
		panels.add(new Panel(Kind.PING, "Ping", 70, HudLayout.LINE_HEIGHT + HudLayout.PADDING));
		panels.add(new Panel(Kind.COORDS, "Coords", 140, HudLayout.LINE_HEIGHT + HudLayout.PADDING));
		panels.add(new Panel(Kind.KEYS, "Keys + CPS", HudLayout.keysWidth(), HudLayout.keysHeight(true)));

		this.addRenderableWidget(Button.builder(Component.literal("Done"), btn -> this.onClose())
				.bounds(this.width / 2 - 50, this.height - 26, 100, 20).build());
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		String hint = "Drag a panel to move it. Click the corner chip to show/hide it.";
		int hintWidth = this.minecraft.font.width(hint);
		graphics.text(this.minecraft.font, hint, this.width / 2 - hintWidth / 2, 10, 0xFFFFFFFF, true);

		for (Panel p : panels) {
			int x = p.getX();
			int y = p.getY();
			boolean visible = p.isVisible();

			int fillColor = visible ? 0x6033AAFF : 0x60555555;
			graphics.fill(x - 2, y - 2, x + p.width + 2, y + p.height + 2, fillColor);

			String label = p.name + (visible ? "" : " (hidden)");
			graphics.text(this.minecraft.font, label, x, y - 12, 0xFFFFFFFF, true);

			int chip = 10;
			int chipX = x + p.width - chip;
			int chipY = y - 2;
			graphics.fill(chipX, chipY, chipX + chip, chipY + chip, visible ? 0xFF33CC33 : 0xFFCC3333);

			if (p.kind == Kind.KEYS) {
				// Second, smaller chip just for the CPS line under the keystroke box.
				int cChip = 8;
				int cChipX = x + p.width - cChip;
				int cChipY = y + p.height - cChip;
				graphics.fill(cChipX, cChipY, cChipX + cChip, cChipY + cChip, DuckConfig.showCps ? 0xFF33CC33 : 0xFFCC3333);
				graphics.text(this.minecraft.font, "cps", x, y + p.height + 2, 0xFFAAAAAA, true);
			}
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		// Best-effort: 26.1 rebuilt mouse input around MouseButtonEvent.
		// event.x()/event.y() and event.button() match the pattern
		// confirmed for this version - see README if this line doesn't
		// compile against your exact build.
		double mouseX = event.x();
		double mouseY = event.y();
		int button = event.button();

		if (button == 0) {
			for (Panel p : panels) {
				int x = p.getX();
				int y = p.getY();

				if (p.kind == Kind.KEYS) {
					int cChip = 8;
					int cChipX = x + p.width - cChip;
					int cChipY = y + p.height - cChip;
					if (within(mouseX, mouseY, cChipX, cChipY, cChip, cChip)) {
						DuckConfig.showCps = !DuckConfig.showCps;
						DuckConfig.save();
						return true;
					}
				}

				int chip = 10;
				int chipX = x + p.width - chip;
				int chipY = y - 2;
				if (within(mouseX, mouseY, chipX, chipY, chip, chip)) {
					p.toggleVisible();
					DuckConfig.save();
					return true;
				}

				if (within(mouseX, mouseY, x - 2, y - 2, p.width + 4, p.height + 4)) {
					dragging = p;
					dragOffsetX = (int) mouseX - x;
					dragOffsetY = (int) mouseY - y;
					return true;
				}
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (dragging != null) {
			int newX = Math.max(0, (int) event.x() - dragOffsetX);
			int newY = Math.max(0, (int) event.y() - dragOffsetY);
			dragging.setPos(newX, newY);
			return true;
		}
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (dragging != null) {
			dragging = null;
			DuckConfig.save();
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public void onClose() {
		DuckConfig.save();
		this.minecraft.setScreen(this.parent);
	}

	private static boolean within(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx <= x + w && my >= y && my <= y + h;
	}

	private static class Panel {
		final Kind kind;
		final String name;
		final int width, height;

		Panel(Kind kind, String name, int width, int height) {
			this.kind = kind;
			this.name = name;
			this.width = width;
			this.height = height;
		}

		int getX() {
			return switch (kind) {
				case FPS -> DuckConfig.fpsX;
				case PING -> DuckConfig.pingX;
				case COORDS -> DuckConfig.coordsX;
				case KEYS -> DuckConfig.keysX;
			};
		}

		int getY() {
			return switch (kind) {
				case FPS -> DuckConfig.fpsY;
				case PING -> DuckConfig.pingY;
				case COORDS -> DuckConfig.coordsY;
				case KEYS -> DuckConfig.keysY;
			};
		}

		void setPos(int x, int y) {
			switch (kind) {
				case FPS -> { DuckConfig.fpsX = x; DuckConfig.fpsY = y; }
				case PING -> { DuckConfig.pingX = x; DuckConfig.pingY = y; }
				case COORDS -> { DuckConfig.coordsX = x; DuckConfig.coordsY = y; }
				case KEYS -> { DuckConfig.keysX = x; DuckConfig.keysY = y; }
			}
		}

		boolean isVisible() {
			return switch (kind) {
				case FPS -> DuckConfig.showFps;
				case PING -> DuckConfig.showPing;
				case COORDS -> DuckConfig.showCoords;
				case KEYS -> DuckConfig.showKeystrokes;
			};
		}

		void toggleVisible() {
			switch (kind) {
				case FPS -> DuckConfig.showFps = !DuckConfig.showFps;
				case PING -> DuckConfig.showPing = !DuckConfig.showPing;
				case COORDS -> DuckConfig.showCoords = !DuckConfig.showCoords;
				case KEYS -> DuckConfig.showKeystrokes = !DuckConfig.showKeystrokes;
			}
		}
	}
}
