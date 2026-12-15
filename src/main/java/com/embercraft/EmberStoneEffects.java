package com.embercraft;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class EmberStoneEffects {
    private EmberStoneEffects() {}

    public static void initialize() {
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (Player player : world.players()) {
                if (has(player, EmberStones.BLACK_STONE)) {
                    player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 45, 2, true, false, true));
                }
                if (has(player, EmberStones.RED_STONE)) {
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 45, 1, true, false, true));
                }
                if (has(player, EmberStones.YELLOW_STONE)) {
                    player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 45, 2, true, false, true));
                }
                if (has(player, EmberStones.BLUE_STONE)) {
                    player.addEffect(new MobEffectInstance(MobEffects.SPEED, 45, 2, true, false, true));
                }
                if (has(player, EmberStones.GREEN_STONE)) {
                    player.getFoodData().setFoodLevel(20);
                    player.getFoodData().setSaturation(20.0F);
                }
            }
        });
    }

    private static boolean has(Player player, Item item) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(item)) return true;
        }
        return false;
    }
}
