/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler.async;

import com.google.common.collect.ImmutableTable;
import com.google.common.io.ByteStreams;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import java.util.logging.Level;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.sampler.async.AsyncProfilerJob;
import me.lucko.spark.paper.lib.asyncprofiler.AsyncProfiler;

public class AsyncProfilerAccess {
    private static AsyncProfilerAccess instance;
    private final AsyncProfiler profiler;
    private final ProfilingEvent profilingEvent;
    private final ProfilingEvent allocationProfilingEvent;
    private final Exception setupException;
    private static transient /* synthetic */ String ApcWpCBpUu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static synchronized AsyncProfilerAccess getInstance(SparkPlatform platform) {
        if (instance == null) {
            Objects.requireNonNull(platform, "platform");
            instance = new AsyncProfilerAccess(platform);
        }
        return instance;
    }

    AsyncProfilerAccess(SparkPlatform platform) {
        AsyncProfiler profiler;
        ProfilingEvent profilingEvent = null;
        ProfilingEvent allocationProfilingEvent = null;
        Exception setupException = null;
        try {
            profiler = AsyncProfilerAccess.load(platform);
            if (AsyncProfilerAccess.isEventSupported(profiler, ProfilingEvent.ALLOC, false)) {
                allocationProfilingEvent = ProfilingEvent.ALLOC;
            }
            if (AsyncProfilerAccess.isEventSupported(profiler, ProfilingEvent.WALL, true)) {
                profilingEvent = ProfilingEvent.WALL;
            }
        }
        catch (Exception e) {
            profiler = null;
            setupException = e;
        }
        this.profiler = profiler;
        this.profilingEvent = profilingEvent;
        this.allocationProfilingEvent = allocationProfilingEvent;
        this.setupException = setupException;
    }

    public AsyncProfilerJob startNewProfilerJob() {
        if (this.profiler == null) {
            throw new UnsupportedOperationException("async-profiler not supported", this.setupException);
        }
        return AsyncProfilerJob.createNew(this, this.profiler);
    }

    public ProfilingEvent getProfilingEvent() {
        return this.profilingEvent;
    }

    public ProfilingEvent getAllocationProfilingEvent() {
        return this.allocationProfilingEvent;
    }

    public boolean checkSupported(SparkPlatform platform) {
        if (this.setupException != null) {
            if (this.setupException instanceof UnsupportedSystemException) {
                platform.getPlugin().log(Level.INFO, "The async-profiler engine is not supported for your os/arch (" + this.setupException.getMessage() + "), so the built-in Java engine will be used instead.");
            } else if (this.setupException instanceof UnsupportedJvmException) {
                platform.getPlugin().log(Level.INFO, "The async-profiler engine is not supported for your JVM (" + this.setupException.getMessage() + "), so the built-in Java engine will be used instead.");
            } else if (this.setupException instanceof NativeLoadingException && this.setupException.getCause().getMessage().contains("libstdc++")) {
                platform.getPlugin().log(Level.WARNING, "Unable to initialise the async-profiler engine because libstdc++ is not installed.");
                platform.getPlugin().log(Level.WARNING, "Please see here for more information: https://spark.lucko.me/docs/misc/Using-async-profiler#install-libstdc");
            } else {
                String error = this.setupException.getMessage();
                if (this.setupException.getCause() != null) {
                    error = error + " (" + this.setupException.getCause().getMessage() + ")";
                }
                platform.getPlugin().log(Level.WARNING, "Unable to initialise the async-profiler engine: " + error);
                platform.getPlugin().log(Level.WARNING, "Please see here for more information: https://spark.lucko.me/docs/misc/Using-async-profiler");
            }
        }
        return this.profiler != null;
    }

    public boolean checkAllocationProfilingSupported(SparkPlatform platform) {
        boolean supported;
        boolean bl = supported = this.allocationProfilingEvent != null;
        if (!supported && this.profiler != null) {
            platform.getPlugin().log(Level.WARNING, "The allocation profiling mode is not supported on your system. This is most likely because Hotspot debug symbols are not available.");
            platform.getPlugin().log(Level.WARNING, "To resolve, try installing the 'openjdk-11-dbg' or 'openjdk-8-dbg' package using your OS package manager.");
        }
        return supported;
    }

    public String getVersion() {
        return this.profiler.getVersion();
    }

    private static AsyncProfiler load(SparkPlatform platform) throws Exception {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT).replace(" ", "");
        String arch = System.getProperty("os.arch").toLowerCase(Locale.ROOT);
        String jvm = System.getProperty("java.vm.name");
        ImmutableTable<String, String, String> supported = ImmutableTable.builder().put("linux", "amd64", "linux/amd64").put("linux", "aarch64", "linux/aarch64").put("macosx", "amd64", "macos").put("macosx", "aarch64", "macos").build();
        String libPath = (String)supported.get(os, arch);
        if (libPath == null) {
            throw new UnsupportedSystemException(os, arch);
        }
        String resource = "spark-paper-native/" + libPath + "/libasyncProfiler.so";
        URL profilerResource = AsyncProfilerAccess.class.getClassLoader().getResource(resource);
        if (profilerResource == null) {
            throw new IllegalStateException("Could not find " + resource + " in spark jar file");
        }
        Path extractPath = platform.getTemporaryFiles().create("spark-", "-libasyncProfiler.so.tmp");
        try (InputStream in = profilerResource.openStream();
             OutputStream out = Files.newOutputStream(extractPath, new OpenOption[0]);){
            ByteStreams.copy(in, out);
        }
        try {
            return AsyncProfiler.getInstance(extractPath.toAbsolutePath().toString());
        }
        catch (UnsatisfiedLinkError e) {
            throw new NativeLoadingException(e);
        }
    }

    private static boolean isEventSupported(AsyncProfiler profiler, ProfilingEvent event, boolean throwException) {
        block4: {
            try {
                String resp = profiler.execute("check,event=" + (Object)((Object)event)).trim();
                if (resp.equalsIgnoreCase("ok")) {
                    return true;
                }
                if (throwException) {
                    throw new IllegalArgumentException(resp);
                }
            }
            catch (Exception e) {
                if (!throwException) break block4;
                throw new RuntimeException("Event " + (Object)((Object)event) + " is not supported", e);
            }
        }
        return false;
    }

    public static enum ProfilingEvent {
        WALL("wall"),
        ALLOC("alloc");

        private final String id;

        private ProfilingEvent(String id) {
            this.id = id;
        }

        public String toString() {
            return this.id;
        }
    }

    private static final class UnsupportedSystemException
    extends UnsupportedOperationException {
        private static transient /* synthetic */ String tumJAuhkXV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public UnsupportedSystemException(String os, String arch) {
            super(os + '/' + arch);
        }
    }

    private static final class UnsupportedJvmException
    extends UnsupportedOperationException {
        public UnsupportedJvmException(String jvm) {
            super(jvm);
        }
    }

    private static final class NativeLoadingException
    extends RuntimeException {
        private static transient /* synthetic */ String axJgPsZZdP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public NativeLoadingException(Throwable cause) {
            super("A runtime error occurred whilst loading the native library", cause);
        }
    }
}

