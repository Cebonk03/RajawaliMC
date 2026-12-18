// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.syncher;

import java.util.List;

public interface SyncedDataHolder
{
    void onSyncedDataUpdated(final EntityDataAccessor<?> p0);
    
    void onSyncedDataUpdated(final List<SynchedEntityData.DataValue<?>> p0);
}
