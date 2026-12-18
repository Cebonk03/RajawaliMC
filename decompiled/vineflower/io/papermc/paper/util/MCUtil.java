package io.papermc.paper.util;

import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.papermc.paper.math.BlockPosition;
import io.papermc.paper.math.FinePosition;
import io.papermc.paper.math.Position;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Location;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.craftbukkit.util.Waitable;

public final class MCUtil {
   public static final Executor MAIN_EXECUTOR = run -> {
      if (!isMainThread()) {
         MinecraftServer.getServer().execute(run);
      } else {
         run.run();
      }
   };
   public static final ExecutorService ASYNC_EXECUTOR = Executors.newFixedThreadPool(
      2,
      new ThreadFactoryBuilder()
         .setNameFormat("Paper Async Task Handler Thread - %1$d")
         .setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandlerWithName(MinecraftServer.LOGGER))
         .build()
   );

   private MCUtil() {
   }

   public static List<ChunkPos> getSpiralOutChunks(BlockPos blockposition, int radius) {
      List<ChunkPos> list = Lists.newArrayList();
      list.add(new ChunkPos(blockposition.getX() >> 4, blockposition.getZ() >> 4));

      for (int r = 1; r <= radius; r++) {
         int x = -r;
         int z = r;

         while (x <= r && z > -r) {
            list.add(new ChunkPos(blockposition.getX() + (x << 4) >> 4, blockposition.getZ() + (z << 4) >> 4));
            list.add(new ChunkPos(blockposition.getX() - (x << 4) >> 4, blockposition.getZ() - (z << 4) >> 4));
            if (x < r) {
               x++;
            } else {
               z--;
            }
         }
      }

      return list;
   }

   public static <T> CompletableFuture<T> ensureMain(CompletableFuture<T> future) {
      return future.thenApplyAsync(r -> (T)r, MAIN_EXECUTOR);
   }

   public static <T> void thenOnMain(CompletableFuture<T> future, Consumer<T> consumer) {
      future.thenAcceptAsync(consumer, MAIN_EXECUTOR);
   }

   public static <T> void thenOnMain(CompletableFuture<T> future, BiConsumer<T, Throwable> consumer) {
      future.whenCompleteAsync(consumer, MAIN_EXECUTOR);
   }

   public static boolean isMainThread() {
      return MinecraftServer.getServer().isSameThread();
   }

   public static void ensureMain(Runnable run) {
      ensureMain(null, run);
   }

   public static void ensureMain(String reason, Runnable run) {
      if (!isMainThread()) {
         if (reason != null) {
            MinecraftServer.LOGGER.warn("Asynchronous " + reason + "!", new IllegalStateException());
         }

         MinecraftServer.getServer().processQueue.add(run);
      } else {
         run.run();
      }
   }

   public static <T> T ensureMain(Supplier<T> run) {
      return ensureMain(null, run);
   }

   public static <T> T ensureMain(String reason, final Supplier<T> run) {
      if (!isMainThread()) {
         if (reason != null) {
            MinecraftServer.LOGGER.warn("Asynchronous " + reason + "! Blocking thread until it returns ", new IllegalStateException());
         }

         Waitable<T> wait = new Waitable<T>() {
            @Override
            protected T evaluate() {
               return run.get();
            }
         };
         MinecraftServer.getServer().processQueue.add(wait);

         try {
            return wait.get();
         } catch (InterruptedException | ExecutionException e) {
            MinecraftServer.LOGGER.warn("Encountered exception", e);
            return null;
         }
      } else {
         return run.get();
      }
   }

   public static double distance(double x1, double y1, double z1, double x2, double y2, double z2) {
      return Math.sqrt(distanceSq(x1, y1, z1, x2, y2, z2));
   }

   public static double distanceSq(double x1, double y1, double z1, double x2, double y2, double z2) {
      return (x1 - x2) * (x1 - x2) + (y1 - y2) * (y1 - y2) + (z1 - z2) * (z1 - z2);
   }

   @Deprecated
   public static Location toLocation(Level world, Vec3 pos) {
      return CraftLocation.toBukkit(pos, world);
   }

   @Deprecated
   public static Location toLocation(Level world, Vec3 pos, float yaw, float pitch) {
      return CraftLocation.toBukkit(pos, world, yaw, pitch);
   }

   public static BlockPos toBlockPos(Position pos) {
      return new BlockPos(pos.blockX(), pos.blockY(), pos.blockZ());
   }

   public static FinePosition toPosition(Vec3 vector) {
      return Position.fine(vector.x, vector.y, vector.z);
   }

   public static BlockPosition toPosition(Vec3i vector) {
      return Position.block(vector.getX(), vector.getY(), vector.getZ());
   }

   public static Vec3 toVec3(Position position) {
      return new Vec3(position.x(), position.y(), position.z());
   }

   public static boolean isEdgeOfChunk(BlockPos pos) {
      int modX = pos.getX() & 15;
      int modZ = pos.getZ() & 15;
      return modX == 0 || modX == 15 || modZ == 0 || modZ == 15;
   }

   public static void scheduleAsyncTask(Runnable run) {
      ASYNC_EXECUTOR.execute(run);
   }

   public static <A, M> List<A> transformUnmodifiable(List<? extends M> nms, Function<? super M, ? extends A> converter) {
      return Collections.unmodifiableList(Lists.transform(nms, converter::apply));
   }

   public static <A, M> Collection<A> transformUnmodifiable(Collection<? extends M> nms, Function<? super M, ? extends A> converter) {
      return Collections.unmodifiableCollection(Collections2.transform(nms, converter::apply));
   }

   public static <A, M, C extends Collection<M>> void addAndConvert(C target, Collection<A> toAdd, Function<? super A, ? extends M> converter) {
      for (A value : toAdd) {
         target.add((M)converter.apply(value));
      }
   }

   public static boolean clientPredictsInteraction(Player player, BlockState state, ItemStack stack) {
      if (state.getBlock() instanceof FlowerPotBlock flowerPot && !flowerPot.getPotted().defaultBlockState().isAir()) {
         return true;
      } else if (stack.getCount() <= 1 && !player.hasInfiniteMaterials()) {
         return false;
      } else {
         return state.is(BlockTags.CONVERTABLE_TO_MUD)
               && stack.getItem() instanceof PotionItem
               && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER)
            ? true
            : state.is(Blocks.LODESTONE) && stack.is(Items.COMPASS) || stack.getItem() instanceof BucketItem || stack.is(Items.GLASS_BOTTLE);
      }
   }

   public static boolean clientPredictsInteraction(Player player, Entity entity, ItemStack stack) {
      return stack.getCount() <= 1 && !player.hasInfiniteMaterials()
         ? false
         : entity instanceof AbstractCow && stack.is(Items.BUCKET)
            || entity instanceof MushroomCow && stack.is(Items.BOWL)
            || entity instanceof Bucketable && stack.is(Items.WATER_BUCKET);
   }
}
