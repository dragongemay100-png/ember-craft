package com.embercraft;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;

public class EmberBoss extends Zombie {
    private boolean emberAbilityUsed = false;

    public EmberBoss(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setCanPickUpLoot(false);
    }

    @Override
    public boolean isSunSensitive() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || emberAbilityUsed || !isAlive()) return;
        if (getHealth() <= getMaxHealth() * 0.5F) {
            emberAbilityUsed = true;
            activateStonePower();
        }
    }

    private void activateStonePower() {
        EmberBosses.Kind kind = EmberBosses.kindOf(getType());
        switch (kind) {
            case BLACK -> addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 20 * 15, 2));
            case RED -> addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 12, 2));
            case YELLOW -> addEffect(new MobEffectInstance(MobEffects.STRENGTH, 20 * 12, 2));
            case GREEN -> {
                addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 20 * 18, 3));
                addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 8, 1));
            }
            case BLUE -> {
                addEffect(new MobEffectInstance(MobEffects.SPEED, 20 * 15, 3));
                addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 20 * 15, 1));
            }
        }
        if (getCustomName() != null) {
            setCustomName(Component.literal(getCustomName().getString() + " §c✦"));
        }
    }

    @Override
    public void die(DamageSource source) {
        if (level() instanceof ServerLevel serverLevel && !isRemoved()) {
            boolean anotherBossAlive = false;
            for (EmberBosses.Kind kind : EmberBosses.Kind.values()) {
                EntityType<EmberBoss> type = EmberBosses.type(kind);
                if (!serverLevel.getEntities(type, boss -> boss != this && boss.isAlive()).isEmpty()) {
                    anotherBossAlive = true;
                    break;
                }
            }
            if (!anotherBossAlive) {
                serverLevel.getGameRules().set(GameRules.KEEP_INVENTORY, false, serverLevel.getServer());
                serverLevel.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§eKeep Inventory disabled: the Ember Boss fight has ended."), false);
            }
            ServerPlayer killer = null;
            if (source.getEntity() instanceof ServerPlayer player) killer = player;
            else if (source.getDirectEntity() instanceof ServerPlayer player) killer = player;
            if (killer != null) {
                Item reward = rewardItem();
                ItemStack stack = new ItemStack(reward);
                if (!killer.getInventory().add(stack)) {
                    killer.drop(stack, false);
                }
                killer.sendSystemMessage(Component.literal("§6You received the matching Ember Stone!"));
            } else {
                spawnAtLocation(serverLevel, rewardItem());
            }
        }
        super.die(source);
    }

    private Item rewardItem() {
        return switch (EmberBosses.kindOf(getType())) {
            case BLACK -> EmberStones.BLACK_STONE;
            case RED -> EmberStones.RED_STONE;
            case YELLOW -> EmberStones.YELLOW_STONE;
            case GREEN -> EmberStones.GREEN_STONE;
            case BLUE -> EmberStones.BLUE_STONE;
        };
    }
}
