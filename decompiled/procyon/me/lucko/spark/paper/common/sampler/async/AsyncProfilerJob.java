// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.async;

import java.util.List;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import me.lucko.spark.paper.common.sampler.async.jfr.JfrReader;
import java.util.Iterator;
import com.google.common.collect.ImmutableList;
import java.io.IOException;
import java.util.Collection;
import java.nio.file.Path;
import me.lucko.spark.paper.common.sampler.ThreadDumper;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.lib.asyncprofiler.AsyncProfiler;
import java.util.concurrent.atomic.AtomicReference;

public class AsyncProfilerJob
{
    private static final AtomicReference<AsyncProfilerJob> ACTIVE;
    private final AsyncProfilerAccess access;
    private final AsyncProfiler profiler;
    private SparkPlatform platform;
    private SampleCollector<?> sampleCollector;
    private ThreadDumper threadDumper;
    private int window;
    private boolean quiet;
    private boolean forceNanoTime;
    private Path outputFile;
    
    static AsyncProfilerJob createNew(final AsyncProfilerAccess access, final AsyncProfiler profiler) {
        synchronized (AsyncProfilerJob.ACTIVE) {
            final AsyncProfilerJob existing = AsyncProfilerJob.ACTIVE.get();
            if (existing != null) {
                throw new IllegalStateException("Another profiler is already active: " + existing);
            }
            final AsyncProfilerJob job = new AsyncProfilerJob(access, profiler);
            AsyncProfilerJob.ACTIVE.set(job);
            return job;
        }
    }
    
    private AsyncProfilerJob(final AsyncProfilerAccess access, final AsyncProfiler profiler) {
        this.access = access;
        this.profiler = profiler;
    }
    
    private String execute(final Collection<String> command) {
        try {
            return this.profiler.execute(String.join(",", command));
        }
        catch (final IOException e) {
            throw new RuntimeException("Exception whilst executing profiler command", e);
        }
    }
    
    private void checkActive() {
        if (AsyncProfilerJob.ACTIVE.get() != this) {
            throw new IllegalStateException("Profiler job no longer active!");
        }
    }
    
    public void init(final SparkPlatform platform, final SampleCollector<?> collector, final ThreadDumper threadDumper, final int window, final boolean quiet, final boolean forceNanoTime) {
        this.platform = platform;
        this.sampleCollector = collector;
        this.threadDumper = threadDumper;
        this.window = window;
        this.quiet = quiet;
        this.forceNanoTime = forceNanoTime;
    }
    
    public void start() {
        this.checkActive();
        try {
            try {
                this.outputFile = this.platform.getTemporaryFiles().create("spark-", "-profile-data.jfr.tmp");
            }
            catch (final IOException e) {
                throw new RuntimeException("Unable to create temporary output file", e);
            }
            final ImmutableList.Builder<String> command = ImmutableList.builder().add("start").addAll(this.sampleCollector.initArguments(this.access)).add("threads").add("jfr").add("file=" + this.outputFile.toString());
            if (this.quiet) {
                command.add("loglevel=NONE");
            }
            if (this.threadDumper instanceof ThreadDumper.Specific) {
                command.add("filter");
            }
            if (this.forceNanoTime) {
                command.add("clock=monotonic");
            }
            final String resp = this.execute(command.build()).trim();
            if (!resp.equalsIgnoreCase("profiling started")) {
                throw new RuntimeException("Unexpected response: " + resp);
            }
            if (this.threadDumper instanceof ThreadDumper.Specific) {
                final ThreadDumper.Specific threadDumper = (ThreadDumper.Specific)this.threadDumper;
                for (final Thread thread : threadDumper.getThreads()) {
                    this.profiler.addThread(thread);
                }
            }
        }
        catch (final Exception e2) {
            try {
                this.profiler.stop();
            }
            catch (final Exception ex) {}
            this.close();
            throw e2;
        }
    }
    
    public void stop() {
        this.checkActive();
        try {
            this.profiler.stop();
        }
        catch (final IllegalStateException e) {
            if (!e.getMessage().equals("Profiler is not active")) {
                throw e;
            }
        }
        finally {
            this.close();
        }
    }
    
    public void aggregate(final AsyncDataAggregator dataAggregator) {
        try (final JfrReader reader = new JfrReader(this.outputFile)) {
            this.readSegments(reader, this.sampleCollector, dataAggregator);
        }
        catch (final Exception e) {
            boolean fileExists;
            try {
                fileExists = (Files.exists(this.outputFile, new LinkOption[0]) && Files.size(this.outputFile) != 0L);
            }
            catch (final IOException ex) {
                fileExists = false;
            }
            if (fileExists) {
                throw new JfrParsingException("Error parsing JFR data from profiler output", e);
            }
            throw new JfrParsingException("Error parsing JFR data from profiler output - file " + this.outputFile + " does not exist!", e);
        }
        this.deleteOutputFile();
    }
    
    public void deleteOutputFile() {
        try {
            Files.deleteIfExists(this.outputFile);
        }
        catch (final IOException ex) {}
    }
    
    private <E extends JfrReader.Event> void readSegments(final JfrReader reader, final SampleCollector<E> collector, final AsyncDataAggregator dataAggregator) throws IOException {
        final List<E> samples = reader.readAllEvents(collector.eventClass());
        for (final E sample : samples) {
            final String threadName = reader.threads.get(sample.tid);
            if (threadName == null) {
                continue;
            }
            if (!this.threadDumper.isThreadIncluded(sample.tid, threadName)) {
                continue;
            }
            final long value = collector.measure(sample);
            final ProfileSegment segment = ProfileSegment.parseSegment(reader, sample, threadName, value);
            dataAggregator.insertData(segment, this.window);
        }
    }
    
    public int getWindow() {
        return this.window;
    }
    
    private void close() {
        AsyncProfilerJob.ACTIVE.compareAndSet(this, null);
    }
    
    static {
        ACTIVE = new AtomicReference<AsyncProfilerJob>();
    }
}
