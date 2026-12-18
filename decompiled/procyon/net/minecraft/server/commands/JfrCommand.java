// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.network.chat.Style;
import java.nio.file.Path;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import java.nio.file.Paths;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.Component;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.util.profiling.jfr.Environment;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class JfrCommand
{
    private static final SimpleCommandExceptionType START_FAILED;
    private static final DynamicCommandExceptionType DUMP_FAILED;
    
    private JfrCommand() {
    }
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("jfr").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_OWNERS)).then(Commands.literal("start").executes(commandContext -> startJfr(commandContext.getSource()))).then(Commands.literal("stop").executes(context -> stopJfr(context.getSource()))));
    }
    
    private static int startJfr(final CommandSourceStack source) throws CommandSyntaxException {
        final Environment environment = Environment.from(source.getServer());
        if (!JvmProfiler.INSTANCE.start(environment)) {
            throw JfrCommand.START_FAILED.create();
        }
        source.sendSuccess(() -> Component.translatable("commands.jfr.started"), false);
        return 1;
    }
    
    private static int stopJfr(final CommandSourceStack source) throws CommandSyntaxException {
        try {
            final Path path = Paths.get(".", new String[0]).relativize(JvmProfiler.INSTANCE.stop().normalize());
            final Path path2 = (source.getServer().isPublished() && !SharedConstants.IS_RUNNING_IN_IDE) ? path : path.toAbsolutePath();
            final Component component = Component.literal(path.toString()).withStyle(ChatFormatting.UNDERLINE).withStyle(style -> style.withClickEvent(new ClickEvent.CopyToClipboard(path1.toString())).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.copy.click"))));
            source.sendSuccess(() -> Component.translatable("commands.jfr.stopped", component), false);
            return 1;
        }
        catch (final Throwable var4) {
            throw JfrCommand.DUMP_FAILED.create(var4.getMessage());
        }
    }
    
    static {
        START_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.jfr.start.failed"));
        DUMP_FAILED = new DynamicCommandExceptionType(message -> Component.translatableEscape("commands.jfr.dump.failed", message));
    }
}
