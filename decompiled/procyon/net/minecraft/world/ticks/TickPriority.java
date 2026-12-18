// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.ticks;

import java.util.function.Function;
import com.mojang.serialization.Codec;

public enum TickPriority
{
    EXTREMELY_HIGH(-3), 
    VERY_HIGH(-2), 
    HIGH(-1), 
    NORMAL(0), 
    LOW(1), 
    VERY_LOW(2), 
    EXTREMELY_LOW(3);
    
    public static final Codec<TickPriority> CODEC;
    private final int value;
    
    private TickPriority(final int value) {
        this.value = value;
    }
    
    public static TickPriority byValue(final int priority) {
        for (final TickPriority tickPriority : values()) {
            if (tickPriority.value == priority) {
                return tickPriority;
            }
        }
        return (priority < TickPriority.EXTREMELY_HIGH.value) ? TickPriority.EXTREMELY_HIGH : TickPriority.EXTREMELY_LOW;
    }
    
    public int getValue() {
        return this.value;
    }
    
    static {
        CODEC = Codec.INT.xmap((Function<? super Object, ? extends TickPriority>)TickPriority::byValue, (Function<? super TickPriority, ?>)TickPriority::getValue);
    }
}
