// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.event;

import jdk.jfr.EventType;
import net.minecraft.obfuscate.DontObfuscate;
import jdk.jfr.StackTrace;
import jdk.jfr.Category;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.Event;

@Name("minecraft.LoadWorld")
@Label("Create/Load World")
@Category({ "Minecraft", "World Generation" })
@StackTrace(false)
@DontObfuscate
public class WorldLoadFinishedEvent extends Event
{
    public static final String EVENT_NAME = "minecraft.LoadWorld";
    public static final EventType TYPE;
    
    static {
        TYPE = EventType.getEventType(WorldLoadFinishedEvent.class);
    }
}
