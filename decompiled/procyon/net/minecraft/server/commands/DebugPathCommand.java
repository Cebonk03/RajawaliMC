// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.BlockPos;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class DebugPathCommand
{
    private static final SimpleCommandExceptionType ERROR_NOT_MOB;
    private static final SimpleCommandExceptionType ERROR_NO_PATH;
    private static final SimpleCommandExceptionType ERROR_NOT_COMPLETE;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("debugpath").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("to", (ArgumentType<Object>)BlockPosArgument.blockPos()).executes(commandContext -> fillBlocks(commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "to")))));
    }
    
    private static int fillBlocks(final CommandSourceStack source, final BlockPos pos) throws CommandSyntaxException {
        final Entity entity = source.getEntity();
        if (!(entity instanceof Mob)) {
            throw DebugPathCommand.ERROR_NOT_MOB.create();
        }
        final Mob mob = (Mob)entity;
        final PathNavigation pathNavigation = new GroundPathNavigation(mob, source.getLevel());
        final Path path = pathNavigation.createPath(pos, 0);
        if (path == null) {
            throw DebugPathCommand.ERROR_NO_PATH.create();
        }
        if (!path.canReach()) {
            throw DebugPathCommand.ERROR_NOT_COMPLETE.create();
        }
        source.sendSuccess(() -> Component.literal("Made path"), true);
        return 1;
    }
    
    static {
        ERROR_NOT_MOB = new SimpleCommandExceptionType(Component.literal("Source is not a mob"));
        ERROR_NO_PATH = new SimpleCommandExceptionType(Component.literal("Path not found"));
        ERROR_NOT_COMPLETE = new SimpleCommandExceptionType(Component.literal("Target not reached"));
    }
}
