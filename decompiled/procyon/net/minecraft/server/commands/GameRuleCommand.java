// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.Component;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.world.level.gamerules.GameRules;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class GameRuleCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext commandBuildContext) {
        final LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = Commands.literal("gamerule").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
        new GameRules(commandBuildContext.enabledFeatures()).visitGameRuleTypes(new GameRuleTypeVisitor() {
            @Override
            public <T> void visit(final GameRule<T> rule) {
                final LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder1 = Commands.literal(rule.id());
                final LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder2 = Commands.literal(rule.getIdentifier().toString());
                literalArgumentBuilder.then(GameRuleCommand.buildRuleArguments(rule, literalArgumentBuilder1)).then(GameRuleCommand.buildRuleArguments(rule, literalArgumentBuilder2));
            }
        });
        dispatcher.register(literalArgumentBuilder);
    }
    
    static <T> LiteralArgumentBuilder<CommandSourceStack> buildRuleArguments(final GameRule<T> rule, final LiteralArgumentBuilder<CommandSourceStack> ruleLiteral) {
        return (LiteralArgumentBuilder)ruleLiteral.executes(context -> queryRule(context.getSource(), (GameRule<Object>)rule)).then(Commands.argument("value", rule.argument()).executes(context -> setRule(context, (GameRule<Object>)rule)));
    }
    
    private static <T> int setRule(final CommandContext<CommandSourceStack> context, final GameRule<T> rule) {
        final CommandSourceStack commandSourceStack = context.getSource();
        final T argument = CraftEventFactory.handleGameRuleSet(rule, (T)context.getArgument("value", (Class<T>)rule.valueClass()), commandSourceStack.getLevel(), context.getSource().getBukkitSender()).value();
        commandSourceStack.sendSuccess(() -> Component.translatable("commands.gamerule.set", rule.id(), rule.serialize(argument)), true);
        return rule.getCommandResult(argument);
    }
    
    private static <T> int queryRule(final CommandSourceStack source, final GameRule<T> rule) {
        final T object = source.getLevel().getGameRules().get(rule);
        source.sendSuccess(() -> Component.translatable("commands.gamerule.query", rule.id(), rule.serialize(object)), false);
        return rule.getCommandResult(object);
    }
}
