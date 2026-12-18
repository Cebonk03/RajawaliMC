// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.map;

import java.util.ArrayList;
import org.bukkit.map.MapCursor;
import java.util.List;

public class RenderData
{
    public final List<MapCursor> cursors;
    public byte[] buffer;
    
    public RenderData() {
        this.cursors = new ArrayList<MapCursor>();
        this.buffer = new byte[16384];
    }
}
