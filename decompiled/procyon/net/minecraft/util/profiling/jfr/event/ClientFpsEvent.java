// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.event;

import jdk.jfr.EventType;
import net.minecraft.obfuscate.DontObfuscate;
import jdk.jfr.Period;
import jdk.jfr.StackTrace;
import jdk.jfr.Category;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.Event;

@Name("minecraft.ClientFps")
@Label("Client fps")
@Category({ "Minecraft", "Ticking" })
@StackTrace(false)
@Period("1 s")
@DontObfuscate
public class ClientFpsEvent extends Event
{
    public static final String EVENT_NAME = "minecraft.ClientFps";
    public static final EventType TYPE;
    @Name("fps")
    @Label("Client fps")
    public final int fps;
    
    public ClientFpsEvent(final int fps) {
        this.fps = fps;
    }
    
    static {
        TYPE = EventType.getEventType(ClientFpsEvent.class);
    }
    
    public static class Fields
    {
        public static final String FPS = "fps";
        
        private Fields() {
        }
    }
}
