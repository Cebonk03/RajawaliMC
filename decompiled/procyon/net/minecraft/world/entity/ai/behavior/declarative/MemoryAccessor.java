// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior.declarative;

import java.util.Optional;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.Brain;
import com.mojang.datafixers.kinds.K1;

public final class MemoryAccessor<F extends K1, Value>
{
    private final Brain<?> brain;
    private final MemoryModuleType<Value> memoryType;
    private final App<F, Value> value;
    
    public MemoryAccessor(final Brain<?> brain, final MemoryModuleType<Value> memoryType, final App<F, Value> value) {
        this.brain = brain;
        this.memoryType = memoryType;
        this.value = value;
    }
    
    public App<F, Value> value() {
        return this.value;
    }
    
    public void set(final Value value) {
        this.brain.setMemory(this.memoryType, (Optional<? extends Value>)Optional.of(value));
    }
    
    public void setOrErase(final Optional<Value> memory) {
        this.brain.setMemory(this.memoryType, (Optional<? extends Value>)memory);
    }
    
    public void setWithExpiry(final Value memory, final long expiry) {
        this.brain.setMemoryWithExpiry(this.memoryType, memory, expiry);
    }
    
    public void erase() {
        this.brain.eraseMemory(this.memoryType);
    }
}
