// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.map;

import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Collection;
import org.bukkit.craftbukkit.CraftWorld;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Bukkit;
import net.minecraft.server.MinecraftServer;
import org.bukkit.World;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.WeakHashMap;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.bukkit.map.MapRenderer;
import java.util.List;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import java.util.Map;
import org.bukkit.map.MapView;

public final class CraftMapView implements MapView
{
    private final Map<CraftPlayer, RenderData> renderCache;
    private final List<MapRenderer> renderers;
    private final Map<MapRenderer, Map<CraftPlayer, CraftMapCanvas>> canvases;
    final MapItemSavedData worldMap;
    
    public CraftMapView(final MapItemSavedData worldMap) {
        this.renderCache = new WeakHashMap<CraftPlayer, RenderData>();
        this.renderers = new ArrayList<MapRenderer>();
        this.canvases = new HashMap<MapRenderer, Map<CraftPlayer, CraftMapCanvas>>();
        this.worldMap = worldMap;
        this.addRenderer(new CraftMapRenderer(worldMap));
    }
    
    @Override
    public int getId() {
        return this.worldMap.id.id();
    }
    
    @Override
    public boolean isVirtual() {
        return !this.renderers.isEmpty() && !(this.renderers.get(0) instanceof CraftMapRenderer);
    }
    
    @Override
    public Scale getScale() {
        return Scale.valueOf(this.worldMap.scale);
    }
    
    @Override
    public void setScale(final Scale scale) {
        this.worldMap.scale = scale.getValue();
    }
    
    @Override
    public World getWorld() {
        final ResourceKey<Level> dimension = this.worldMap.dimension;
        final ServerLevel world = MinecraftServer.getServer().getLevel(dimension);
        if (world != null) {
            return world.getWorld();
        }
        if (this.worldMap.uniqueId != null) {
            return Bukkit.getServer().getWorld(this.worldMap.uniqueId);
        }
        return null;
    }
    
    @Override
    public void setWorld(final World world) {
        this.worldMap.dimension = ((CraftWorld)world).getHandle().dimension();
        this.worldMap.uniqueId = world.getUID();
    }
    
    @Override
    public int getCenterX() {
        return this.worldMap.centerX;
    }
    
    @Override
    public int getCenterZ() {
        return this.worldMap.centerZ;
    }
    
    @Override
    public void setCenterX(final int x) {
        this.worldMap.centerX = x;
    }
    
    @Override
    public void setCenterZ(final int z) {
        this.worldMap.centerZ = z;
    }
    
    @Override
    public List<MapRenderer> getRenderers() {
        return new ArrayList<MapRenderer>(this.renderers);
    }
    
    @Override
    public void addRenderer(final MapRenderer renderer) {
        if (!this.renderers.contains(renderer)) {
            this.renderers.add(renderer);
            this.canvases.put(renderer, new WeakHashMap<CraftPlayer, CraftMapCanvas>());
            renderer.initialize(this);
        }
    }
    
    @Override
    public boolean removeRenderer(final MapRenderer renderer) {
        if (this.renderers.contains(renderer)) {
            this.renderers.remove(renderer);
            for (final Map.Entry<CraftPlayer, CraftMapCanvas> entry : this.canvases.get(renderer).entrySet()) {
                for (int x = 0; x < 128; ++x) {
                    for (int y = 0; y < 128; ++y) {
                        entry.getValue().setPixel(x, y, (byte)(-1));
                    }
                }
            }
            this.canvases.remove(renderer);
            return true;
        }
        return false;
    }
    
    private boolean isContextual() {
        for (final MapRenderer renderer : this.renderers) {
            if (renderer.isContextual()) {
                return true;
            }
        }
        return false;
    }
    
    public RenderData render(final CraftPlayer player) {
        final boolean context = this.isContextual();
        RenderData render = this.renderCache.get(context ? player : null);
        if (render == null) {
            render = new RenderData();
            this.renderCache.put(context ? player : null, render);
        }
        if (context && this.renderCache.containsKey(null)) {
            this.renderCache.remove(null);
        }
        Arrays.fill(render.buffer, (byte)0);
        render.cursors.clear();
        for (MapRenderer renderer : this.renderers) {
            CraftMapCanvas canvas = (CraftMapCanvas)this.canvases.get(renderer).get(renderer.isContextual() ? player : null);
            if (canvas == null) {
                canvas = new CraftMapCanvas(this);
                this.canvases.get(renderer).put(renderer.isContextual() ? player : null, canvas);
            }
            canvas.setBase(render.buffer);
            try {
                renderer.render(this, canvas, player);
            }
            catch (final Throwable ex) {
                Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "Could not render map using renderer " + renderer.getClass().getName(), ex);
            }
            final byte[] buf = canvas.getBuffer();
            for (int i = 0; i < buf.length; ++i) {
                final byte color = buf[i];
                if (color >= 0 || color <= -9) {
                    render.buffer[i] = color;
                }
            }
            for (int i = 0; i < canvas.getCursors().size(); ++i) {
                render.cursors.add(canvas.getCursors().getCursor(i));
            }
        }
        return render;
    }
    
    @Override
    public boolean isTrackingPosition() {
        return this.worldMap.trackingPosition;
    }
    
    @Override
    public void setTrackingPosition(final boolean trackingPosition) {
        this.worldMap.trackingPosition = trackingPosition;
    }
    
    @Override
    public boolean isUnlimitedTracking() {
        return this.worldMap.unlimitedTracking;
    }
    
    @Override
    public void setUnlimitedTracking(final boolean unlimited) {
        this.worldMap.unlimitedTracking = unlimited;
    }
    
    @Override
    public boolean isLocked() {
        return this.worldMap.locked;
    }
    
    @Override
    public void setLocked(final boolean locked) {
        this.worldMap.locked = locked;
    }
}
