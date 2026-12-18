// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.player.Input;
import com.mojang.serialization.Codec;
import java.util.Optional;

record InputPredicate(Optional<Boolean> forward, Optional<Boolean> backward, Optional<Boolean> left, Optional<Boolean> right, Optional<Boolean> jump, Optional<Boolean> sneak, Optional<Boolean> sprint) {
    public static final Codec<InputPredicate> CODEC;
    
    public boolean matches(final Input input) {
        return this.matches(this.forward, input.forward()) && this.matches(this.backward, input.backward()) && this.matches(this.left, input.left()) && this.matches(this.right, input.right()) && this.matches(this.jump, input.jump()) && this.matches(this.sneak, input.shift()) && this.matches(this.sprint, input.sprint());
    }
    
    private boolean matches(final Optional<Boolean> input, final boolean expectedValue) {
        return input.map(_boolean -> _boolean == expectedValue).orElse(true);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.BOOL.optionalFieldOf("forward").forGetter(InputPredicate::forward), Codec.BOOL.optionalFieldOf("backward").forGetter(InputPredicate::backward), Codec.BOOL.optionalFieldOf("left").forGetter(InputPredicate::left), Codec.BOOL.optionalFieldOf("right").forGetter(InputPredicate::right), Codec.BOOL.optionalFieldOf("jump").forGetter(InputPredicate::jump), Codec.BOOL.optionalFieldOf("sneak").forGetter(InputPredicate::sneak), Codec.BOOL.optionalFieldOf("sprint").forGetter(InputPredicate::sprint)).apply(instance, InputPredicate::new));
    }
}
