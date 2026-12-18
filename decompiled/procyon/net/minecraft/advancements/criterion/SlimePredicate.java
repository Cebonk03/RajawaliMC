// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import com.mojang.serialization.MapCodec;

record SlimePredicate(MinMaxBounds.Ints size) implements EntitySubPredicate {
    public static final MapCodec<SlimePredicate> CODEC;
    
    public static SlimePredicate sized(final MinMaxBounds.Ints size) {
        return new SlimePredicate(size);
    }
    
    @Override
    public boolean matches(final Entity entity, final ServerLevel level, final Vec3 position) {
        if (entity instanceof final Slime slime) {
            if (this.size.matches(slime.getSize())) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public MapCodec<SlimePredicate> codec() {
        return EntitySubPredicates.SLIME;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(MinMaxBounds.Ints.CODEC.optionalFieldOf("size", MinMaxBounds.Ints.ANY).forGetter(SlimePredicate::size)).apply(instance, SlimePredicate::new));
    }
}
