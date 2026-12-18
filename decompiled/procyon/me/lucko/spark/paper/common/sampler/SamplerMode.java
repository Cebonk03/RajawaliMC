// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler;

import me.lucko.spark.paper.proto.SparkSamplerProtos;
import java.util.function.LongToDoubleFunction;

public enum SamplerMode
{
    EXECUTION(value -> value / 1000.0, 4, SparkSamplerProtos.SamplerMetadata.SamplerMode.EXECUTION), 
    ALLOCATION(value -> (double)value, 524287, SparkSamplerProtos.SamplerMetadata.SamplerMode.ALLOCATION);
    
    private final LongToDoubleFunction valueTransformer;
    private final int defaultInterval;
    private final SparkSamplerProtos.SamplerMetadata.SamplerMode proto;
    
    private SamplerMode(final LongToDoubleFunction valueTransformer, final int defaultInterval, final SparkSamplerProtos.SamplerMetadata.SamplerMode proto) {
        this.valueTransformer = valueTransformer;
        this.defaultInterval = defaultInterval;
        this.proto = proto;
    }
    
    public LongToDoubleFunction valueTransformer() {
        return this.valueTransformer;
    }
    
    public int defaultInterval() {
        return this.defaultInterval;
    }
    
    public SparkSamplerProtos.SamplerMetadata.SamplerMode asProto() {
        return this.proto;
    }
}
