// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component.predicates;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Function;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.advancements.criterion.SingleComponentItemPredicate;

record FireworkExplosionPredicate(FireworkPredicate predicate) implements SingleComponentItemPredicate<FireworkExplosion> {
    public static final Codec<FireworkExplosionPredicate> CODEC;
    
    @Override
    public DataComponentType<FireworkExplosion> componentType() {
        return DataComponents.FIREWORK_EXPLOSION;
    }
    
    @Override
    public boolean matches(final FireworkExplosion value) {
        return this.predicate.test(value);
    }
    
    static {
        CODEC = FireworkPredicate.CODEC.xmap((Function<? super FireworkPredicate, ? extends FireworkExplosionPredicate>)FireworkExplosionPredicate::new, (Function<? super FireworkExplosionPredicate, ? extends FireworkPredicate>)FireworkExplosionPredicate::predicate);
    }
    
    record FireworkPredicate(Optional<FireworkExplosion.Shape> shape, Optional<Boolean> twinkle, Optional<Boolean> trail) implements Predicate<FireworkExplosion> {
        public static final Codec<FireworkPredicate> CODEC;
        
        @Override
        public boolean test(final FireworkExplosion fireworkExplosion) {
            return (!this.shape.isPresent() || this.shape.get() == fireworkExplosion.shape()) && (!this.twinkle.isPresent() || this.twinkle.get() == fireworkExplosion.hasTwinkle()) && (!this.trail.isPresent() || this.trail.get() == fireworkExplosion.hasTrail());
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(FireworkExplosion.Shape.CODEC.optionalFieldOf("shape").forGetter(FireworkPredicate::shape), Codec.BOOL.optionalFieldOf("has_twinkle").forGetter(FireworkPredicate::twinkle), Codec.BOOL.optionalFieldOf("has_trail").forGetter(FireworkPredicate::trail)).apply(instance, FireworkPredicate::new));
        }
    }
}
