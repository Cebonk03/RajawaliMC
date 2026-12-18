// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.particles;

record ParticleLimit(int limit) {
    public static final ParticleLimit SPORE_BLOSSOM;
    
    static {
        SPORE_BLOSSOM = new ParticleLimit(1000);
    }
}
