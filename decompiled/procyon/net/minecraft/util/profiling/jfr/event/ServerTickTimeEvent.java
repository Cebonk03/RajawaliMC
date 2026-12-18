// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.event;

import jdk.jfr.Timespan;
import jdk.jfr.EventType;
import net.minecraft.obfuscate.DontObfuscate;
import jdk.jfr.Period;
import jdk.jfr.StackTrace;
import jdk.jfr.Category;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.Event;

@Name("minecraft.ServerTickTime")
@Label("Server Tick Time")
@Category({ "Minecraft", "Ticking" })
@StackTrace(false)
@Period("1 s")
@DontObfuscate
public class ServerTickTimeEvent extends Event
{
    public static final String EVENT_NAME = "minecraft.ServerTickTime";
    public static final EventType TYPE;
    @Name("averageTickDuration")
    @Label("Average Server Tick Duration")
    @Timespan
    public final long averageTickDurationNanos;
    
    public ServerTickTimeEvent(final float averageTickDurationMs) {
        this.averageTickDurationNanos = (long)(1000000.0f * averageTickDurationMs);
    }
    
    static {
        TYPE = EventType.getEventType(ServerTickTimeEvent.class);
    }
    
    public static class Fields
    {
        public static final String AVERAGE_TICK_DURATION = "averageTickDuration";
        
        private Fields() {
        }
    }
}
