/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler.async;

import com.google.common.collect.ImmutableList;
import java.util.Collection;
import java.util.Objects;
import me.lucko.spark.paper.common.sampler.SamplerMode;
import me.lucko.spark.paper.common.sampler.async.AsyncProfilerAccess;
import me.lucko.spark.paper.common.sampler.async.jfr.JfrReader;

public interface SampleCollector<E extends JfrReader.Event> {
    public Collection<String> initArguments(AsyncProfilerAccess var1);

    public Class<E> eventClass();

    public long measure(E var1);

    public SamplerMode getMode();

    public static final class Allocation
    implements SampleCollector<JfrReader.AllocationSample> {
        private final int intervalBytes;
        private final boolean liveOnly;
        private static transient /* synthetic */ String JvXdoVmyfb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public Allocation(int intervalBytes, boolean liveOnly) {
            this.intervalBytes = intervalBytes;
            this.liveOnly = liveOnly;
        }

        public boolean isLiveOnly() {
            return this.liveOnly;
        }

        @Override
        public Collection<String> initArguments(AsyncProfilerAccess access) {
            AsyncProfilerAccess.ProfilingEvent event = access.getAllocationProfilingEvent();
            Objects.requireNonNull(event, "event");
            ImmutableList.Builder builder = ImmutableList.builder();
            builder.add("event=" + (Object)((Object)event));
            builder.add("alloc=" + this.intervalBytes);
            if (this.liveOnly) {
                builder.add("live");
            }
            return builder.build();
        }

        @Override
        public Class<JfrReader.AllocationSample> eventClass() {
            return JfrReader.AllocationSample.class;
        }

        @Override
        public long measure(JfrReader.AllocationSample event) {
            return event.value();
        }

        @Override
        public SamplerMode getMode() {
            return SamplerMode.ALLOCATION;
        }
    }

    public static final class Execution
    implements SampleCollector<JfrReader.ExecutionSample> {
        private final int interval;
        private static transient /* synthetic */ String kJGWXKvXaT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public Execution(int interval) {
            this.interval = interval;
        }

        @Override
        public Collection<String> initArguments(AsyncProfilerAccess access) {
            AsyncProfilerAccess.ProfilingEvent event = access.getProfilingEvent();
            Objects.requireNonNull(event, "event");
            return ImmutableList.of("event=" + (Object)((Object)event), "interval=" + this.interval + "us");
        }

        @Override
        public Class<JfrReader.ExecutionSample> eventClass() {
            return JfrReader.ExecutionSample.class;
        }

        @Override
        public long measure(JfrReader.ExecutionSample event) {
            return event.value() * (long)this.interval;
        }

        @Override
        public SamplerMode getMode() {
            return SamplerMode.EXECUTION;
        }
    }
}

