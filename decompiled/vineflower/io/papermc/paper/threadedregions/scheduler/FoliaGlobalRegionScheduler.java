package io.papermc.paper.threadedregions.scheduler;

import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.logging.Level;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;

public class FoliaGlobalRegionScheduler implements GlobalRegionScheduler {
   private long tickCount = 0L;
   private final Object stateLock = new Object();
   private final Long2ObjectOpenHashMap<List<FoliaGlobalRegionScheduler.GlobalScheduledTask>> tasksByDeadline = new Long2ObjectOpenHashMap<>();

   public void tick() {
      List<FoliaGlobalRegionScheduler.GlobalScheduledTask> run;
      synchronized (this.stateLock) {
         this.tickCount++;
         if (this.tasksByDeadline.isEmpty()) {
            run = null;
         } else {
            run = this.tasksByDeadline.remove(this.tickCount);
         }
      }

      if (run != null) {
         int i = 0;

         for (int len = run.size(); i < len; i++) {
            run.get(i).run();
         }
      }
   }

   @Override
   public void execute(Plugin plugin, Runnable run) {
      Objects.requireNonNull(plugin, "Plugin may not be null");
      Objects.requireNonNull(run, "Runnable may not be null");
      this.run(plugin, task -> run.run());
   }

   @Override
   public ScheduledTask run(Plugin plugin, Consumer<ScheduledTask> task) {
      return this.runDelayed(plugin, task, 1L);
   }

   @Override
   public ScheduledTask runDelayed(Plugin plugin, Consumer<ScheduledTask> task, long delayTicks) {
      Objects.requireNonNull(plugin, "Plugin may not be null");
      Objects.requireNonNull(task, "Task may not be null");
      if (delayTicks <= 0L) {
         throw new IllegalArgumentException("Delay ticks may not be <= 0");
      }

      if (!plugin.isEnabled()) {
         throw new IllegalPluginAccessException("Plugin attempted to register task while disabled");
      }

      FoliaGlobalRegionScheduler.GlobalScheduledTask ret = new FoliaGlobalRegionScheduler.GlobalScheduledTask(plugin, -1L, task);
      this.scheduleInternal(ret, delayTicks);
      if (!plugin.isEnabled()) {
         ret.cancel();
      }

      return ret;
   }

   @Override
   public ScheduledTask runAtFixedRate(Plugin plugin, Consumer<ScheduledTask> task, long initialDelayTicks, long periodTicks) {
      Objects.requireNonNull(plugin, "Plugin may not be null");
      Objects.requireNonNull(task, "Task may not be null");
      if (initialDelayTicks <= 0L) {
         throw new IllegalArgumentException("Initial delay ticks may not be <= 0");
      }

      if (periodTicks <= 0L) {
         throw new IllegalArgumentException("Period ticks may not be <= 0");
      }

      if (!plugin.isEnabled()) {
         throw new IllegalPluginAccessException("Plugin attempted to register task while disabled");
      }

      FoliaGlobalRegionScheduler.GlobalScheduledTask ret = new FoliaGlobalRegionScheduler.GlobalScheduledTask(plugin, periodTicks, task);
      this.scheduleInternal(ret, initialDelayTicks);
      if (!plugin.isEnabled()) {
         ret.cancel();
      }

      return ret;
   }

   @Override
   public void cancelTasks(Plugin plugin) {
      Objects.requireNonNull(plugin, "Plugin may not be null");
      List<FoliaGlobalRegionScheduler.GlobalScheduledTask> toCancel = new ArrayList<>();
      synchronized (this.stateLock) {
         for (List<FoliaGlobalRegionScheduler.GlobalScheduledTask> tasks : this.tasksByDeadline.values()) {
            int i = 0;

            for (int len = tasks.size(); i < len; i++) {
               FoliaGlobalRegionScheduler.GlobalScheduledTask task = tasks.get(i);
               if (task.plugin == plugin) {
                  toCancel.add(task);
               }
            }
         }
      }

      int i = 0;

      for (int len = toCancel.size(); i < len; i++) {
         toCancel.get(i).cancel();
      }
   }

   private void scheduleInternal(FoliaGlobalRegionScheduler.GlobalScheduledTask task, long delay) {
      synchronized (this.stateLock) {
         this.tasksByDeadline.computeIfAbsent(this.tickCount + delay, keyInMap -> new ArrayList<>()).add(task);
      }
   }

   private final class GlobalScheduledTask implements ScheduledTask, Runnable {
      private static final int STATE_IDLE = 0;
      private static final int STATE_EXECUTING = 1;
      private static final int STATE_EXECUTING_CANCELLED = 2;
      private static final int STATE_FINISHED = 3;
      private static final int STATE_CANCELLED = 4;
      private final Plugin plugin;
      private final long repeatDelay;
      private Consumer<ScheduledTask> run;
      private volatile int state;
      private static final VarHandle STATE_HANDLE = ConcurrentUtil.getVarHandle(FoliaGlobalRegionScheduler.GlobalScheduledTask.class, "state", int.class);

      private GlobalScheduledTask(final Plugin plugin, final long repeatDelay, final Consumer<ScheduledTask> run) {
         this.plugin = plugin;
         this.repeatDelay = repeatDelay;
         this.run = run;
      }

      private final int getStateVolatile() {
         return (int)STATE_HANDLE.get((FoliaGlobalRegionScheduler.GlobalScheduledTask)this);
      }

      private final int compareAndExchangeStateVolatile(int expect, int update) {
         return (int)STATE_HANDLE.compareAndExchange((FoliaGlobalRegionScheduler.GlobalScheduledTask)this, (int)expect, (int)update);
      }

      private final void setStateVolatile(int value) {
         STATE_HANDLE.setVolatile((FoliaGlobalRegionScheduler.GlobalScheduledTask)this, (int)value);
      }

      @Override
      public void run() {
         boolean repeating = this.isRepeatingTask();
         if (0 == this.compareAndExchangeStateVolatile(0, 1)) {
            try {
               this.run.accept(this);
            } catch (Throwable throwable) {
               this.plugin
                  .getLogger()
                  .log(Level.WARNING, "Global task for " + this.plugin.getDescription().getFullName() + " generated an exception", throwable);
            } finally {
               boolean reschedule = false;
               if (!repeating) {
                  this.setStateVolatile(3);
               } else if (1 == this.compareAndExchangeStateVolatile(1, 0)) {
                  reschedule = true;
               }

               if (!reschedule) {
                  this.run = null;
               } else {
                  FoliaGlobalRegionScheduler.this.scheduleInternal(this, this.repeatDelay);
               }
            }
         }
      }

      @Override
      public Plugin getOwningPlugin() {
         return this.plugin;
      }

      @Override
      public boolean isRepeatingTask() {
         return this.repeatDelay > 0L;
      }

      @Override
      public ScheduledTask.CancelledState cancel() {
         int curr = this.getStateVolatile();

         while (true) {
            switch (curr) {
               case 0:
                  if (0 == (curr = this.compareAndExchangeStateVolatile(0, 4))) {
                     this.state = 4;
                     this.run = null;
                     return ScheduledTask.CancelledState.CANCELLED_BY_CALLER;
                  }
                  break;
               case 1:
                  if (!this.isRepeatingTask()) {
                     return ScheduledTask.CancelledState.RUNNING;
                  }

                  if (1 == (curr = this.compareAndExchangeStateVolatile(1, 2))) {
                     return ScheduledTask.CancelledState.NEXT_RUNS_CANCELLED;
                  }
                  break;
               case 2:
                  return ScheduledTask.CancelledState.NEXT_RUNS_CANCELLED_ALREADY;
               case 3:
                  return ScheduledTask.CancelledState.ALREADY_EXECUTED;
               case 4:
                  return ScheduledTask.CancelledState.CANCELLED_ALREADY;
               default:
                  throw new IllegalStateException("Unknown state: " + curr);
            }
         }
      }

      @Override
      public ScheduledTask.ExecutionState getExecutionState() {
         int state = this.getStateVolatile();
         switch (state) {
            case 0:
               return ScheduledTask.ExecutionState.IDLE;
            case 1:
               return ScheduledTask.ExecutionState.RUNNING;
            case 2:
               return ScheduledTask.ExecutionState.CANCELLED_RUNNING;
            case 3:
               return ScheduledTask.ExecutionState.FINISHED;
            case 4:
               return ScheduledTask.ExecutionState.CANCELLED;
            default:
               throw new IllegalStateException("Unknown state: " + state);
         }
      }
   }
}
