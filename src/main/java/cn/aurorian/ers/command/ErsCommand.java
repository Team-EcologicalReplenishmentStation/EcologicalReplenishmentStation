package cn.aurorian.ers.command;

import cn.aurorian.ers.entity.AttackType;
import cn.aurorian.ers.entity.ErsTamable;
import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.init.ErsAttachments;
import cn.aurorian.ers.quest.CreatureQuest;
import cn.aurorian.ers.quest.CreatureQuests;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.VariantHolder;

public class ErsCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var root = dispatcher.register(Commands.literal("ers")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("refresh_quests")
                        .executes(context -> refreshQuests(context.getSource(),
                                List.of(context.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> refreshQuests(context.getSource(),
                                        EntityArgument.getPlayers(context, "targets")))))
                .then(Commands.literal("taming_level")
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(context -> tamingLevel(context, false))
                                .then(Commands.argument("level", IntegerArgumentType.integer(0))
                                        .executes(context -> tamingLevel(context, true)))))
                .then(Commands.literal("age")
                        .then(Commands.argument("target", EntityArgument.entity())
                                .then(Commands.argument("days", IntegerArgumentType.integer(0))
                                        .executes(context -> setAge(
                                                context,
                                                EntityArgument.getEntity(context, "target"),
                                                IntegerArgumentType.getInteger(context, "days"))))))
                .then(Commands.literal("elite")
                        .then(Commands.argument("target", EntityArgument.entity())
                                .executes(context -> setElite(context, EntityArgument.getEntity(context, "target")))))
                .then(Commands.literal("tame")
                        .then(Commands.argument("target", EntityArgument.entity())
                                .executes(context -> setTame(context, EntityArgument.getEntity(context, "target")))))
                .then(Commands.literal("variant")
                        .then(Commands.literal("set")
                                .then(Commands.argument("target", EntityArgument.entity())
                                        .then(Commands.argument("id", IntegerArgumentType.integer(0))
                                                .executes(context -> setVariant(
                                                        context,
                                                        EntityArgument.getEntity(context, "target"),
                                                        IntegerArgumentType.getInteger(context, "id"))))))
                        .then(Commands.literal("get")
                                .then(Commands.argument("target", EntityArgument.entity())
                                        .executes(context ->
                                                getVariant(context, EntityArgument.getEntity(context, "target"))))))
                .then(Commands.literal("debug")
                        .then(Commands.argument("target", EntityArgument.entity())
                                .then(Commands.argument("state", StringArgumentType.string())
                                        .executes(context -> executeAttack(
                                                context, EntityArgument.getEntity(context, "target")))))));
    }

    private static int refreshQuests(CommandSourceStack source, Collection<ServerPlayer> targets) {
        int refreshed = targets.stream().mapToInt(CreatureQuests::refreshAll).sum();
        int protectedRows = targets.size() * CreatureQuest.ROWS - refreshed;
        source.sendSuccess(() -> Component.translatable("commands.ers.refresh_quests", refreshed, protectedRows), true);
        return targets.size();
    }

    private static int tamingLevel(CommandContext<CommandSourceStack> context, boolean set)
            throws CommandSyntaxException {
        var player = EntityArgument.getPlayer(context, "target");
        if (set) ErsAttachments.setTamingLevel(player, IntegerArgumentType.getInteger(context, "level"));
        int level = player.getData(ErsAttachments.TAMING_LEVEL);
        context.getSource().sendSuccess(
                () -> Component.translatable("commands.ers.taming_level", player.getName(), level), set);
        return level;
    }

    private static int executeAttack(CommandContext<CommandSourceStack> context, Entity target) {
        if (target instanceof ErsTamable<?> vehicle) {
            String state = StringArgumentType.getString(context, "state");
            AttackType type = AttackType.fromAnimName(state);
            vehicle.startAttack(type);
            return 1;
        }
        return 0;
    }

    private static int setElite(CommandContext<CommandSourceStack> context, Entity target) {
        if (target instanceof ErsTamableVehicle<?> vehicle) {
            vehicle.setCanBeElite(true);
            if (vehicle.getAgeInDays() >= 38) {
                vehicle.setElite(true);
            }
            vehicle.updateAgeFromServer();
            context.getSource()
                    .sendSuccess(() -> Component.translatable("commands.ers.elite.success", target.getName()), true);
            return 1;
        } else {
            context.getSource().sendFailure(Component.translatable("commands.ers.elite.failed", target.getName()));
            return 0;
        }
    }

    private static int setTame(CommandContext<CommandSourceStack> context, Entity target)
            throws CommandSyntaxException {
        if (context.getSource().isPlayer() && target instanceof TamableAnimal tamable) {
            tamable.tame(context.getSource().getPlayerOrException());
            return 1;
        }
        return 0;
    }

    private static int setVariant(CommandContext<CommandSourceStack> context, Entity target, int variant) {
        if (context.getSource().isPlayer()
                && target instanceof ErsTamableVehicle<?> tamable
                && target instanceof VariantHolder<?>) {
            tamable.setVariantId(variant);
            return 1;
        }
        return 0;
    }

    private static int getVariant(CommandContext<CommandSourceStack> context, Entity target) {
        if (context.getSource().isPlayer()
                && target instanceof ErsTamableVehicle<?> tamable
                && target instanceof VariantHolder<?>) {
            int variant = tamable.getVariantId();
            context.getSource().sendSuccess(() -> Component.literal("Variant ID: " + variant), true);
            return 1;
        }
        return 0;
    }

    private static int setAge(CommandContext<CommandSourceStack> context, Entity target, int days) {
        if (target instanceof ErsTamable<?> ersTamable) {
            ersTamable.setAgeInDays(days);
            if (ersTamable instanceof ErsTamableVehicle<?> vehicle)
                if (days < 38) {
                    vehicle.setElite(false);
                    if (days < 20) {
                        vehicle.setMature(false);
                    }
                }
            ersTamable.updateAgeFromServer();
            context.getSource()
                    .sendSuccess(
                            () -> Component.translatable("commands.ers.age.success", target.getName(), days), true);
            return 1;
        } else {
            context.getSource().sendFailure(Component.translatable("commands.ers.age.failed", target.getName()));
            return 0;
        }
    }
}
