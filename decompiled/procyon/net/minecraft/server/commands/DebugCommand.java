// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import org.apache.commons.io.IOUtils;
import org.bukkit.command.CommandSender;
import net.minecraft.resources.Identifier;
import java.util.Iterator;
import java.nio.file.Path;
import java.util.Collection;
import java.io.UncheckedIOException;
import java.io.IOException;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.commands.execution.tasks.CallFunction;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.execution.TraceCallbacks;
import java.io.Writer;
import java.io.PrintWriter;
import java.nio.file.OpenOption;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import net.minecraft.util.Util;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.commands.execution.ChainModifiers;
import com.mojang.brigadier.context.ContextChain;
import net.minecraft.commands.execution.CustomCommandExecutor;
import com.mojang.brigadier.Message;
import com.mojang.logging.LogUtils;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.util.profiling.ProfileResults;
import java.util.Locale;
import net.minecraft.util.TimeUtil;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.item.FunctionArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import org.slf4j.Logger;

public class DebugCommand
{
    static final Logger LOGGER;
    private static final SimpleCommandExceptionType ERROR_NOT_RUNNING;
    private static final SimpleCommandExceptionType ERROR_ALREADY_RUNNING;
    static final SimpleCommandExceptionType NO_RECURSIVE_TRACES;
    static final SimpleCommandExceptionType NO_RETURN_RUN;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("debug").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_ADMINS)).then(Commands.literal("start").executes(context -> start(context.getSource()))).then(Commands.literal("stop").executes(context -> stop(context.getSource()))).then(Commands.literal("function").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_ADMINS)).then(Commands.argument("name", (ArgumentType<Object>)FunctionArgument.functions()).suggests(FunctionCommand.SUGGEST_FUNCTION).executes(new TraceCustomExecutor()))));
    }
    
    private static int start(final CommandSourceStack source) throws CommandSyntaxException {
        final MinecraftServer server = source.getServer();
        if (server.isTimeProfilerRunning()) {
            throw DebugCommand.ERROR_ALREADY_RUNNING.create();
        }
        server.startTimeProfiler();
        source.sendSuccess(() -> Component.translatable("commands.debug.started"), true);
        return 0;
    }
    
    private static int stop(final CommandSourceStack source) throws CommandSyntaxException {
        final MinecraftServer server = source.getServer();
        if (!server.isTimeProfilerRunning()) {
            throw DebugCommand.ERROR_NOT_RUNNING.create();
        }
        final ProfileResults profileResults = server.stopTimeProfiler();
        final double d = profileResults.getNanoDuration() / (double)TimeUtil.NANOSECONDS_PER_SECOND;
        final double d2 = profileResults.getTickDuration() / d;
        source.sendSuccess(() -> Component.translatable("commands.debug.stopped", String.format(Locale.ROOT, "%.2f", d), profileResults.getTickDuration(), String.format(Locale.ROOT, "%.2f", d1)), true);
        return (int)d2;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ERROR_NOT_RUNNING = new SimpleCommandExceptionType(Component.translatable("commands.debug.notRunning"));
        ERROR_ALREADY_RUNNING = new SimpleCommandExceptionType(Component.translatable("commands.debug.alreadyRunning"));
        NO_RECURSIVE_TRACES = new SimpleCommandExceptionType(Component.translatable("commands.debug.function.noRecursion"));
        NO_RETURN_RUN = new SimpleCommandExceptionType(Component.translatable("commands.debug.function.noReturnRun"));
    }
    
    static class TraceCustomExecutor extends CustomCommandExecutor.WithErrorHandling<CommandSourceStack> implements CustomCommandExecutor.CommandAdapter<CommandSourceStack>
    {
        public void runGuarded(final CommandSourceStack source, final ContextChain<CommandSourceStack> contextChain, final ChainModifiers chainModifiers, final ExecutionControl<CommandSourceStack> executionControl) throws CommandSyntaxException {
            if (chainModifiers.isReturn()) {
                throw DebugCommand.NO_RETURN_RUN.create();
            }
            if (executionControl.tracer() != null) {
                throw DebugCommand.NO_RECURSIVE_TRACES.create();
            }
            final CommandContext<CommandSourceStack> topContext = contextChain.getTopContext();
            final Collection<CommandFunction<CommandSourceStack>> functions = FunctionArgument.getFunctions(topContext, "name");
            final MinecraftServer server = source.getServer();
            final String string = "debug-trace-" + Util.getFilenameFormattedDateTime() + ".txt";
            final CommandDispatcher<CommandSourceStack> dispatcher = source.getServer().getFunctions().getDispatcher();
            int i = 0;
            try {
                final Path file = server.getFile("debug");
                Files.createDirectories(file, (FileAttribute<?>[])new FileAttribute[0]);
                final PrintWriter printWriter = new PrintWriter(Files.newBufferedWriter(file.resolve(string), StandardCharsets.UTF_8, new OpenOption[0]));
                final Tracer tracer = new Tracer(printWriter);
                executionControl.tracer(tracer);
                for (final CommandFunction<CommandSourceStack> commandFunction : functions) {
                    try {
                        final CommandSourceStack commandSourceStack = source.withSource(tracer).withMaximumPermission(LevelBasedPermissionSet.GAMEMASTER);
                        final InstantiatedFunction<CommandSourceStack> instantiatedFunction = commandFunction.instantiate(null, dispatcher);
                        executionControl.queueNext(new CallFunction<CommandSourceStack>(this, instantiatedFunction, CommandResultCallback.EMPTY, false) {
                            @Override
                            public void execute(final CommandSourceStack source1, final ExecutionContext<CommandSourceStack> executionContext, final Frame frame) {
                                printWriter.println(commandFunction.id());
                                super.execute(source1, executionContext, frame);
                            }
                        }.bind(commandSourceStack));
                        i += instantiatedFunction.entries().size();
                    }
                    catch (final FunctionInstantiationException var18) {
                        source.sendFailure(var18.messageComponent());
                    }
                }
            }
            catch (final IOException | UncheckedIOException var19) {
                DebugCommand.LOGGER.warn("Tracing failed", var19);
                source.sendFailure(Component.translatable("commands.debug.function.traceFailed"));
            }
            final int i2 = i;
            executionControl.queueNext((executionContext, frame) -> {
                if (functions.size() == 1) {
                    source.sendSuccess(() -> Component.translatable("commands.debug.function.success.single", i1, Component.translationArg(functions.iterator().next().id()), string), true);
                }
                else {
                    source.sendSuccess(() -> Component.translatable("commands.debug.function.success.multiple", i1, functions.size(), string), true);
                }
            });
        }
    }
    
    static class Tracer implements CommandSource, TraceCallbacks
    {
        public static final int INDENT_OFFSET = 1;
        private final PrintWriter output;
        private int lastIndent;
        private boolean waitingForResult;
        
        Tracer(final PrintWriter output) {
            this.output = output;
        }
        
        private void indentAndSave(final int indent) {
            this.printIndent(indent);
            this.lastIndent = indent;
        }
        
        private void printIndent(final int indent) {
            for (int i = 0; i < indent + 1; ++i) {
                this.output.write("    ");
            }
        }
        
        private void newLine() {
            if (this.waitingForResult) {
                this.output.println();
                this.waitingForResult = false;
            }
        }
        
        @Override
        public void onCommand(final int depth, final String command) {
            this.newLine();
            this.indentAndSave(depth);
            this.output.print("[C] ");
            this.output.print(command);
            this.waitingForResult = true;
        }
        
        @Override
        public void onReturn(final int depth, final String command, final int returnValue) {
            if (this.waitingForResult) {
                this.output.print(" -> ");
                this.output.println(returnValue);
                this.waitingForResult = false;
            }
            else {
                this.indentAndSave(depth);
                this.output.print("[R = ");
                this.output.print(returnValue);
                this.output.print("] ");
                this.output.println(command);
            }
        }
        
        @Override
        public void onCall(final int depth, final Identifier function, final int commands) {
            this.newLine();
            this.indentAndSave(depth);
            this.output.print("[F] ");
            this.output.print(function);
            this.output.print(" size=");
            this.output.println(commands);
        }
        
        @Override
        public void onError(final String errorMessage) {
            this.newLine();
            this.indentAndSave(this.lastIndent + 1);
            this.output.print("[E] ");
            this.output.print(errorMessage);
        }
        
        @Override
        public void sendSystemMessage(final Component message) {
            this.newLine();
            this.printIndent(this.lastIndent + 1);
            this.output.print("[M] ");
            this.output.println(message.getString());
        }
        
        @Override
        public boolean acceptsSuccess() {
            return true;
        }
        
        @Override
        public boolean acceptsFailure() {
            return true;
        }
        
        @Override
        public boolean shouldInformAdmins() {
            return false;
        }
        
        @Override
        public boolean alwaysAccepts() {
            return true;
        }
        
        @Override
        public CommandSender getBukkitSender(final CommandSourceStack wrapper) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public void close() {
            IOUtils.closeQuietly(this.output);
        }
    }
}
