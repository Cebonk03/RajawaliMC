/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.craftbukkit.event.CraftEventFactory;

public class GameRuleCommand {
    private static transient /* synthetic */ String eFbPIwKMTA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext commandBuildContext) {
        final LiteralArgumentBuilder literalArgumentBuilder = (LiteralArgumentBuilder)Commands.literal("gamerule").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
        new GameRules(commandBuildContext.enabledFeatures()).visitGameRuleTypes(new GameRuleTypeVisitor(){
            private static transient /* synthetic */ String dBWlmftgPc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public <T> void visit(GameRule<T> rule) {
                LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder1 = Commands.literal(rule.id());
                LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder2 = Commands.literal(rule.getIdentifier().toString());
                ((LiteralArgumentBuilder)literalArgumentBuilder.then(GameRuleCommand.buildRuleArguments(rule, literalArgumentBuilder1))).then(GameRuleCommand.buildRuleArguments(rule, literalArgumentBuilder2));
            }
        });
        dispatcher.register(literalArgumentBuilder);
    }

    static <T> LiteralArgumentBuilder<CommandSourceStack> buildRuleArguments(GameRule<T> rule, LiteralArgumentBuilder<CommandSourceStack> ruleLiteral) {
        return (LiteralArgumentBuilder)((LiteralArgumentBuilder)ruleLiteral.executes(context -> GameRuleCommand.queryRule((CommandSourceStack)context.getSource(), rule))).then(Commands.argument("value", rule.argument()).executes(context -> GameRuleCommand.setRule(context, rule)));
    }

    private static <T> int setRule(CommandContext<CommandSourceStack> context, GameRule<T> rule) {
        CommandSourceStack commandSourceStack = context.getSource();
        Object argument = CraftEventFactory.handleGameRuleSet(rule, context.getArgument("value", rule.valueClass()), commandSourceStack.getLevel(), context.getSource().getBukkitSender()).value();
        commandSourceStack.sendSuccess(() -> Component.translatable("commands.gamerule.set", rule.id(), rule.serialize(argument)), true);
        return rule.getCommandResult(argument);
    }

    private static <T> int queryRule(CommandSourceStack source, GameRule<T> rule) {
        Object object = source.getLevel().getGameRules().get(rule);
        source.sendSuccess(() -> Component.translatable("commands.gamerule.query", rule.id(), rule.serialize(object)), false);
        return rule.getCommandResult(object);
    }
}

