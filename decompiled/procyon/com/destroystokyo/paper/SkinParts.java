// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper;

import org.jetbrains.annotations.Contract;
import io.papermc.paper.InternalAPIBridge;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface SkinParts
{
    @Contract(value = "-> new", pure = true)
    default Mutable allParts() {
        return InternalAPIBridge.get().allSkinParts();
    }
    
    boolean hasCapeEnabled();
    
    boolean hasJacketEnabled();
    
    boolean hasLeftSleeveEnabled();
    
    boolean hasRightSleeveEnabled();
    
    boolean hasLeftPantsEnabled();
    
    boolean hasRightPantsEnabled();
    
    boolean hasHatsEnabled();
    
    int getRaw();
    
    Mutable mutableCopy();
    
    public interface Mutable extends SkinParts
    {
        void setCapeEnabled(final boolean p0);
        
        void setJacketEnabled(final boolean p0);
        
        void setLeftSleeveEnabled(final boolean p0);
        
        void setRightSleeveEnabled(final boolean p0);
        
        void setLeftPantsEnabled(final boolean p0);
        
        void setRightPantsEnabled(final boolean p0);
        
        void setHatsEnabled(final boolean p0);
        
        SkinParts immutableCopy();
    }
}
