// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.lib.asyncprofiler;

import java.io.InputStream;
import java.io.IOException;
import java.io.FileOutputStream;
import java.io.File;

public class AsyncProfiler implements AsyncProfilerMXBean
{
    private static AsyncProfiler instance;
    
    private AsyncProfiler() {
    }
    
    public static AsyncProfiler getInstance() {
        return getInstance(null);
    }
    
    public static synchronized AsyncProfiler getInstance(final String libPath) {
        if (AsyncProfiler.instance != null) {
            return AsyncProfiler.instance;
        }
        final AsyncProfiler profiler = new AsyncProfiler();
        if (libPath != null) {
            System.load(libPath);
        }
        else {
            try {
                profiler.getVersion();
            }
            catch (final UnsatisfiedLinkError e) {
                final File file = extractEmbeddedLib();
                if (file != null) {
                    try {
                        System.load(file.getPath());
                    }
                    finally {
                        file.delete();
                    }
                }
                else {
                    System.loadLibrary("asyncProfiler");
                }
            }
        }
        return AsyncProfiler.instance = profiler;
    }
    
    private static File extractEmbeddedLib() {
        final String resourceName = "/" + getPlatformTag() + "/libasyncProfiler.so";
        final InputStream in = AsyncProfiler.class.getResourceAsStream(resourceName);
        if (in == null) {
            return null;
        }
        try {
            final String extractPath = System.getProperty("me.lucko.spark.paper.lib.asyncprofiler.extractPath");
            final File file = File.createTempFile("libasyncProfiler-", ".so", (extractPath == null || extractPath.isEmpty()) ? null : new File(extractPath));
            try (final FileOutputStream out = new FileOutputStream(file)) {
                final byte[] buf = new byte[32000];
                int bytes;
                while ((bytes = in.read(buf)) >= 0) {
                    out.write(buf, 0, bytes);
                }
            }
            return file;
        }
        catch (final IOException e) {
            throw new IllegalStateException(e);
        }
        finally {
            try {
                in.close();
            }
            catch (final IOException ex) {}
        }
    }
    
    private static String getPlatformTag() {
        final String os = System.getProperty("os.name").toLowerCase();
        final String arch = System.getProperty("os.arch").toLowerCase();
        if (os.contains("linux")) {
            if (arch.equals("amd64") || arch.equals("x86_64") || arch.contains("x64")) {
                return "linux-x64";
            }
            if (arch.equals("aarch64") || arch.contains("arm64")) {
                return "linux-arm64";
            }
            if (arch.equals("aarch32") || arch.contains("arm")) {
                return "linux-arm32";
            }
            if (arch.contains("86")) {
                return "linux-x86";
            }
            if (arch.contains("ppc64")) {
                return "linux-ppc64le";
            }
        }
        else if (os.contains("mac")) {
            return "macos";
        }
        throw new UnsupportedOperationException("Unsupported platform: " + os + "-" + arch);
    }
    
    @Override
    public void start(final String event, final long interval) throws IllegalStateException {
        if (event == null) {
            throw new NullPointerException();
        }
        this.start0(event, interval, true);
    }
    
    @Override
    public void resume(final String event, final long interval) throws IllegalStateException {
        if (event == null) {
            throw new NullPointerException();
        }
        this.start0(event, interval, false);
    }
    
    @Override
    public void stop() throws IllegalStateException {
        this.stop0();
    }
    
    @Override
    public native long getSamples();
    
    @Override
    public String getVersion() {
        try {
            return this.execute0("version");
        }
        catch (final IOException e) {
            throw new IllegalStateException(e);
        }
    }
    
    @Override
    public String execute(final String command) throws IllegalArgumentException, IllegalStateException, IOException {
        if (command == null) {
            throw new NullPointerException();
        }
        return this.execute0(command);
    }
    
    @Override
    public String dumpCollapsed(final Counter counter) {
        try {
            return this.execute0("collapsed," + counter.name().toLowerCase());
        }
        catch (final IOException e) {
            throw new IllegalStateException(e);
        }
    }
    
    @Override
    public String dumpTraces(final int maxTraces) {
        try {
            return this.execute0((maxTraces == 0) ? "traces" : ("traces=" + maxTraces));
        }
        catch (final IOException e) {
            throw new IllegalStateException(e);
        }
    }
    
    @Override
    public String dumpFlat(final int maxMethods) {
        try {
            return this.execute0((maxMethods == 0) ? "flat" : ("flat=" + maxMethods));
        }
        catch (final IOException e) {
            throw new IllegalStateException(e);
        }
    }
    
    @Override
    public byte[] dumpOtlp() {
        try {
            return this.execute1("otlp");
        }
        catch (final IOException e) {
            throw new IllegalStateException(e);
        }
    }
    
    public void addThread(final Thread thread) {
        this.filterThread(thread, true);
    }
    
    public void removeThread(final Thread thread) {
        this.filterThread(thread, false);
    }
    
    private void filterThread(final Thread thread, final boolean enable) {
        if (thread == null || thread == Thread.currentThread()) {
            this.filterThread0(null, enable);
        }
        else {
            synchronized (thread) {
                final Thread.State state = thread.getState();
                if (state != Thread.State.NEW && state != Thread.State.TERMINATED) {
                    this.filterThread0(thread, enable);
                }
            }
        }
    }
    
    private native void start0(final String p0, final long p1, final boolean p2) throws IllegalStateException;
    
    private native void stop0() throws IllegalStateException;
    
    private native String execute0(final String p0) throws IllegalArgumentException, IllegalStateException, IOException;
    
    private native byte[] execute1(final String p0) throws IllegalArgumentException, IllegalStateException, IOException;
    
    private native void filterThread0(final Thread p0, final boolean p1);
}
