// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler;

import me.lucko.spark.paper.proto.SparkSamplerProtos;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.proto.SparkProtos;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.Collection;
import me.lucko.spark.paper.common.ws.ViewerSocket;

public interface Sampler
{
    void start();
    
    void stop(final boolean p0);
    
    void attachSocket(final ViewerSocket p0);
    
    Collection<ViewerSocket> getAttachedSockets();
    
    long getStartTime();
    
    long getAutoEndTime();
    
    boolean isRunningInBackground();
    
    SamplerType getType();
    
    String getLibraryVersion();
    
    SamplerMode getMode();
    
    CompletableFuture<Sampler> getFuture();
    
    Map<Integer, SparkProtos.WindowStatistics> exportWindowStatistics();
    
    SparkSamplerProtos.SamplerData toProto(final SparkPlatform p0, final Sampler.ExportProps p1);
}
