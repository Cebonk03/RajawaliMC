// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper;

import io.papermc.paper.ServerBuildInfo;
import me.lucko.spark.paper.common.platform.PlatformInfo;

public enum PaperPlatformInfo implements PlatformInfo
{
    INSTANCE;
    
    @Override
    public Type getType() {
        return Type.SERVER;
    }
    
    @Override
    public String getName() {
        return "Paper";
    }
    
    @Override
    public String getBrand() {
        return ServerBuildInfo.buildInfo().brandName();
    }
    
    @Override
    public String getVersion() {
        return ServerBuildInfo.buildInfo().asString(ServerBuildInfo.StringRepresentation.VERSION_SIMPLE);
    }
    
    @Override
    public String getMinecraftVersion() {
        return ServerBuildInfo.buildInfo().minecraftVersionId();
    }
}
