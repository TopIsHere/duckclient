package com.duckclient;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entrypoint. Duck Client is client-only (see fabric.mod.json,
 * "environment": "client"), so this just logs that we've loaded. If you
 * ever add server-side logic, it goes here.
 */
public class DuckClient implements ModInitializer {
	public static final String MOD_ID = "duckclient";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Duck Client loaded. Quack.");
	}
}
