// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component.predicates;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentGetter;
import com.mojang.serialization.Codec;
import net.minecraft.advancements.criterion.MinMaxBounds;

record DamagePredicate(MinMaxBounds.Ints durability, MinMaxBounds.Ints damage) implements DataComponentPredicate {
    public static final Codec<DamagePredicate> CODEC;
    
    @Override
    public boolean matches(final DataComponentGetter componentGetter) {
        final Integer integer = componentGetter.get((DataComponentType<? extends Integer>)DataComponents.DAMAGE);
        if (integer == null) {
            return false;
        }
        final int orDefault = componentGetter.getOrDefault(DataComponents.MAX_DAMAGE, 0);
        return this.durability.matches(orDefault - integer) && this.damage.matches(integer);
    }
    
    public static DamagePredicate durability(final MinMaxBounds.Ints durability) {
        return new DamagePredicate(durability, MinMaxBounds.Ints.ANY);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(MinMaxBounds.Ints.CODEC.optionalFieldOf("durability", MinMaxBounds.Ints.ANY).forGetter(DamagePredicate::durability), MinMaxBounds.Ints.CODEC.optionalFieldOf("damage", MinMaxBounds.Ints.ANY).forGetter(DamagePredicate::damage)).apply(instance, DamagePredicate::new));
    }
}
