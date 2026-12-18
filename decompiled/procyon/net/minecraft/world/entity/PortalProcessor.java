// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Portal;

public class PortalProcessor
{
    private final Portal portal;
    private BlockPos entryPosition;
    private int portalTime;
    private boolean insidePortalThisTick;
    
    public PortalProcessor(final Portal portal, final BlockPos entryPosition) {
        this.portal = portal;
        this.entryPosition = entryPosition;
        this.insidePortalThisTick = true;
    }
    
    public boolean processPortalTeleportation(final ServerLevel level, final Entity entity, final boolean canChangeDimensions) {
        if (!this.insidePortalThisTick) {
            this.decayTick();
            return false;
        }
        this.insidePortalThisTick = false;
        return canChangeDimensions && this.portalTime++ >= this.portal.getPortalTransitionTime(level, entity);
    }
    
    public TeleportTransition getPortalDestination(final ServerLevel level, final Entity entity) {
        return this.portal.getPortalDestination(level, entity, this.entryPosition);
    }
    
    public Portal.Transition getPortalLocalTransition() {
        return this.portal.getLocalTransition();
    }
    
    private void decayTick() {
        this.portalTime = Math.max(this.portalTime - 4, 0);
    }
    
    public boolean hasExpired() {
        return this.portalTime <= 0;
    }
    
    public BlockPos getEntryPosition() {
        return this.entryPosition;
    }
    
    public void updateEntryPosition(final BlockPos entryPosition) {
        this.entryPosition = entryPosition;
    }
    
    public int getPortalTime() {
        return this.portalTime;
    }
    
    public boolean isInsidePortalThisTick() {
        return this.insidePortalThisTick;
    }
    
    public void setAsInsidePortalThisTick(final boolean insidePortalThisTick) {
        this.insidePortalThisTick = insidePortalThisTick;
    }
    
    public boolean isSamePortal(final Portal portal) {
        return this.portal == portal;
    }
}
