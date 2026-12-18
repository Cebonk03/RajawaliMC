// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.core.BlockPos;
import java.util.List;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.core.GlobalPos;
import org.bukkit.craftbukkit.CraftWorld;
import com.google.common.base.Preconditions;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.world.level.Level;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import java.util.Collection;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Sniffer;

public class CraftSniffer extends CraftAnimals implements Sniffer
{
    public CraftSniffer(final CraftServer server, final net.minecraft.world.entity.animal.sniffer.Sniffer entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.sniffer.Sniffer getHandle() {
        return (net.minecraft.world.entity.animal.sniffer.Sniffer)super.entity;
    }
    
    @Override
    public Collection<Location> getExploredLocations() {
        return this.getHandle().getExploredPositions().map(blockPosition -> CraftLocation.toBukkit(blockPosition.pos(), super.server.getServer().getLevel(blockPosition.dimension()))).collect((Collector<? super Object, ?, Collection<Location>>)Collectors.toList());
    }
    
    @Override
    public void removeExploredLocation(final Location location) {
        Preconditions.checkArgument(location != null, (Object)"location cannot be null");
        final BlockPos pos = CraftLocation.toBlockPosition(location);
        final Level level = (location.getWorld() != null) ? ((CraftWorld)location.getWorld()).getHandle() : this.getHandle().level();
        final GlobalPos globalPos = GlobalPos.of(level.dimension(), pos);
        this.getHandle().getBrain().setMemory(MemoryModuleType.SNIFFER_EXPLORED_POSITIONS, (List<GlobalPos>)this.getHandle().getExploredPositions().filter(blockPositionExplored -> !blockPositionExplored.equals(globalPos)).collect((Collector<? super GlobalPos, ?, U>)Collectors.toList()));
    }
    
    @Override
    public void addExploredLocation(final Location location) {
        Preconditions.checkArgument(location != null, (Object)"location cannot be null");
        if (location.getWorld() != this.getWorld()) {
            return;
        }
        this.getHandle().storeExploredPosition(CraftLocation.toBlockPosition(location));
    }
    
    @Override
    public State getState() {
        return this.stateToBukkit(this.getHandle().getState());
    }
    
    @Override
    public void setState(final State state) {
        Preconditions.checkArgument(state != null, (Object)"state cannot be null");
        this.getHandle().transitionTo(this.stateToNMS(state));
    }
    
    @Override
    public Location findPossibleDigLocation() {
        return this.getHandle().calculateDigPosition().map(blockPosition -> CraftLocation.toBukkit(blockPosition, this.getLocation().getWorld())).orElse(null);
    }
    
    @Override
    public boolean canDig() {
        return this.getHandle().canDig();
    }
    
    private net.minecraft.world.entity.animal.sniffer.Sniffer.State stateToNMS(final State state) {
        return switch (state) {
            default -> throw new MatchException(null, null);
            case IDLING -> net.minecraft.world.entity.animal.sniffer.Sniffer.State.IDLING;
            case FEELING_HAPPY -> net.minecraft.world.entity.animal.sniffer.Sniffer.State.FEELING_HAPPY;
            case SCENTING -> net.minecraft.world.entity.animal.sniffer.Sniffer.State.SCENTING;
            case SNIFFING -> net.minecraft.world.entity.animal.sniffer.Sniffer.State.SNIFFING;
            case SEARCHING -> net.minecraft.world.entity.animal.sniffer.Sniffer.State.SEARCHING;
            case DIGGING -> net.minecraft.world.entity.animal.sniffer.Sniffer.State.DIGGING;
            case RISING -> net.minecraft.world.entity.animal.sniffer.Sniffer.State.RISING;
        };
    }
    
    private State stateToBukkit(final net.minecraft.world.entity.animal.sniffer.Sniffer.State state) {
        return switch (state) {
            default -> throw new MatchException(null, null);
            case IDLING -> State.IDLING;
            case FEELING_HAPPY -> State.FEELING_HAPPY;
            case SCENTING -> State.SCENTING;
            case SNIFFING -> State.SNIFFING;
            case SEARCHING -> State.SEARCHING;
            case DIGGING -> State.DIGGING;
            case RISING -> State.RISING;
        };
    }
    
    @Override
    public void setForceDig(final boolean forceDig) {
        this.getHandle().forceDig(true);
    }
}
