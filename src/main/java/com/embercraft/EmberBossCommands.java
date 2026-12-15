package com.embercraft;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.gamerules.GameRules;

public final class EmberBossCommands {
    private EmberBossCommands() {}

    public static void initialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("emberboss")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("stop")
                                .executes(context -> {
                                    var server = context.getSource().getServer();
                                    int removed = 0;
                                    for (ServerLevel level : server.getAllLevels()) {
                                        for (EmberBosses.Kind kind : EmberBosses.Kind.values()) {
                                            EntityType<EmberBoss> type = EmberBosses.type(kind);
                                            var bosses = level.getEntities(type, boss -> true);
                                            for (EmberBoss boss : bosses) {
                                                boss.discard();
                                                removed++;
                                            }
                                        }
                                    }
                                    EmberBosses.endEvent(server);
                                    final int count = removed;
                                    context.getSource().sendSuccess(
                                            () -> Component.literal("Stopped " + count + " Ember Boss(es). Previous Keep Inventory setting restored."),
                                            true
                                    );
                                    return count;
                                }))
                        .then(Commands.literal("summon")
                                .then(Commands.argument("color", StringArgumentType.word())
                                        .suggests((context, builder) -> {
                                            builder.suggest("black");
                                            builder.suggest("red");
                                            builder.suggest("yellow");
                                            builder.suggest("green");
                                            builder.suggest("blue");
                                            return builder.buildFuture();
                                        })
                                        .executes(context -> {
                                            String color = StringArgumentType.getString(context, "color").toLowerCase();
                                            EmberBosses.Kind kind;
                                            try {
                                                kind = EmberBosses.Kind.valueOf(color.toUpperCase());
                                            } catch (IllegalArgumentException exception) {
                                                context.getSource().sendFailure(Component.literal("Color must be: black, red, yellow, green, blue"));
                                                return 0;
                                            }
                                            ServerLevel level = context.getSource().getLevel();
                                            EntityType<EmberBoss> type = EmberBosses.type(kind);
                                            EmberBoss boss = new EmberBoss(type, level);
                                            var pos = context.getSource().getPosition();
                                            boss.setPos(pos.x, pos.y, pos.z);
                                            boss.setYRot(context.getSource().getRotation().y);
                                            boss.setXRot(0.0F);
                                            boss.setCustomName(Component.literal("§l§6" + kind.name() + " EMBER BOSS"));
                                            boss.setCustomNameVisible(true);
                                            if (!level.addFreshEntity(boss)) {
                                                context.getSource().sendFailure(Component.literal("Could not spawn the Ember Boss."));
                                                return 0;
                                            }
                                            EmberBosses.beginEvent(level);
                                            context.getSource().sendSuccess(() -> Component.literal("Spawned the " + kind.name().toLowerCase() + " Ember Boss."), true);
                                            return 1;
                                        })))));
    }
}
