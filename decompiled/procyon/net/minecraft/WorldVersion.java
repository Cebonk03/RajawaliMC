// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft;

import java.util.Date;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.storage.DataVersion;

public interface WorldVersion
{
    DataVersion dataVersion();
    
    String id();
    
    String name();
    
    int protocolVersion();
    
    PackFormat packVersion(final PackType p0);
    
    Date buildTime();
    
    boolean stable();
    
    record Simple(String id, String name, DataVersion dataVersion, int protocolVersion, PackFormat resourcePackVersion, PackFormat datapackVersion, Date buildTime, boolean stable) implements WorldVersion {
        @Override
        public PackFormat packVersion(final PackType packType) {
            return switch (packType) {
                default -> throw new MatchException(null, null);
                case CLIENT_RESOURCES -> this.resourcePackVersion;
                case SERVER_DATA -> this.datapackVersion;
            };
        }
    }
}
