/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.sensing;

import com.universeprojects.config.UniverseConfig;
import it.unimi.dsi.fastutil.ints.Int2ByteMap;
import it.unimi.dsi.fastutil.ints.Int2ByteOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Sensing {
    private final Mob mob;
    private final Int2ByteMap seen = new Int2ByteOpenHashMap(2);
    private final @NotNull IntList @Nullable [] expiring;
    private int currentCacheAddIndex = 0;
    private int nextToExpireIndex = 1;
    private static transient /* synthetic */ String iEFFPSSdeZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Sensing(Mob mob) {
        this.mob = mob;
        int updateLineOfSightInterval = UniverseConfig.ticksBetweenLineOfSightUpdate;
        if (updateLineOfSightInterval <= 1) {
            this.expiring = null;
        } else {
            this.expiring = new IntList[updateLineOfSightInterval];
            for (int itr = 0; itr < updateLineOfSightInterval; ++itr) {
                this.expiring[itr] = new IntArrayList(0);
            }
        }
    }

    public void tick() {
        if (this.expiring == null) {
            this.seen.clear();
        } else {
            IntList expiringNow = this.expiring[this.nextToExpireIndex];
            int len = expiringNow.size();
            for (int itr = 0; itr < len; ++itr) {
                this.seen.remove(expiringNow.getInt(itr));
            }
            expiringNow.clear();
            ++this.currentCacheAddIndex;
            if (this.currentCacheAddIndex == this.expiring.length) {
                this.currentCacheAddIndex = 0;
            }
            ++this.nextToExpireIndex;
            if (this.nextToExpireIndex == this.expiring.length) {
                this.nextToExpireIndex = 0;
            }
        }
    }

    public boolean hasLineOfSight(Entity entity) {
        int id = entity.getId();
        byte cached = this.seen.get(id);
        if (cached == 1) {
            return true;
        }
        if (cached == 2) {
            return false;
        }
        boolean hasLineOfSight = this.mob.hasLineOfSight(entity);
        if (hasLineOfSight) {
            this.seen.put(id, (byte)1);
        } else {
            this.seen.put(id, (byte)2);
        }
        if (this.expiring != null) {
            this.expiring[this.currentCacheAddIndex].add(id);
        }
        return hasLineOfSight;
    }
}

