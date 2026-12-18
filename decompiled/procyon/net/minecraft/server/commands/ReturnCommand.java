// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.execution.EntryAction;
import net.minecraft.commands.execution.tasks.BuildContexts;
import net.minecraft.commands.execution.tasks.FallthroughTask;
import java.util.List;
import net.minecraft.commands.execution.CustomModifierExecutor;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.commands.execution.ChainModifiers;
import com.mojang.brigadier.context.ContextChain;
import net.minecraft.commands.execution.CustomCommandExecutor;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.ExecutionCommandSource;
import com.mojang.brigadier.CommandDispatcher;

public class ReturnCommand
{
    public static <T extends ExecutionCommandSource<T>> void register(final CommandDispatcher<T> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<T>)LiteralArgumentBuilder.literal("return").requires((Predicate<Object>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(RequiredArgumentBuilder.argument("value", (ArgumentType<Object>)IntegerArgumentType.integer()).executes(new ReturnValueCustomExecutor<Object>())).then(LiteralArgumentBuilder.literal("fail").executes((Command<Object>)new ReturnFailCustomExecutor<Object>())).then(LiteralArgumentBuilder.literal("run").forward((CommandNode<Object>)dispatcher.getRoot(), (RedirectModifier<Object>)new ReturnFromCommandCustomModifier<Object>(), false)));
    }
    
    static class ReturnFailCustomExecutor<T extends ExecutionCommandSource<T>> implements CustomCommandExecutor.CommandAdapter<T>
    {
        @Override
        public void run(final T source, final ContextChain<T> contextChain, final ChainModifiers chainModifiers, final ExecutionControl<T> executionControl) {
            source.callback().onFailure();
            final Frame frame = executionControl.currentFrame();
            frame.returnFailure();
            frame.discard();
        }
    }
    
    static class ReturnFromCommandCustomModifier<T extends ExecutionCommandSource<T>> implements CustomModifierExecutor.ModifierAdapter<T>
    {
        @Override
        public void apply(final T originalSource, final List<T> sources, final ContextChain<T> contextChain, final ChainModifiers chainModifiers, final ExecutionControl<T> executionControl) {
            if (sources.isEmpty()) {
                if (chainModifiers.isReturn()) {
                    executionControl.queueNext(FallthroughTask.instance());
                }
            }
            else {
                executionControl.currentFrame().discard();
                final ContextChain<T> contextChain2 = contextChain.nextStage();
                final String input = contextChain2.getTopContext().getInput();
                executionControl.queueNext(new BuildContexts.Continuation<T>(input, contextChain2, chainModifiers.setReturn(), originalSource, sources));
            }
        }
    }
    
    static class ReturnValueCustomExecutor<T extends ExecutionCommandSource<T>> implements CustomCommandExecutor.CommandAdapter<T>
    {
        @Override
        public void run(final T source, final ContextChain<T> contextChain, final ChainModifiers chainModifiers, final ExecutionControl<T> executionControl) {
            final int integer = IntegerArgumentType.getInteger(contextChain.getTopContext(), "value");
            source.callback().onSuccess(integer);
            final Frame frame = executionControl.currentFrame();
            frame.returnSuccess(integer);
            frame.discard();
        }
    }
}
