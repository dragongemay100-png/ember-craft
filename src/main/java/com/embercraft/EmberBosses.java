package com.embercraft;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

public final class EmberBosses {
    public enum Kind { BLACK, RED, YELLOW, GREEN, BLUE }

    public static final EntityType<EmberBoss> BLACK = register("black_boss");
    public static final EntityType<EmberBoss> RED = register("red_boss");
    public static final EntityType<EmberBoss> YELLOW = register("yellow_boss");
    public static final EntityType<EmberBoss> GREEN = register("green_boss");
    public static final EntityType<EmberBoss> BLUE = register("blue_boss");

    private EmberBosses() {}

    private static EntityType<EmberBoss> register(String name) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, EmberCraft.id(name));
        EntityType<EmberBoss> type = EntityType.Builder.<EmberBoss>of(EmberBoss::new, MobCategory.MONSTER)
                .sized(0.6F, 1.95F)
                .clientTrackingRange(10)
                .build(key);
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, type);
    }

    public static void initialize() {
        AttributeSupplier.Builder attributes = Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 260.0)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ARMOR, 8.0);
        FabricDefaultAttributeRegistry.register(BLACK, attributes);
        FabricDefaultAttributeRegistry.register(RED, Zombie.createAttributes().add(Attributes.MAX_HEALTH, 240.0).add(Attributes.ATTACK_DAMAGE, 11.0).add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.ARMOR, 6.0));
        FabricDefaultAttributeRegistry.register(YELLOW, Zombie.createAttributes().add(Attributes.MAX_HEALTH, 220.0).add(Attributes.ATTACK_DAMAGE, 16.0).add(Attributes.MOVEMENT_SPEED, 0.29).add(Attributes.ARMOR, 5.0));
        FabricDefaultAttributeRegistry.register(GREEN, Zombie.createAttributes().add(Attributes.MAX_HEALTH, 300.0).add(Attributes.ATTACK_DAMAGE, 12.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ARMOR, 10.0));
        FabricDefaultAttributeRegistry.register(BLUE, Zombie.createAttributes().add(Attributes.MAX_HEALTH, 200.0).add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.MOVEMENT_SPEED, 0.36).add(Attributes.ARMOR, 4.0));
    }

    public static EntityType<EmberBoss> type(Kind kind) {
        return switch (kind) {
            case BLACK -> BLACK;
            case RED -> RED;
            case YELLOW -> YELLOW;
            case GREEN -> GREEN;
            case BLUE -> BLUE;
        };
    }

    public static Kind kindOf(EntityType<?> type) {
        if (type == BLACK) return Kind.BLACK;
        if (type == RED) return Kind.RED;
        if (type == YELLOW) return Kind.YELLOW;
        if (type == GREEN) return Kind.GREEN;
        return Kind.BLUE;
    }
}
