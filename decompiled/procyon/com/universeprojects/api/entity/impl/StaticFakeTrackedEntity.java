// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.api.entity.impl;

import com.universeprojects.util.MathUtil;
import net.minecraft.util.Mth;
import net.minecraft.server.network.ServerPlayerConnection;
import java.util.Set;
import com.universeprojects.api.entity.AbstractServerEntity;
import com.universeprojects.api.entity.AbstractFakeTrackedEntity;

public class StaticFakeTrackedEntity extends AbstractFakeTrackedEntity
{
    protected double x;
    protected double z;
    protected long coordinateKey;
    
    public StaticFakeTrackedEntity(final AbstractServerEntity serverEntity, final Set<ServerPlayerConnection> seenBy, final int range, final int entityId, final double x, final double z) {
        super(serverEntity, seenBy, range, entityId);
        this.setCoords(x, z);
    }
    
    public void setCoords(final double x, final double z) {
        this.x = x;
        this.z = z;
        this.coordinateKey = MathUtil.getCoordinateKey(Mth.floor(x) >> 4, Mth.floor(z) >> 4);
    }
    
    @Override
    protected final double x() {
        return this.x;
    }
    
    @Override
    protected final double z() {
        return this.z;
    }
    
    @Override
    protected final long coordinateKey() {
        return this.coordinateKey;
    }
}
