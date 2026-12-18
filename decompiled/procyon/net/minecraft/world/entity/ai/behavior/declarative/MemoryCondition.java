// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior.declarative;

import com.mojang.datafixers.kinds.OptionalBox;
import com.mojang.datafixers.kinds.IdF;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.util.Unit;
import com.mojang.datafixers.kinds.Const;
import java.util.Optional;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import com.mojang.datafixers.kinds.K1;

public interface MemoryCondition<F extends K1, Value>
{
    MemoryModuleType<Value> memory();
    
    MemoryStatus condition();
    
    MemoryAccessor<F, Value> createAccessor(final Brain<?> p0, final Optional<Value> p1);
    
    record Absent<Value>(MemoryModuleType<Value> memory) implements MemoryCondition<Const.Mu<Unit>, Value> {
        @Override
        public MemoryStatus condition() {
            return MemoryStatus.VALUE_ABSENT;
        }
        
        @Override
        public MemoryAccessor<Const.Mu<Unit>, Value> createAccessor(final Brain<?> brain, final Optional<Value> memory) {
            return memory.isPresent() ? null : new MemoryAccessor<Const.Mu<Unit>, Value>(brain, this.memory, (App<Const.Mu<Unit>, Value>)Const.create((Object)Unit.INSTANCE));
        }
    }
    
    record Present<Value>(MemoryModuleType<Value> memory) implements MemoryCondition<IdF.Mu, Value> {
        @Override
        public MemoryStatus condition() {
            return MemoryStatus.VALUE_PRESENT;
        }
        
        @Override
        public MemoryAccessor<IdF.Mu, Value> createAccessor(final Brain<?> brain, final Optional<Value> memory) {
            return memory.isEmpty() ? null : new MemoryAccessor<IdF.Mu, Value>(brain, this.memory, (App<IdF.Mu, Value>)IdF.create((Object)memory.get()));
        }
    }
    
    record Registered<Value>(MemoryModuleType<Value> memory) implements MemoryCondition<OptionalBox.Mu, Value> {
        @Override
        public MemoryStatus condition() {
            return MemoryStatus.REGISTERED;
        }
        
        @Override
        public MemoryAccessor<OptionalBox.Mu, Value> createAccessor(final Brain<?> brain, final Optional<Value> memory) {
            return new MemoryAccessor<OptionalBox.Mu, Value>(brain, this.memory, (App<OptionalBox.Mu, Value>)OptionalBox.create((Optional)memory));
        }
    }
}
