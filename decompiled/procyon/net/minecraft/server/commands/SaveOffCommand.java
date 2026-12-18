// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.network.chat.Component;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class SaveOffCommand
{
    private static final SimpleCommandExceptionType ERROR_ALREADY_OFF;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("save-off").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_OWNERS)).executes(commandContext -> {
            final CommandSourceStack commandSourceStack = commandContext.getSource();
            final boolean flag = commandSourceStack.getServer().setAutoSave(false);
            if (!flag) {
                throw SaveOffCommand.ERROR_ALREADY_OFF.create();
            }
            else {
                commandSourceStack.sendSuccess(() -> Component.translatable("commands.save.disabled"), true);
                return 1;
            }
        }));
    }
    
    static {
        ERROR_ALREADY_OFF = new SimpleCommandExceptionType(Component.translatable("commands.save.alreadyOff"));
    }
}
