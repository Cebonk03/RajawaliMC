// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;

public interface Panda extends Animals, Sittable
{
    @NotNull
    Gene getMainGene();
    
    void setMainGene(@NotNull final Gene p0);
    
    @NotNull
    Gene getHiddenGene();
    
    void setHiddenGene(@NotNull final Gene p0);
    
    boolean isRolling();
    
    void setRolling(final boolean p0);
    
    boolean isSneezing();
    
    void setSneezing(final boolean p0);
    
    boolean isOnBack();
    
    void setOnBack(final boolean p0);
    
    boolean isEating();
    
    void setEating(final boolean p0);
    
    boolean isScared();
    
    int getUnhappyTicks();
    
    void setSneezeTicks(final int p0);
    
    int getSneezeTicks();
    
    void setEatingTicks(final int p0);
    
    int getEatingTicks();
    
    void setUnhappyTicks(final int p0);
    
    @Deprecated(forRemoval = true, since = "1.19")
    default void setIsOnBack(final boolean onBack) {
        this.setOnBack(onBack);
    }
    
    @Deprecated(forRemoval = true, since = "1.19")
    default void setIsSitting(final boolean sitting) {
        this.setSitting(sitting);
    }
    
    @NotNull
    Gene getCombinedGene();
    
    public enum Gene
    {
        NORMAL(false), 
        LAZY(false), 
        WORRIED(false), 
        PLAYFUL(false), 
        BROWN(true), 
        WEAK(true), 
        AGGRESSIVE(false);
        
        private final boolean recessive;
        
        private Gene(final boolean recessive) {
            this.recessive = recessive;
        }
        
        public boolean isRecessive() {
            return this.recessive;
        }
    }
}
