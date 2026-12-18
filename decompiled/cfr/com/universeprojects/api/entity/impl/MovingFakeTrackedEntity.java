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
import org.bukkit.Location;

public class MovingFakeTrackedEntity
extends AbstractFakeTrackedEntity {
    protected Location position;
    private static transient /* synthetic */ String eXRUpQDxHW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MovingFakeTrackedEntity(AbstractServerEntity serverEntity, Set<ServerPlayerConnection> seenBy, int range, int entityId, Location position) {
        super(serverEntity, seenBy, range, entityId);
        this.position = position;
    }

    @Override
    protected final double x() {
        return this.position.getX();
    }

    @Override
    protected final double z() {
        return this.position.getZ();
    }

    @Override
    protected final long coordinateKey() {
        return MathUtil.getCoordinateKey(Mth.floor(this.position.getX()) >> 4, Mth.floor(this.position.getZ()) >> 4);
    }
}

