// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler;

import java.util.Collections;
import java.util.regex.Matcher;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;
import java.util.Map;
import java.util.regex.Pattern;
import me.lucko.spark.paper.proto.SparkSamplerProtos;
import java.util.function.Supplier;

public interface ThreadGrouper
{
    public static final Supplier<ThreadGrouper> BY_NAME = ByName::new;
    public static final Supplier<ThreadGrouper> BY_POOL = ByPool::new;
    public static final Supplier<ThreadGrouper> AS_ONE = AsOne::new;
    
    String getGroup(final long p0, final String p1);
    
    String getLabel(final String p0);
    
    SparkSamplerProtos.SamplerMetadata.DataAggregator.ThreadGrouper asProto();
    
    default Supplier<ThreadGrouper> parseConfigSetting(final String setting) {
        switch (setting) {
            case "as-one": {
                return ThreadGrouper.AS_ONE;
            }
            case "by-name": {
                return ThreadGrouper.BY_NAME;
            }
            default: {
                return ThreadGrouper.BY_POOL;
            }
        }
    }
    
    public static class ByName implements ThreadGrouper
    {
        @Override
        public String getGroup(final long threadId, final String threadName) {
            return threadName;
        }
        
        @Override
        public String getLabel(final String group) {
            return group;
        }
        
        @Override
        public SparkSamplerProtos.SamplerMetadata.DataAggregator.ThreadGrouper asProto() {
            return SparkSamplerProtos.SamplerMetadata.DataAggregator.ThreadGrouper.BY_NAME;
        }
    }
    
    public static class ByPool implements ThreadGrouper
    {
        private static final Pattern PATTERN;
        private final Map<Long, String> cache;
        private final Map<String, Set<Long>> seen;
        
        public ByPool() {
            this.cache = new ConcurrentHashMap<Long, String>();
            this.seen = new ConcurrentHashMap<String, Set<Long>>();
        }
        
        @Override
        public String getGroup(final long threadId, final String threadName) {
            final String cached = this.cache.get(threadId);
            if (cached != null) {
                return cached;
            }
            final Matcher matcher = ByPool.PATTERN.matcher(threadName);
            if (!matcher.matches()) {
                return threadName;
            }
            final String group = matcher.group(1).trim();
            this.cache.put(threadId, group);
            this.seen.computeIfAbsent(group, g -> ConcurrentHashMap.newKeySet()).add(threadId);
            return group;
        }
        
        @Override
        public String getLabel(final String group) {
            final int count = this.seen.getOrDefault(group, Collections.emptySet()).size();
            if (count == 0) {
                return group;
            }
            return group + " (x" + count + ")";
        }
        
        @Override
        public SparkSamplerProtos.SamplerMetadata.DataAggregator.ThreadGrouper asProto() {
            return SparkSamplerProtos.SamplerMetadata.DataAggregator.ThreadGrouper.BY_POOL;
        }
        
        static {
            PATTERN = Pattern.compile("^(.*?)[-# ]+\\d+$");
        }
    }
    
    public static class AsOne implements ThreadGrouper
    {
        private final Set<Long> seen;
        
        public AsOne() {
            this.seen = (Set<Long>)ConcurrentHashMap.newKeySet();
        }
        
        @Override
        public String getGroup(final long threadId, final String threadName) {
            this.seen.add(threadId);
            return "root";
        }
        
        @Override
        public String getLabel(final String group) {
            return "All (x" + this.seen.size() + ")";
        }
        
        @Override
        public SparkSamplerProtos.SamplerMetadata.DataAggregator.ThreadGrouper asProto() {
            return SparkSamplerProtos.SamplerMetadata.DataAggregator.ThreadGrouper.AS_ONE;
        }
    }
}
