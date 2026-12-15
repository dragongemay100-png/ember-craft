package com.embercraft;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public final class EmberStones {
    public static final Item EMBER_CORE = register("ember_core");
    public static final Item BLACK_STONE = register("black_stone");
    public static final Item RED_STONE = register("red_stone");
    public static final Item YELLOW_STONE = register("yellow_stone");
    public static final Item GREEN_STONE = register("green_stone");
    public static final Item BLUE_STONE = register("blue_stone");

    private EmberStones() {}

    private static Item register(String name) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, EmberCraft.id(name));
        Item item = new Item(new Item.Properties()
                .setId(key)
                .stacksTo(1)
                .rarity(Rarity.EPIC));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(tab -> {
            tab.accept(EMBER_CORE);
            tab.accept(BLACK_STONE);
            tab.accept(RED_STONE);
            tab.accept(YELLOW_STONE);
            tab.accept(GREEN_STONE);
            tab.accept(BLUE_STONE);
        });
    }
}
