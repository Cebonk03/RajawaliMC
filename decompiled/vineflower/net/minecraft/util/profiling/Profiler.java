package net.minecraft.util.profiling;

import java.util.concurrent.atomic.AtomicInteger;
import org.jspecify.annotations.Nullable;

public final class Profiler {
   private static final ThreadLocal<TracyZoneFiller> TRACY_FILLER = ThreadLocal.withInitial(TracyZoneFiller::new);
   private static final ThreadLocal<@Nullable ProfilerFiller> ACTIVE = new ThreadLocal<>();
   private static final AtomicInteger ACTIVE_COUNT = new AtomicInteger();

   private Profiler() {
   }

   public static Profiler.Scope use(ProfilerFiller profiler) {
      startUsing(profiler);
      return Profiler::stopUsing;
   }

   private static void startUsing(ProfilerFiller profiler) {
   }

   private static void stopUsing() {
   }

   private static ProfilerFiller decorateFiller(ProfilerFiller filler) {
      return ProfilerFiller.combine(getDefaultFiller(), filler);
   }

   public static ProfilerFiller get() {
      return InactiveProfiler.INSTANCE;
   }

   private static ProfilerFiller getDefaultFiller() {
      return InactiveProfiler.INSTANCE;
   }

   public interface Scope extends AutoCloseable {
      @Override
      void close();
   }
}
