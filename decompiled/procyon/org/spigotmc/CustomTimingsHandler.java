// 
// Decompiled by Procyon v0.6.0
// 

package org.spigotmc;

import java.lang.reflect.Method;
import co.aikar.timings.Timings;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import co.aikar.timings.TimingsManager;
import org.bukkit.plugin.AuthorNagException;
import org.jetbrains.annotations.NotNull;
import co.aikar.timings.Timing;

@Deprecated(forRemoval = true)
public final class CustomTimingsHandler
{
    private final Timing handler;
    
    public CustomTimingsHandler(@NotNull final String name) {
        new AuthorNagException("Deprecated use of CustomTimingsHandler. Timings has been removed.").printStackTrace();
        Timing timing;
        try {
            final Method ofSafe = TimingsManager.class.getDeclaredMethod("getHandler", String.class, String.class, Timing.class);
            ofSafe.setAccessible(true);
            timing = (Timing)ofSafe.invoke(null, "Minecraft", "(Deprecated API) " + name, null);
        }
        catch (final Exception e) {
            e.printStackTrace();
            Bukkit.getLogger().log(Level.SEVERE, "This handler could not be registered");
            timing = Timings.NULL_HANDLER;
        }
        this.handler = timing;
    }
    
    public void startTiming() {
        this.handler.startTiming();
    }
    
    public void stopTiming() {
        this.handler.stopTiming();
    }
}
