// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import org.bukkit.NamespacedKey;
import net.minecraft.core.Holder;
import io.papermc.paper.util.Holderable;

public abstract class HolderableBase<M> implements Holderable<M>
{
    protected final Holder<M> holder;
    
    protected HolderableBase(final Holder<M> holder) {
        this.holder = holder;
    }
    
    @Override
    public final Holder<M> getHolder() {
        return this.holder;
    }
    
    @Override
    public final M getHandle() {
        return super.getHandle();
    }
    
    @Override
    public final int hashCode() {
        return super.implHashCode();
    }
    
    @Override
    public final boolean equals(final Object obj) {
        return super.implEquals(obj);
    }
    
    @Override
    public String toString() {
        return super.implToString();
    }
    
    @Override
    public final NamespacedKey getKey() {
        return super.getKey();
    }
}
