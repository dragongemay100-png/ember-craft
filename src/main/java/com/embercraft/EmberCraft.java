package com.embercraft;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class EmberCraft implements ModInitializer {
    public static final String MOD_ID = "embercraft";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        EmberStones.initialize();
        EmberStoneEffects.initialize();
        EmberBosses.initialize();
        EmberBossCommands.initialize();
        LOGGER.info("Ember Craft initialized with five Ember bosses.");
    }
}
