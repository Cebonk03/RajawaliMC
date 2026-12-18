// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class SaveAllCommand
{
    private static final SimpleCommandExceptionType ERROR_FAILED;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("save-all").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_OWNERS)).executes(commandContext -> saveAll(commandContext.getSource(), false)).then(Commands.literal("flush").executes(context -> saveAll(context.getSource(), true))));
    }
    
    private static int saveAll(final CommandSourceStack source, final boolean flush) throws CommandSyntaxException {
        source.sendSuccess(() -> Component.translatable("commands.save.saving"), false);
        final MinecraftServer server = source.getServer();
        final boolean flag = server.saveEverything(true, flush, true);
        if (!flag) {
            throw SaveAllCommand.ERROR_FAILED.create();
        }
        source.sendSuccess(() -> Component.translatable("commands.save.success"), true);
        return 1;
    }
    
    static {
        ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.save.failed"));
    }
}
