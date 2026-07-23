package com.duckclient;

import com.duckclient.feature.PerformanceProfile;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Toggle state + HUD panel positions, saved to config/duckclient.json so
 * everything survives a relaunch. Call DuckConfig.load() once on client
 * init and DuckConfig.save() any time something changes (the settings
 * screen, the HUD editor, and the commands all already do this).
 */
public class DuckConfig {
	public static boolean hudEnabled = true;
	public static boolean showFps = true;
	public static boolean showPing = true;
	public static boolean showCoords = true;
	public static boolean showCps = true;
	public static boolean showKeystrokes = true;
	public static boolean showHitIndicator = true;

	// Panel positions - each one independently movable via the HUD editor (O -> Edit HUD Layout).
	public static int fpsX = 6, fpsY = 6;
	public static int pingX = 6, pingY = 18;
	public static int coordsX = 6, coordsY = 30;
	public static int keysX = 6, keysY = 42;

	public static final PerformanceProfile performance = new PerformanceProfile();

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static Path configPath() {
		return FabricLoader.getInstance().getConfigDir().resolve("duckclient.json");
	}

	/** Plain data holder we (de)serialize - keeps Gson away from the static fields directly. */
	private static class Data {
		boolean hudEnabled = true;
		boolean showFps = true;
		boolean showPing = true;
		boolean showCoords = true;
		boolean showCps = true;
		boolean showKeystrokes = true;
		boolean showHitIndicator = true;

		int fpsX = 6, fpsY = 6;
		int pingX = 6, pingY = 18;
		int coordsX = 6, coordsY = 30;
		int keysX = 6, keysY = 42;
	}

	public static void load() {
		try {
			Path path = configPath();
			if (!Files.exists(path)) {
				save(); // first run - write out the defaults so the file exists
				return;
			}
			Data d = GSON.fromJson(Files.readString(path), Data.class);
			if (d == null) return;
			hudEnabled = d.hudEnabled;
			showFps = d.showFps;
			showPing = d.showPing;
			showCoords = d.showCoords;
			showCps = d.showCps;
			showKeystrokes = d.showKeystrokes;
			showHitIndicator = d.showHitIndicator;
			fpsX = d.fpsX; fpsY = d.fpsY;
			pingX = d.pingX; pingY = d.pingY;
			coordsX = d.coordsX; coordsY = d.coordsY;
			keysX = d.keysX; keysY = d.keysY;
		} catch (Exception e) {
			DuckClient.LOGGER.warn("Duck Client: couldn't load config, using defaults", e);
		}
	}

	public static void save() {
		try {
			Data d = new Data();
			d.hudEnabled = hudEnabled;
			d.showFps = showFps;
			d.showPing = showPing;
			d.showCoords = showCoords;
			d.showCps = showCps;
			d.showKeystrokes = showKeystrokes;
			d.showHitIndicator = showHitIndicator;
			d.fpsX = fpsX; d.fpsY = fpsY;
			d.pingX = pingX; d.pingY = pingY;
			d.coordsX = coordsX; d.coordsY = coordsY;
			d.keysX = keysX; d.keysY = keysY;
			Files.writeString(configPath(), GSON.toJson(d));
		} catch (IOException e) {
			DuckClient.LOGGER.warn("Duck Client: couldn't save config", e);
		}
	}
}
