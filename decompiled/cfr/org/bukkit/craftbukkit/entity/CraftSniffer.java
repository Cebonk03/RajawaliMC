/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import java.util.Collection;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftAnimals;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.entity.Sniffer;

public class CraftSniffer
extends CraftAnimals
implements Sniffer {
    private static transient /* synthetic */ String SIJaqUxXOm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSniffer(CraftServer server, net.minecraft.world.entity.animal.sniffer.Sniffer entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.animal.sniffer.Sniffer getHandle() {
        return (net.minecraft.world.entity.animal.sniffer.Sniffer)this.entity;
    }

    @Override
    public Collection<Location> getExploredLocations() {
        return this.getHandle().getExploredPositions().map(blockPosition -> CraftLocation.toBukkit((Vec3i)blockPosition.pos(), (Level)this.server.getServer().getLevel(blockPosition.dimension()))).collect(Collectors.toList());
    }

    @Override
    public void removeExploredLocation(Location location) {
        Preconditions.checkArgument(location != null, "location cannot be null");
        BlockPos pos = CraftLocation.toBlockPosition(location);
        Level level = location.getWorld() != null ? ((CraftWorld)location.getWorld()).getHandle() : this.getHandle().level();
        GlobalPos globalPos = GlobalPos.of(level.dimension(), pos);
        this.getHandle().getBrain().setMemory(MemoryModuleType.SNIFFER_EXPLORED_POSITIONS, this.getHandle().getExploredPositions().filter(blockPositionExplored -> !blockPositionExplored.equals(globalPos)).collect(Collectors.toList()));
    }

    @Override
    public void addExploredLocation(Location location) {
        Preconditions.checkArgument(location != null, "location cannot be null");
        if (location.getWorld() != this.getWorld()) {
            return;
        }
        this.getHandle().storeExploredPosition(CraftLocation.toBlockPosition(location));
    }

    @Override
    public Sniffer.State getState() {
        return this.stateToBukkit(this.getHandle().getState());
    }

    @Override
    public void setState(Sniffer.State state) {
        Preconditions.checkArgument(state != null, "state cannot be null");
        this.getHandle().transitionTo(this.stateToNMS(state));
    }

    @Override
    public Location findPossibleDigLocation() {
        return this.getHandle().calculateDigPosition().map(blockPosition -> CraftLocation.toBukkit((Vec3i)blockPosition, this.getLocation().getWorld())).orElse(null);
    }

    @Override
    public boolean canDig() {
        return this.getHandle().canDig();
    }

    private Sniffer.State stateToNMS(Sniffer.State state) {
        return switch (state) {
            default -> throw new MatchException(null, null);
            case Sniffer.State.IDLING -> Sniffer.State.IDLING;
            case Sniffer.State.FEELING_HAPPY -> Sniffer.State.FEELING_HAPPY;
            case Sniffer.State.SCENTING -> Sniffer.State.SCENTING;
            case Sniffer.State.SNIFFING -> Sniffer.State.SNIFFING;
            case Sniffer.State.SEARCHING -> Sniffer.State.SEARCHING;
            case Sniffer.State.DIGGING -> Sniffer.State.DIGGING;
            case Sniffer.State.RISING -> Sniffer.State.RISING;
        };
    }

    private Sniffer.State stateToBukkit(Sniffer.State state) {
        return switch (state) {
            default -> throw new MatchException(null, null);
            case Sniffer.State.IDLING -> Sniffer.State.IDLING;
            case Sniffer.State.FEELING_HAPPY -> Sniffer.State.FEELING_HAPPY;
            case Sniffer.State.SCENTING -> Sniffer.State.SCENTING;
            case Sniffer.State.SNIFFING -> Sniffer.State.SNIFFING;
            case Sniffer.State.SEARCHING -> Sniffer.State.SEARCHING;
            case Sniffer.State.DIGGING -> Sniffer.State.DIGGING;
            case Sniffer.State.RISING -> Sniffer.State.RISING;
        };
    }

    @Override
    public void setForceDig(boolean forceDig) {
        this.getHandle().forceDig(true);
    }
}

