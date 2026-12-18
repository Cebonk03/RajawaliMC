// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.world;

import io.papermc.paper.math.Position;
import java.util.Collections;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.World;
import org.bukkit.generator.structure.Structure;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.world.WorldEvent;

@NullMarked
public class StructuresLocateEvent extends WorldEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Location origin;
    private Result result;
    private List<Structure> structures;
    private int radius;
    private boolean findUnexplored;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public StructuresLocateEvent(final World world, final Location origin, final List<Structure> structures, final int radius, final boolean findUnexplored) {
        super(world);
        this.origin = origin;
        this.structures = structures;
        this.radius = radius;
        this.findUnexplored = findUnexplored;
    }
    
    public Location getOrigin() {
        return this.origin.clone();
    }
    
    public Result getResult() {
        return this.result;
    }
    
    public void setResult(final Result result) {
        this.result = result;
    }
    
    public List<Structure> getStructures() {
        return Collections.unmodifiableList((List<? extends Structure>)this.structures);
    }
    
    public void setStructures(final List<Structure> structures) {
        this.structures = structures;
    }
    
    public int getRadius() {
        return this.radius;
    }
    
    public void setRadius(final int radius) {
        this.radius = radius;
    }
    
    public boolean shouldFindUnexplored() {
        return this.findUnexplored;
    }
    
    public void setFindUnexplored(final boolean findUnexplored) {
        this.findUnexplored = findUnexplored;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return StructuresLocateEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return StructuresLocateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    record Result(Position pos, Structure structure) {
        @Deprecated(forRemoval = true)
        public Location position() {
            return this.pos.toLocation(null);
        }
    }
}
