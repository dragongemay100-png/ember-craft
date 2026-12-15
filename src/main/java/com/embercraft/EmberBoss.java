package com.embercraft;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class EmberBoss extends Zombie {
    private boolean emberAbilityUsed = false;
    private final ServerBossEvent bossBar;
    private final Map<UUID, ServerPlayer> bossBarPlayers = new HashMap<>();

    public EmberBoss(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setCanPickUpLoot(false);

        EmberBosses.Kind kind = EmberBosses.kindOf(type);
        this.bossBar = new ServerBossEvent(
                UUID.randomUUID(),
                Component.literal(kind.name() + " EMBER BOSS"),
                bossBarColor(kind),
                BossEvent.BossBarOverlay.PROGRESS
        );
    }

    private static BossEvent.BossBarColor bossBarColor(EmberBosses.Kind kind) {
        return switch (kind) {
            case BLACK -> BossEvent.BossBarColor.PURPLE;
            case RED -> BossEvent.BossBarColor.RED;
            case YELLOW -> BossEvent.BossBarColor.YELLOW;
            case GREEN -> BossEvent.BossBarColor.GREEN;
            case BLUE -> BossEvent.BossBarColor.BLUE;
        };
    }

    @Override
    public boolean isSunSensitive() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || !isAlive()) return;

        updateBossBar();

        if (!emberAbilityUsed && getHealth() <= getMaxHealth() * 0.5F) {
            emberAbilityUsed = true;
            activateStonePower();
        }
    }

    private void updateBossBar() {
        if (!(level() instanceof ServerLevel serverLevel)) return;

        bossBar.setProgress(Math.max(0.0F, Math.min(1.0F, getHealth() / getMaxHealth())));
        String bossName = getCustomName() == null
                ? EmberBosses.kindOf(getType()).name() + " EMBER BOSS"
                : getCustomName().getString();
        bossBar.setName(Component.literal(
                bossName + " §c♥ §f" + formatHearts(getHealth())
                        + " §7/ §f" + formatHearts(getMaxHealth())
        ));

        Set<UUID> nearbyPlayers = new HashSet<>();
        for (ServerPlayer player : serverLevel.players()) {
            if (player.isAlive() && player.distanceToSqr(this) <= 64.0D * 64.0D) {
                nearbyPlayers.add(player.getUUID());
                if (!bossBarPlayers.containsKey(player.getUUID())) {
                    bossBar.addPlayer(player);
                    bossBarPlayers.put(player.getUUID(), player);
                }
            }
        }

        Iterator<Map.Entry<UUID, ServerPlayer>> iterator = bossBarPlayers.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, ServerPlayer> entry = iterator.next();
            if (!nearbyPlayers.contains(entry.getKey())) {
                bossBar.removePlayer(entry.getValue());
                iterator.remove();
            }
        }
    }

    private static String formatHearts(float health) {
        int halfHearts = Math.max(0, Math.round(health * 2.0F));
        if (halfHearts % 2 == 0) return Integer.toString(halfHearts / 2);
        return (halfHearts / 2) + ".5";
    }

    @Override
    public void remove(RemovalReason reason) {
        bossBar.setVisible(false);
        bossBarPlayers.clear();
        super.remove(reason);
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
        bossBar.setVisible(false);
        if (level() instanceof ServerLevel serverLevel && !isRemoved()) {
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
            if (!EmberBosses.hasOtherActiveBoss(serverLevel.getServer(), this)) {
                EmberBosses.endEvent(serverLevel.getServer());
                serverLevel.getServer().getPlayerList().broadcastSystemMessage(
                        Component.literal("§eThe Ember Boss event has ended. Keep Inventory has been restored."),
                        false
                );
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
