/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.collisions.shape;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.AABB;

public record CachedToAABBs(List<AABB> aabbs, boolean isOffset, double offX, double offY, double offZ) {
    private static transient /* synthetic */ String wljepptfbI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CachedToAABBs removeOffset() {
        List<AABB> toOffset = this.aabbs;
        double offX = this.offX;
        double offY = this.offY;
        double offZ = this.offZ;
        ArrayList<AABB> ret = new ArrayList<AABB>(toOffset.size());
        int len = toOffset.size();
        for (int i = 0; i < len; ++i) {
            ret.add(toOffset.get(i).move(offX, offY, offZ));
        }
        return new CachedToAABBs(ret, false, 0.0, 0.0, 0.0);
    }

    public static CachedToAABBs offset(CachedToAABBs cache, double offX, double offY, double offZ) {
        if (offX == 0.0 && offY == 0.0 && offZ == 0.0) {
            return cache;
        }
        double resX = cache.offX + offX;
        double resY = cache.offY + offY;
        double resZ = cache.offZ + offZ;
        return new CachedToAABBs(cache.aabbs, true, resX, resY, resZ);
    }
}

