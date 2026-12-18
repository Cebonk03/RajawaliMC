// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.subcommands;

import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.ComponentBuilder;
import java.util.Iterator;
import net.kyori.adventure.text.TextComponent;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.Collection;
import net.minecraft.world.level.ChunkPos;
import java.util.LinkedHashSet;
import io.papermc.paper.util.MCUtil;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.command.CommandSender;
import java.text.DecimalFormat;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.command.PaperSubcommand;

@DefaultQualifier(NonNull.class)
public final class FixLightCommand implements PaperSubcommand
{
    private static final ThreadLocal<DecimalFormat> ONE_DECIMAL_PLACES;
    
    @Override
    public boolean execute(final CommandSender sender, final String subCommand, final String[] args) {
        this.doFixLight(sender, args);
        return true;
    }
    
    private void doFixLight(final CommandSender sender, final String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("Only players can use this command", NamedTextColor.RED));
            return;
        }
        Runnable post = null;
        int radius = 2;
        if (args.length > 0) {
            try {
                final int parsed = Integer.parseInt(args[0]);
                if (parsed < 0) {
                    sender.sendMessage(Component.text("Radius cannot be negative!", NamedTextColor.RED));
                    return;
                }
                final int maxRadius = 32;
                radius = Math.min(32, parsed);
                if (radius != parsed) {
                    post = (() -> sender.sendMessage(Component.text("Radius '" + parsed + "' was not in the required range [0, 32], it was lowered to the maximum (32 chunks).", (TextColor)NamedTextColor.RED)));
                }
            }
            catch (final Exception e) {
                sender.sendMessage(Component.text("'" + args[0] + "' is not a valid number.", (TextColor)NamedTextColor.RED));
                return;
            }
        }
        final CraftPlayer player = (CraftPlayer)sender;
        final ServerPlayer handle = player.getHandle();
        final ServerLevel world = handle.level();
        final ThreadedLevelLightEngine lightengine = world.getChunkSource().getLightEngine();
        this.starlightFixLight(handle, world, lightengine, radius, post);
    }
    
    private void starlightFixLight(final ServerPlayer sender, final ServerLevel world, final ThreadedLevelLightEngine lightengine, final int radius, final Runnable done) {
        final long start = System.nanoTime();
        final LinkedHashSet<ChunkPos> chunks = new LinkedHashSet<ChunkPos>(MCUtil.getSpiralOutChunks(sender.blockPosition(), radius));
        final int[] pending = { 0 };
        final Iterator<ChunkPos> iterator = chunks.iterator();
        ChunkPos chunkPos = null;
        while (iterator.hasNext()) {
            chunkPos = iterator.next();
            final ChunkAccess chunk = (ChunkAccess)world.getChunkSource().getChunkForLighting(chunkPos.x, chunkPos.z);
            if (chunk == null || !chunk.isLightCorrect() || !chunk.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT)) {
                iterator.remove();
            }
            else {
                final int[] array = pending;
                final int n = 0;
                ++array[n];
            }
        }
        final int[] relitChunks = { 0 };
        lightengine.starlight$serverRelightChunks(chunks, chunkPos -> {
            final int n2;
            ++relitChunks[n2];
            sender.getBukkitEntity().sendMessage(((ComponentBuilder<C, ComponentLike>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.DARK_AQUA)).append(Component.text("Relit chunk ", NamedTextColor.BLUE), Component.text(chunkPos.toString()), Component.text(", progress: ", NamedTextColor.BLUE), Component.text(FixLightCommand.ONE_DECIMAL_PLACES.get().format(100.0 * relitChunks[0] / pending[0]))));
            return;
        }, totalRelit -> {
            final long end = System.nanoTime();
            sender.getBukkitEntity().sendMessage(((ComponentBuilder<C, ComponentLike>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.DARK_AQUA)).append(Component.text("Relit ", NamedTextColor.BLUE), Component.text(totalRelit), Component.text(" chunks. Took ", NamedTextColor.BLUE), Component.text(FixLightCommand.ONE_DECIMAL_PLACES.get().format(1.0E-6 * (end - start)) + "ms")));
            if (done != null) {
                done.run();
            }
            return;
        });
        sender.getBukkitEntity().sendMessage(((ComponentBuilder<C, ComponentLike>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.BLUE)).append(Component.text("Relighting "), Component.text(pending[0], NamedTextColor.DARK_AQUA), Component.text(" chunks")));
    }
    
    static {
        ONE_DECIMAL_PLACES = ThreadLocal.withInitial(() -> new DecimalFormat("#,##0.0"));
    }
}
