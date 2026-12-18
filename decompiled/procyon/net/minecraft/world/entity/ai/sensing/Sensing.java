// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import net.minecraft.world.entity.Entity;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import com.universeprojects.config.UniverseConfig;
import it.unimi.dsi.fastutil.ints.Int2ByteOpenHashMap;
import org.jetbrains.annotations.NotNull;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.Int2ByteMap;
import net.minecraft.world.entity.Mob;

public class Sensing
{
    private final Mob mob;
    private final Int2ByteMap seen;
    @NotNull
    private final IntList[] expiring;
    private int currentCacheAddIndex;
    private int nextToExpireIndex;
    
    public Sensing(final Mob mob) {
        this.seen = (Int2ByteMap)new Int2ByteOpenHashMap(2);
        this.currentCacheAddIndex = 0;
        this.nextToExpireIndex = 1;
        this.mob = mob;
        final int updateLineOfSightInterval = UniverseConfig.ticksBetweenLineOfSightUpdate;
        if (updateLineOfSightInterval <= 1) {
            this.expiring = null;
        }
        else {
            this.expiring = new IntList[updateLineOfSightInterval];
            for (int itr = 0; itr < updateLineOfSightInterval; ++itr) {
                this.expiring[itr] = new IntArrayList(0);
            }
        }
    }
    
    public void tick() {
        if (this.expiring == null) {
            this.seen.clear();
        }
        else {
            final IntList expiringNow = this.expiring[this.nextToExpireIndex];
            for (int itr = 0, len = expiringNow.size(); itr < len; ++itr) {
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
    
    public boolean hasLineOfSight(final Entity entity) {
        final int id = entity.getId();
        final byte cached = this.seen.get(id);
        if (cached == 1) {
            return true;
        }
        if (cached == 2) {
            return false;
        }
        final boolean hasLineOfSight = this.mob.hasLineOfSight(entity);
        if (hasLineOfSight) {
            this.seen.put(id, (byte)1);
        }
        else {
            this.seen.put(id, (byte)2);
        }
        if (this.expiring != null) {
            this.expiring[this.currentCacheAddIndex].add(id);
        }
        return hasLineOfSight;
    }
}
