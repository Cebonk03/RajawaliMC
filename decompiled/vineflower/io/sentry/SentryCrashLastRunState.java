package io.sentry;

import java.io.File;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.TestOnly;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class SentryCrashLastRunState {
   private static final SentryCrashLastRunState INSTANCE = new SentryCrashLastRunState();
   private boolean readCrashedLastRun;
   @Nullable
   private Boolean crashedLastRun;
   @NotNull
   private final Object crashedLastRunLock = new Object();

   private SentryCrashLastRunState() {
   }

   public static SentryCrashLastRunState getInstance() {
      return INSTANCE;
   }

   @Nullable
   public Boolean isCrashedLastRun(@Nullable String cacheDirPath, boolean deleteFile) {
      synchronized (this.crashedLastRunLock) {
         if (this.readCrashedLastRun) {
            return this.crashedLastRun;
         }

         if (cacheDirPath == null) {
            return null;
         }

         this.readCrashedLastRun = true;
         File javaMarker = new File(cacheDirPath, "last_crash");
         File nativeMarker = new File(cacheDirPath, ".sentry-native/last_crash");
         boolean exists = false;

         try {
            if (javaMarker.exists()) {
               exists = true;
               javaMarker.delete();
            } else if (nativeMarker.exists()) {
               exists = true;
               if (deleteFile) {
                  nativeMarker.delete();
               }
            }
         } catch (Exception var9) {
         }

         this.crashedLastRun = exists;
      }

      return this.crashedLastRun;
   }

   public void setCrashedLastRun(boolean crashedLastRun) {
      synchronized (this.crashedLastRunLock) {
         if (!this.readCrashedLastRun) {
            this.crashedLastRun = crashedLastRun;
            this.readCrashedLastRun = true;
         }
      }
   }

   @TestOnly
   public void reset() {
      synchronized (this.crashedLastRunLock) {
         this.readCrashedLastRun = false;
         this.crashedLastRun = null;
      }
   }
}
