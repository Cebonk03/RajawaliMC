// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.logging.LogUtils;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.context.CommandContext;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.MinecraftServer;
import java.util.Iterator;
import com.google.common.collect.Lists;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.network.chat.Component;
import io.papermc.paper.event.server.ServerResourcesReloadedEvent;
import net.minecraft.commands.CommandSourceStack;
import java.util.Collection;
import org.slf4j.Logger;

public class ReloadCommand
{
    private static final Logger LOGGER;
    
    public static void reloadPacks(final Collection<String> selectedIds, final CommandSourceStack source) {
        source.getServer().reloadResources(selectedIds, ServerResourcesReloadedEvent.Cause.COMMAND).exceptionally(throwable -> {
            ReloadCommand.LOGGER.warn("Failed to execute reload", throwable);
            source.sendFailure(Component.translatable("commands.reload.failure"));
            return null;
        });
    }
    
    private static Collection<String> discoverNewPacks(final PackRepository packRepository, final WorldData worldData, final Collection<String> selectedIds) {
        packRepository.reload(true);
        final Collection<String> list = (Collection<String>)Lists.newArrayList((Iterable<?>)selectedIds);
        final Collection<String> disabled = worldData.getDataConfiguration().dataPacks().getDisabled();
        for (final String string : packRepository.getAvailableIds()) {
            if (!disabled.contains(string) && !list.contains(string)) {
                list.add(string);
            }
        }
        return list;
    }
    
    public static void reload(final MinecraftServer server) {
        final PackRepository packRepository = server.getPackRepository();
        final WorldData worldData = server.getWorldData();
        final Collection<String> selectedIds = packRepository.getSelectedIds();
        final Collection<String> collection = discoverNewPacks(packRepository, worldData, selectedIds);
        server.reloadResources(collection, ServerResourcesReloadedEvent.Cause.PLUGIN);
    }
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("reload").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(commandContext -> {
            final CommandSourceStack commandSourceStack = commandContext.getSource();
            final MinecraftServer server = commandSourceStack.getServer();
            final PackRepository packRepository = server.getPackRepository();
            final WorldData worldData = server.getWorldData();
            final Collection<String> selectedIds = packRepository.getSelectedIds();
            final Collection<String> collection = discoverNewPacks(packRepository, worldData, selectedIds);
            commandSourceStack.sendSuccess(() -> Component.translatable("commands.reload.success"), true);
            reloadPacks(collection, commandSourceStack);
            return 0;
        }));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
