package com.embercraft.client;

import com.embercraft.EmberBosses;
import com.embercraft.EmberCraft;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;

public final class EmberCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRenderers.register(EmberBosses.BLACK, context -> new EmberBossRenderer(context, EmberCraft.id("textures/entity/boss/black_boss.png")));
        EntityRenderers.register(EmberBosses.RED, context -> new EmberBossRenderer(context, EmberCraft.id("textures/entity/boss/red_boss.png")));
        EntityRenderers.register(EmberBosses.YELLOW, context -> new EmberBossRenderer(context, EmberCraft.id("textures/entity/boss/yellow_boss.png")));
        EntityRenderers.register(EmberBosses.GREEN, context -> new EmberBossRenderer(context, EmberCraft.id("textures/entity/boss/green_boss.png")));
        EntityRenderers.register(EmberBosses.BLUE, context -> new EmberBossRenderer(context, EmberCraft.id("textures/entity/boss/blue_boss.png")));
    }
}
