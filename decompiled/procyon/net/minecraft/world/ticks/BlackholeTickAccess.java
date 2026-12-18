// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.ticks;

import net.minecraft.core.BlockPos;

public class BlackholeTickAccess
{
    private static final TickContainerAccess<Object> CONTAINER_BLACKHOLE;
    private static final LevelTickAccess<Object> LEVEL_BLACKHOLE;
    
    public static <T> TickContainerAccess<T> emptyContainer() {
        return (TickContainerAccess<T>)BlackholeTickAccess.CONTAINER_BLACKHOLE;
    }
    
    public static <T> LevelTickAccess<T> emptyLevelList() {
        return (LevelTickAccess<T>)BlackholeTickAccess.LEVEL_BLACKHOLE;
    }
    
    static {
        CONTAINER_BLACKHOLE = new TickContainerAccess<Object>() {
            @Override
            public void schedule(final ScheduledTick<Object> tick) {
            }
            
            @Override
            public boolean hasScheduledTick(final BlockPos pos, final Object type) {
                return false;
            }
            
            @Override
            public int count() {
                return 0;
            }
        };
        LEVEL_BLACKHOLE = new LevelTickAccess<Object>() {
            @Override
            public void schedule(final ScheduledTick<Object> tick) {
            }
            
            @Override
            public boolean hasScheduledTick(final BlockPos pos, final Object type) {
                return false;
            }
            
            @Override
            public boolean willTickThisTick(final BlockPos pos, final Object type) {
                return false;
            }
            
            @Override
            public int count() {
                return 0;
            }
        };
    }
}
