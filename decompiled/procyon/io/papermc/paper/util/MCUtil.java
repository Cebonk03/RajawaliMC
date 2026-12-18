// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import java.util.concurrent.Executors;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.PotionItem;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import java.util.Iterator;
import com.google.common.collect.Collections2;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.function.Function;
import io.papermc.paper.math.BlockPosition;
import net.minecraft.core.Vec3i;
import io.papermc.paper.math.FinePosition;
import io.papermc.paper.math.Position;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import java.util.concurrent.ExecutionException;
import org.bukkit.craftbukkit.util.Waitable;
import java.util.function.Supplier;
import net.minecraft.server.MinecraftServer;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.concurrent.CompletableFuture;
import com.google.common.collect.Lists;
import net.minecraft.world.level.ChunkPos;
import java.util.List;
import net.minecraft.core.BlockPos;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executor;

public final class MCUtil
{
    public static final Executor MAIN_EXECUTOR;
    public static final ExecutorService ASYNC_EXECUTOR;
    
    private MCUtil() {
    }
    
    public static List<ChunkPos> getSpiralOutChunks(final BlockPos blockposition, final int radius) {
        final List<ChunkPos> list = (List<ChunkPos>)Lists.newArrayList();
        list.add(new ChunkPos(blockposition.getX() >> 4, blockposition.getZ() >> 4));
        for (int r = 1; r <= radius; ++r) {
            int x = -r;
            int z = r;
            while (x <= r && z > -r) {
                list.add(new ChunkPos(blockposition.getX() + (x << 4) >> 4, blockposition.getZ() + (z << 4) >> 4));
                list.add(new ChunkPos(blockposition.getX() - (x << 4) >> 4, blockposition.getZ() - (z << 4) >> 4));
                if (x < r) {
                    ++x;
                }
                else {
                    --z;
                }
            }
        }
        return list;
    }
    
    public static <T> CompletableFuture<T> ensureMain(final CompletableFuture<T> future) {
        return future.thenApplyAsync(r -> r, MCUtil.MAIN_EXECUTOR);
    }
    
    public static <T> void thenOnMain(final CompletableFuture<T> future, final Consumer<T> consumer) {
        future.thenAcceptAsync((Consumer<? super T>)consumer, MCUtil.MAIN_EXECUTOR);
    }
    
    public static <T> void thenOnMain(final CompletableFuture<T> future, final BiConsumer<T, Throwable> consumer) {
        future.whenCompleteAsync((BiConsumer<? super T, ? super Throwable>)consumer, MCUtil.MAIN_EXECUTOR);
    }
    
    public static boolean isMainThread() {
        return MinecraftServer.getServer().isSameThread();
    }
    
    public static void ensureMain(final Runnable run) {
        ensureMain(null, run);
    }
    
    public static void ensureMain(final String reason, final Runnable run) {
        if (!isMainThread()) {
            if (reason != null) {
                MinecraftServer.LOGGER.warn("Asynchronous " + reason, (Throwable)new IllegalStateException());
            }
            MinecraftServer.getServer().processQueue.add(run);
            return;
        }
        run.run();
    }
    
    public static <T> T ensureMain(final Supplier<T> run) {
        return ensureMain(null, run);
    }
    
    public static <T> T ensureMain(final String reason, final Supplier<T> run) {
        if (!isMainThread()) {
            if (reason != null) {
                MinecraftServer.LOGGER.warn("Asynchronous " + reason + "! Blocking thread until it returns ", (Throwable)new IllegalStateException());
            }
            final Waitable<T> wait = new Waitable<T>() {
                @Override
                protected T evaluate() {
                    return run.get();
                }
            };
            MinecraftServer.getServer().processQueue.add(wait);
            try {
                return wait.get();
            }
            catch (final InterruptedException | ExecutionException e) {
                MinecraftServer.LOGGER.warn("Encountered exception", e);
                return null;
            }
        }
        return run.get();
    }
    
    public static double distance(final double x1, final double y1, final double z1, final double x2, final double y2, final double z2) {
        return Math.sqrt(distanceSq(x1, y1, z1, x2, y2, z2));
    }
    
    public static double distanceSq(final double x1, final double y1, final double z1, final double x2, final double y2, final double z2) {
        return (x1 - x2) * (x1 - x2) + (y1 - y2) * (y1 - y2) + (z1 - z2) * (z1 - z2);
    }
    
    @Deprecated
    public static Location toLocation(final Level world, final Vec3 pos) {
        return CraftLocation.toBukkit(pos, world);
    }
    
    @Deprecated
    public static Location toLocation(final Level world, final Vec3 pos, final float yaw, final float pitch) {
        return CraftLocation.toBukkit(pos, world, yaw, pitch);
    }
    
    public static BlockPos toBlockPos(final Position pos) {
        return new BlockPos(pos.blockX(), pos.blockY(), pos.blockZ());
    }
    
    public static FinePosition toPosition(final Vec3 vector) {
        return Position.fine(vector.x, vector.y, vector.z);
    }
    
    public static BlockPosition toPosition(final Vec3i vector) {
        return Position.block(vector.getX(), vector.getY(), vector.getZ());
    }
    
    public static Vec3 toVec3(final Position position) {
        return new Vec3(position.x(), position.y(), position.z());
    }
    
    public static boolean isEdgeOfChunk(final BlockPos pos) {
        final int modX = pos.getX() & 0xF;
        final int modZ = pos.getZ() & 0xF;
        return modX == 0 || modX == 15 || modZ == 0 || modZ == 15;
    }
    
    public static void scheduleAsyncTask(final Runnable run) {
        MCUtil.ASYNC_EXECUTOR.execute(run);
    }
    
    public static <A, M> List<A> transformUnmodifiable(final List<? extends M> nms, final Function<? super M, ? extends A> converter) {
        Objects.requireNonNull(converter);
        return Collections.unmodifiableList(Lists.transform(nms, (com.google.common.base.Function<? super M, ? extends A>)converter::apply));
    }
    
    public static <A, M> Collection<A> transformUnmodifiable(final Collection<? extends M> nms, final Function<? super M, ? extends A> converter) {
        Objects.requireNonNull(converter);
        return Collections.unmodifiableCollection((Collection<? extends A>)Collections2.transform(nms, (com.google.common.base.Function<? super M, ? extends T>)converter::apply));
    }
    
    public static <A, M, C extends Collection<M>> void addAndConvert(final C target, final Collection<A> toAdd, final Function<? super A, ? extends M> converter) {
        for (final A value : toAdd) {
            target.add((M)converter.apply(value));
        }
    }
    
    public static boolean clientPredictsInteraction(final Player player, final BlockState state, final ItemStack stack) {
        final Block block = state.getBlock();
        if (block instanceof final FlowerPotBlock flowerPot) {
            if (!flowerPot.getPotted().defaultBlockState().isAir()) {
                return true;
            }
        }
        return (stack.getCount() > 1 || player.hasInfiniteMaterials()) && ((state.is(BlockTags.CONVERTABLE_TO_MUD) && stack.getItem() instanceof PotionItem && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER)) || (state.is(Blocks.LODESTONE) && stack.is(Items.COMPASS)) || stack.getItem() instanceof BucketItem || stack.is(Items.GLASS_BOTTLE));
    }
    
    public static boolean clientPredictsInteraction(final Player player, final Entity entity, final ItemStack stack) {
        return (stack.getCount() > 1 || player.hasInfiniteMaterials()) && ((entity instanceof AbstractCow && stack.is(Items.BUCKET)) || (entity instanceof MushroomCow && stack.is(Items.BOWL)) || (entity instanceof Bucketable && stack.is(Items.WATER_BUCKET)));
    }
    
    static {
        MAIN_EXECUTOR = (run -> {
            if (!isMainThread()) {
                MinecraftServer.getServer().execute(run);
            }
            else {
                run.run();
            }
            return;
        });
        ASYNC_EXECUTOR = Executors.newFixedThreadPool(2, new ThreadFactoryBuilder().setNameFormat("Paper Async Task Handler Thread - %1$d").setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandlerWithName(MinecraftServer.LOGGER)).build());
    }
}
