// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.ApiStatus;
import com.google.common.base.Preconditions;
import io.papermc.paper.world.WeatheringCopperState;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.entity.Shearable;

@NullMarked
public interface CopperGolem extends Golem, Shearable
{
    WeatheringCopperState getWeatheringState();
    
    void setWeatheringState(final WeatheringCopperState p0);
    
    Oxidizing getOxidizing();
    
    void setOxidizing(final Oxidizing p0);
    
    public sealed interface Oxidizing permits Waxed, Unset, AtTime
    {
        default Oxidizing waxed() {
            return Waxed.INSTANCE;
        }
        
        default Oxidizing unset() {
            return Unset.INSTANCE;
        }
        
        default AtTime atTime(final long time) {
            Preconditions.checkArgument(time >= 0L, (Object)"time must be non-negative");
            return new AtTimeImpl(time);
        }
        
        public static final class Waxed implements Oxidizing
        {
            private static final Waxed INSTANCE;
            
            private Waxed() {
            }
            
            static {
                INSTANCE = new Waxed();
            }
        }
        
        public static final class Unset implements Oxidizing
        {
            private static final Unset INSTANCE;
            
            private Unset() {
            }
            
            static {
                INSTANCE = new Unset();
            }
        }
        
        @ApiStatus.Internal
        record AtTimeImpl(long time) implements AtTime {}
        
        public sealed interface AtTime extends Oxidizing permits AtTimeImpl
        {
            long time();
        }
    }
}
