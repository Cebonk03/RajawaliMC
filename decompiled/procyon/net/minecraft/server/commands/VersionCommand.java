// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.WorldVersion;
import net.minecraft.server.packs.PackType;
import net.minecraft.SharedConstants;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.network.chat.Component;

public class VersionCommand
{
    private static final Component HEADER;
    private static final Component STABLE;
    private static final Component UNSTABLE;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final boolean isDedicatedServer) {
        dispatcher.register(Commands.literal("version").requires((Predicate<CommandSourceStack>)Commands.hasPermission(isDedicatedServer ? Commands.LEVEL_GAMEMASTERS : Commands.LEVEL_ALL)).executes(commandContext -> {
            final CommandSourceStack commandSourceStack = commandContext.getSource();
            commandSourceStack.sendSystemMessage(VersionCommand.HEADER);
            final CommandSourceStack obj;
            Objects.requireNonNull(obj);
            dumpVersion(obj::sendSystemMessage);
            return 1;
        }));
    }
    
    public static void dumpVersion(final Consumer<Component> output) {
        final WorldVersion currentVersion = SharedConstants.getCurrentVersion();
        output.accept(Component.translatable("commands.version.id", currentVersion.id()));
        output.accept(Component.translatable("commands.version.name", currentVersion.name()));
        output.accept(Component.translatable("commands.version.data", currentVersion.dataVersion().version()));
        output.accept(Component.translatable("commands.version.series", currentVersion.dataVersion().series()));
        output.accept(Component.translatable("commands.version.protocol", currentVersion.protocolVersion(), "0x" + Integer.toHexString(currentVersion.protocolVersion())));
        output.accept(Component.translatable("commands.version.build_time", Component.translationArg(currentVersion.buildTime())));
        output.accept(Component.translatable("commands.version.pack.resource", currentVersion.packVersion(PackType.CLIENT_RESOURCES).toString()));
        output.accept(Component.translatable("commands.version.pack.data", currentVersion.packVersion(PackType.SERVER_DATA).toString()));
        output.accept(currentVersion.stable() ? VersionCommand.STABLE : VersionCommand.UNSTABLE);
    }
    
    static {
        HEADER = Component.translatable("commands.version.header");
        STABLE = Component.translatable("commands.version.stable.yes");
        UNSTABLE = Component.translatable("commands.version.stable.no");
    }
}
