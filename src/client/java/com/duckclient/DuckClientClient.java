package com.duckclient;

import com.duckclient.gui.DuckConfigScreen;
import com.duckclient.hud.DuckHud;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import org.lwjgl.glfw.GLFW;

public class DuckClientClient implements ClientModInitializer {

	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath(DuckClient.MOD_ID, "main")
	);

	// Right bracket toggles the HUD, O opens the settings menu - neither
	// collides with vanilla defaults on a standard US layout.
	private static final KeyMapping TOGGLE_HUD = new KeyMapping(
			"key.duckclient.togglehud",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_RIGHT_BRACKET,
			CATEGORY
	);

	private static final KeyMapping OPEN_MENU = new KeyMapping(
			"key.duckclient.openmenu",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_O,
			CATEGORY
	);

	private final DuckHud hud = new DuckHud();

	@Override
	public void onInitializeClient() {
		DuckConfig.load();

		KeyMappingHelper.registerKeyMapping(TOGGLE_HUD);
		KeyMappingHelper.registerKeyMapping(OPEN_MENU);

		HudElementRegistry.addLast(
				Identifier.fromNamespaceAndPath(DuckClient.MOD_ID, "duck_hud"),
				hud::render
		);

		// Hit indicator: flashes the crosshair whenever you attack an
		// entity. Fires on the attack attempt (same moment vanilla plays
		// the swing), not a confirmed damage packet - good enough for a
		// combat cue without needing to touch networking code.
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			hud.flashHit();
			return InteractionResult.PASS;
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (TOGGLE_HUD.consumeClick()) {
				DuckConfig.hudEnabled = !DuckConfig.hudEnabled;
				DuckConfig.save();
				announce(client, "HUD: " + (DuckConfig.hudEnabled ? "on" : "off"));
			}
			while (OPEN_MENU.consumeClick()) {
				if (client.screen == null) {
					client.setScreen(new DuckConfigScreen(null));
				}
			}
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
				dispatcher.register(ClientCommands.literal("duckclient")
						.executes(ctx -> {
							ctx.getSource().getClient().execute(() ->
									ctx.getSource().getClient().setScreen(new DuckConfigScreen(null)));
							return 1;
						})
						.then(ClientCommands.literal("hud").executes(ctx -> {
							DuckConfig.hudEnabled = !DuckConfig.hudEnabled;
							DuckConfig.save();
							ctx.getSource().sendFeedback(Component.literal(
									"Duck Client HUD: " + (DuckConfig.hudEnabled ? "on" : "off")));
							return 1;
						}))
						.then(ClientCommands.literal("perf").executes(ctx -> {
							Minecraft client = ctx.getSource().getClient();
							DuckConfig.performance.toggle(client);
							ctx.getSource().sendFeedback(Component.literal(
									"Duck Client Performance Mode: " + (DuckConfig.performance.isEnabled() ? "on" : "off")));
							return 1;
						}))
						.then(ClientCommands.literal("hit").executes(ctx -> {
							DuckConfig.showHitIndicator = !DuckConfig.showHitIndicator;
							DuckConfig.save();
							ctx.getSource().sendFeedback(Component.literal(
									"Duck Client Hit Indicator: " + (DuckConfig.showHitIndicator ? "on" : "off")));
							return 1;
						}))
						.then(ClientCommands.literal("edit").executes(ctx -> {
							ctx.getSource().getClient().execute(() ->
									ctx.getSource().getClient().setScreen(new com.duckclient.gui.DuckHudEditScreen(null)));
							return 1;
						}))
				)
		);

		DuckClient.LOGGER.info("Duck Client ready. ] toggles the HUD, O opens settings, /duckclient for commands.");
	}

	private void announce(Minecraft client, String message) {
		if (client.player != null) {
			client.player.sendSystemMessage(Component.literal("Duck Client " + message));
		}
	}
}
