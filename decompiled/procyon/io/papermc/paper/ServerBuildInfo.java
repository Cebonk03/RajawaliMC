// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper;

import java.time.Instant;
import java.util.OptionalInt;
import net.kyori.adventure.util.Services;
import java.util.Optional;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface ServerBuildInfo
{
    public static final Key BRAND_PAPER_ID = Key.key("papermc", "paper");
    
    default ServerBuildInfo buildInfo() {
        final class Holder
        {
            static final Optional<ServerBuildInfo> INSTANCE;
            
            static {
                INSTANCE = Services.service(ServerBuildInfo.class);
            }
        }
        
        return Holder.INSTANCE.orElseThrow();
    }
    
    Key brandId();
    
    @ApiStatus.Experimental
    boolean isBrandCompatible(final Key p0);
    
    String brandName();
    
    String minecraftVersionId();
    
    String minecraftVersionName();
    
    OptionalInt buildNumber();
    
    Instant buildTime();
    
    Optional<String> gitBranch();
    
    Optional<String> gitCommit();
    
    String asString(final StringRepresentation p0);
    
    public enum StringRepresentation
    {
        VERSION_SIMPLE, 
        VERSION_FULL;
    }
}
