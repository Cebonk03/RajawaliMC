// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.platform;

import me.lucko.spark.paper.proto.SparkProtos;

public interface PlatformInfo
{
    public static final int DATA_VERSION = 2;
    
    Type getType();
    
    String getName();
    
    String getBrand();
    
    String getVersion();
    
    String getMinecraftVersion();
    
    default int getSparkVersion() {
        return 2;
    }
    
    default PlatformInfo.Data toData() {
        return new PlatformInfo.Data(this.getType(), this.getName(), this.getBrand(), this.getVersion(), this.getMinecraftVersion(), this.getSparkVersion());
    }
    
    public enum Type
    {
        SERVER(SparkProtos.PlatformMetadata.Type.SERVER), 
        CLIENT(SparkProtos.PlatformMetadata.Type.CLIENT), 
        PROXY(SparkProtos.PlatformMetadata.Type.PROXY), 
        APPLICATION(SparkProtos.PlatformMetadata.Type.APPLICATION);
        
        private final SparkProtos.PlatformMetadata.Type type;
        
        private Type(final SparkProtos.PlatformMetadata.Type type) {
            this.type = type;
        }
        
        public SparkProtos.PlatformMetadata.Type toProto() {
            return this.type;
        }
    }
}
