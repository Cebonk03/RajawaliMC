package org.bukkit.event;

import java.util.HashSet;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class Event {
   private String name;
   private final boolean isAsync;
   @Nullable
   private Set<Class<? extends Plugin>> exclusions;

   public boolean isExcluded(Plugin plugin) {
      return this.exclusions != null && !this.exclusions.isEmpty() && this.exclusions.contains(plugin.getClass());
   }

   public void removeExclusion(Plugin plugin) {
      if (this.exclusions == null) {
         this.exclusions = new HashSet<>();
      }

      this.exclusions.remove(plugin.getClass());
   }

   public void addExclusions(String... exclusions) {
      if (this.exclusions == null) {
         this.exclusions = new HashSet<>();
      }

      for (String pluginName : exclusions) {
         Plugin plugin = Bukkit.getPluginManager().getPlugin(pluginName);
         if (plugin != null) {
            this.exclusions.add((Class<? extends Plugin>)plugin.getClass());
         }
      }
   }

   public Event() {
      this(false);
   }

   public Event(boolean isAsync) {
      this.isAsync = isAsync;
   }

   public boolean callEvent() {
      Bukkit.getPluginManager().callEvent(this);
      return this instanceof Cancellable ? !((Cancellable)this).isCancelled() : true;
   }

   @NotNull
   public String getEventName() {
      if (this.name == null) {
         this.name = this.getClass().getSimpleName();
      }

      return this.name;
   }

   @NotNull
   public abstract HandlerList getHandlers();

   public final boolean isAsynchronous() {
      return this.isAsync;
   }

   public enum Result {
      DENY,
      DEFAULT,
      ALLOW;
   }
}
