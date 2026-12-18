// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler;

import java.util.function.Predicate;
import java.util.Objects;
import java.util.Iterator;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.List;
import me.lucko.spark.paper.common.util.ThreadFinder;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Arrays;
import java.util.Set;
import me.lucko.spark.paper.proto.SparkSamplerProtos;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;

public interface ThreadDumper
{
    public static final ThreadDumper ALL = new ThreadDumper() {
        @Override
        public ThreadInfo[] dumpThreads(final ThreadMXBean threadBean) {
            return threadBean.dumpAllThreads(false, false);
        }
        
        @Override
        public boolean isThreadIncluded(final long threadId, final String threadName) {
            return true;
        }
        
        @Override
        public SparkSamplerProtos.SamplerMetadata.ThreadDumper getMetadata() {
            return (SparkSamplerProtos.SamplerMetadata.ThreadDumper)SparkSamplerProtos.SamplerMetadata.ThreadDumper.newBuilder().setType(SparkSamplerProtos.SamplerMetadata.ThreadDumper.Type.ALL).build();
        }
    };
    
    ThreadInfo[] dumpThreads(final ThreadMXBean p0);
    
    boolean isThreadIncluded(final long p0, final String p1);
    
    SparkSamplerProtos.SamplerMetadata.ThreadDumper getMetadata();
    
    default ThreadDumper parseConfigSetting(final String setting) {
        switch (setting) {
            case "default": {
                return null;
            }
            case "all": {
                return ThreadDumper.ALL;
            }
            default: {
                final Set<String> threadNames = Arrays.stream(setting.split(",")).collect((Collector<? super String, ?, Set<String>>)Collectors.toSet());
                return new Specific(threadNames);
            }
        }
    }
    
    public static final class Specific implements ThreadDumper
    {
        private final long[] ids;
        private Set<Thread> threads;
        private Set<String> threadNamesLowerCase;
        
        public Specific(final Thread thread) {
            this.ids = new long[] { thread.getId() };
        }
        
        public Specific(final Set<String> names) {
            this.threadNamesLowerCase = names.stream().map((Function<? super Object, ?>)String::toLowerCase).collect((Collector<? super Object, ?, Set<String>>)Collectors.toSet());
            Arrays.sort(this.ids = new ThreadFinder().getThreads().filter(t -> this.threadNamesLowerCase.contains(t.getName().toLowerCase())).mapToLong(Thread::getId).toArray());
        }
        
        public Set<Thread> getThreads() {
            if (this.threads == null) {
                this.threads = new ThreadFinder().getThreads().filter(t -> Arrays.binarySearch(this.ids, t.getId()) >= 0).collect((Collector<? super Thread, ?, Set<Thread>>)Collectors.toSet());
            }
            return this.threads;
        }
        
        public Set<String> getThreadNames() {
            if (this.threadNamesLowerCase == null) {
                this.threadNamesLowerCase = this.getThreads().stream().map(t -> t.getName().toLowerCase()).collect((Collector<? super Object, ?, Set<String>>)Collectors.toSet());
            }
            return this.threadNamesLowerCase;
        }
        
        @Override
        public boolean isThreadIncluded(final long threadId, final String threadName) {
            return Arrays.binarySearch(this.ids, threadId) >= 0 || this.getThreadNames().contains(threadName.toLowerCase());
        }
        
        @Override
        public ThreadInfo[] dumpThreads(final ThreadMXBean threadBean) {
            return threadBean.getThreadInfo(this.ids, Integer.MAX_VALUE);
        }
        
        @Override
        public SparkSamplerProtos.SamplerMetadata.ThreadDumper getMetadata() {
            return (SparkSamplerProtos.SamplerMetadata.ThreadDumper)SparkSamplerProtos.SamplerMetadata.ThreadDumper.newBuilder().setType(SparkSamplerProtos.SamplerMetadata.ThreadDumper.Type.SPECIFIC).addAllIds((Iterable)Arrays.stream(this.ids).boxed().collect((Collector<? super Long, ?, List<? super Long>>)Collectors.toList())).build();
        }
    }
    
    public static final class Regex implements ThreadDumper
    {
        private final ThreadFinder threadFinder;
        private final Set<Pattern> namePatterns;
        private final Map<Long, Boolean> cache;
        
        public Regex(final Set<String> namePatterns) {
            this.threadFinder = new ThreadFinder();
            this.cache = new HashMap<Long, Boolean>();
            this.namePatterns = namePatterns.stream().map(regex -> Pattern.compile(regex, 2)).collect((Collector<? super Object, ?, Set<Pattern>>)Collectors.toSet());
        }
        
        @Override
        public boolean isThreadIncluded(final long threadId, final String threadName) {
            final Boolean result = this.cache.get(threadId);
            if (result != null) {
                return result;
            }
            for (final Pattern pattern : this.namePatterns) {
                if (pattern.matcher(threadName).matches()) {
                    this.cache.put(threadId, true);
                    return true;
                }
            }
            this.cache.put(threadId, false);
            return false;
        }
        
        @Override
        public ThreadInfo[] dumpThreads(final ThreadMXBean threadBean) {
            return this.threadFinder.getThreads().filter(thread -> this.isThreadIncluded(thread.getId(), thread.getName())).map(thread -> threadBean.getThreadInfo(thread.getId(), Integer.MAX_VALUE)).filter(Objects::nonNull).toArray(ThreadInfo[]::new);
        }
        
        @Override
        public SparkSamplerProtos.SamplerMetadata.ThreadDumper getMetadata() {
            return (SparkSamplerProtos.SamplerMetadata.ThreadDumper)SparkSamplerProtos.SamplerMetadata.ThreadDumper.newBuilder().setType(SparkSamplerProtos.SamplerMetadata.ThreadDumper.Type.REGEX).addAllPatterns((Iterable)this.namePatterns.stream().map((Function<? super Object, ?>)Pattern::pattern).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList())).build();
        }
    }
}
