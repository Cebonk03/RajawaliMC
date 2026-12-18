// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import java.util.Random;
import net.minecraft.util.RandomSource;

public final class RandomSourceWrapper implements RandomSource
{
    private final Random random;
    
    public RandomSourceWrapper(final Random random) {
        this.random = random;
    }
    
    @Override
    public RandomSource fork() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public PositionalRandomFactory forkPositional() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public synchronized void setSeed(final long seed) {
        this.random.setSeed(seed);
    }
    
    @Override
    public int nextInt() {
        return this.random.nextInt();
    }
    
    @Override
    public int nextInt(final int bound) {
        return this.random.nextInt(bound);
    }
    
    @Override
    public long nextLong() {
        return this.random.nextLong();
    }
    
    @Override
    public boolean nextBoolean() {
        return this.random.nextBoolean();
    }
    
    @Override
    public float nextFloat() {
        return this.random.nextFloat();
    }
    
    @Override
    public double nextDouble() {
        return this.random.nextDouble();
    }
    
    @Override
    public synchronized double nextGaussian() {
        return this.random.nextGaussian();
    }
    
    public static final class RandomWrapper extends Random
    {
        private final RandomSource random;
        
        public RandomWrapper(final RandomSource random) {
            this.random = random;
        }
        
        @Override
        public void setSeed(final long seed) {
            if (this.random != null) {
                this.random.setSeed(seed);
            }
        }
        
        @Override
        public int nextInt() {
            return this.random.nextInt();
        }
        
        @Override
        public int nextInt(final int bound) {
            return this.random.nextInt(bound);
        }
        
        @Override
        public long nextLong() {
            return this.random.nextLong();
        }
        
        @Override
        public boolean nextBoolean() {
            return this.random.nextBoolean();
        }
        
        @Override
        public float nextFloat() {
            return this.random.nextFloat();
        }
        
        @Override
        public double nextDouble() {
            return this.random.nextDouble();
        }
        
        @Override
        public double nextGaussian() {
            return this.random.nextGaussian();
        }
        
        @Override
        public int nextInt(final int origin, final int bound) {
            return this.random.nextInt(origin, bound);
        }
    }
}
