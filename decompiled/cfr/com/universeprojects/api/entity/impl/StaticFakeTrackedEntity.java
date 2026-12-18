/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.api.entity.impl;

import com.universeprojects.api.entity.AbstractFakeTrackedEntity;
import com.universeprojects.api.entity.AbstractServerEntity;
import com.universeprojects.util.MathUtil;
import java.util.Set;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.util.Mth;

public class StaticFakeTrackedEntity
extends AbstractFakeTrackedEntity {
    protected double x;
    protected double z;
    protected long coordinateKey;
    private static transient /* synthetic */ String wnUbIgeJEG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public StaticFakeTrackedEntity(AbstractServerEntity serverEntity, Set<ServerPlayerConnection> seenBy, int range, int entityId, double x, double z) {
        super(serverEntity, seenBy, range, entityId);
        this.setCoords(x, z);
    }

    public void setCoords(double x, double z) {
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

