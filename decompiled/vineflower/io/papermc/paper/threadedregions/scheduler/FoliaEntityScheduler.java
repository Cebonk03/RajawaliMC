package io.papermc.paper.threadedregions.scheduler;

import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import java.lang.invoke.VarHandle;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.logging.Level;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

public final class FoliaEntityScheduler implements EntityScheduler {
   private final CraftEntity entity;

   public FoliaEntityScheduler(CraftEntity entity) {
      this.entity = entity;
   }

   private static Consumer<? extends Entity> wrap(Plugin plugin, Runnable runnable) {
      Objects.requireNonNull(plugin, "Plugin may not be null");
      Objects.requireNonNull(runnable, "Runnable may not be null");
      return nmsEntity -> {
         if (plugin.isEnabled()) {
            try {
               runnable.run();
            } catch (Throwable throwable) {
               plugin.getLogger().log(Level.WARNING, "Entity task for " + plugin.getDescription().getFullName() + " generated an exception", throwable);
            }
         }
      };
   }

   @Override
   public boolean execute(Plugin plugin, Runnable run, Runnable retired, long delay) {
      Consumer<? extends Entity> runNMS = wrap(plugin, run);
      Consumer<? extends Entity> runRetired = retired == null ? null : wrap(plugin, retired);
      return this.entity.taskScheduler.schedule(runNMS, runRetired, delay);
   }

   @Nullable
   @Override
   public ScheduledTask run(Plugin plugin, Consumer<ScheduledTask> task, Runnable retired) {
      return this.runDelayed(plugin, task, retired, 1L);
   }

   @Nullable
   @Override
   public ScheduledTask runDelayed(Plugin plugin, Consumer<ScheduledTask> task, Runnable retired, long delayTicks) {
      Objects.requireNonNull(plugin, "Plugin may not be null");
      Objects.requireNonNull(task, "Task may not be null");
      if (delayTicks <= 0L) {
         throw new IllegalArgumentException("Delay ticks may not be <= 0");
      }

      if (!plugin.isEnabled()) {
         throw new IllegalPluginAccessException("Plugin attempted to register task while disabled");
      }

      FoliaEntityScheduler.EntityScheduledTask ret = new FoliaEntityScheduler.EntityScheduledTask(plugin, -1L, task, retired);
      if (!this.scheduleInternal(ret, delayTicks)) {
         return null;
      }

      if (!plugin.isEnabled()) {
         ret.cancel();
      }

      return ret;
   }

   @Nullable
   @Override
   public ScheduledTask runAtFixedRate(Plugin plugin, Consumer<ScheduledTask> task, Runnable retired, long initialDelayTicks, long periodTicks) {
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

      FoliaEntityScheduler.EntityScheduledTask ret = new FoliaEntityScheduler.EntityScheduledTask(plugin, periodTicks, task, retired);
      if (!this.scheduleInternal(ret, initialDelayTicks)) {
         return null;
      }

      if (!plugin.isEnabled()) {
         ret.cancel();
      }

      return ret;
   }

   private boolean scheduleInternal(FoliaEntityScheduler.EntityScheduledTask ret, long delay) {
      return this.entity.taskScheduler.schedule(ret, ret, delay);
   }

   private final class EntityScheduledTask implements ScheduledTask, Consumer<Entity> {
      private static final int STATE_IDLE = 0;
      private static final int STATE_EXECUTING = 1;
      private static final int STATE_EXECUTING_CANCELLED = 2;
      private static final int STATE_FINISHED = 3;
      private static final int STATE_CANCELLED = 4;
      private final Plugin plugin;
      private final long repeatDelay;
      private Consumer<ScheduledTask> run;
      private Runnable retired;
      private volatile int state;
      private static final VarHandle STATE_HANDLE = ConcurrentUtil.getVarHandle(FoliaEntityScheduler.EntityScheduledTask.class, "state", int.class);

      private EntityScheduledTask(final Plugin plugin, final long repeatDelay, final Consumer<ScheduledTask> run, final Runnable retired) {
         this.plugin = plugin;
         this.repeatDelay = repeatDelay;
         this.run = run;
         this.retired = retired;
      }

      private final int getStateVolatile() {
         return (int)STATE_HANDLE.get((FoliaEntityScheduler.EntityScheduledTask)this);
      }

      private final int compareAndExchangeStateVolatile(int expect, int update) {
         return (int)STATE_HANDLE.compareAndExchange((FoliaEntityScheduler.EntityScheduledTask)this, (int)expect, (int)update);
      }

      private final void setStateVolatile(int value) {
         STATE_HANDLE.setVolatile((FoliaEntityScheduler.EntityScheduledTask)this, (int)value);
      }

      public void accept(Entity entity) {
         if (!this.plugin.isEnabled()) {
            this.setStateVolatile(4);
         } else {
            boolean repeating = this.isRepeatingTask();
            if (0 == this.compareAndExchangeStateVolatile(0, 1)) {
               boolean retired = entity.isRemoved();

               try {
                  if (!retired) {
                     this.run.accept(this);
                  } else if (this.retired != null) {
                     this.retired.run();
                  }
               } catch (Throwable throwable) {
                  this.plugin
                     .getLogger()
                     .log(Level.WARNING, "Entity task for " + this.plugin.getDescription().getFullName() + " generated an exception", throwable);
               } finally {
                  boolean reschedule = false;
                  if (!repeating && !retired) {
                     this.setStateVolatile(3);
                  } else if (retired || !this.plugin.isEnabled()) {
                     this.setStateVolatile(4);
                  } else if (1 == this.compareAndExchangeStateVolatile(1, 0)) {
                     reschedule = true;
                  }

                  if (!reschedule) {
                     this.run = null;
                     this.retired = null;
                  } else if (!FoliaEntityScheduler.this.scheduleInternal(this, this.repeatDelay)) {
                     this.setStateVolatile(4);
                  }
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
                     this.retired = null;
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
