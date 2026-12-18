// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.map;

import java.util.Iterator;
import org.bukkit.map.MapCursorCollection;
import org.bukkit.map.MapCursor;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapView;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.bukkit.map.MapRenderer;

public class CraftMapRenderer extends MapRenderer
{
    private final MapItemSavedData worldMap;
    
    public CraftMapRenderer(final MapItemSavedData worldMap) {
        super(false);
        this.worldMap = worldMap;
    }
    
    @Override
    public void render(final MapView map, final MapCanvas canvas, final Player player) {
        for (int y = 0; y < 128; ++y) {
            for (int x = 0; x < 128; ++x) {
                canvas.setPixel(x, y, this.worldMap.colors[y * 128 + x]);
            }
        }
        final MapCursorCollection cursors = canvas.getCursors();
        while (cursors.size() > 0) {
            cursors.removeCursor(cursors.getCursor(0));
        }
        for (final String key : this.worldMap.decorations.keySet()) {
            final Player other = Bukkit.getPlayerExact(key);
            if (other != null && !player.canSee(other)) {
                continue;
            }
            final MapDecoration decoration = this.worldMap.decorations.get(key);
            cursors.addCursor(new MapCursor(decoration.x(), decoration.y(), (byte)(decoration.rot() & 0xF), CraftMapCursor.CraftType.minecraftHolderToBukkit(decoration.type()), true, decoration.name().isEmpty() ? null : PaperAdventure.asAdventure(decoration.name().get())));
        }
    }
}
