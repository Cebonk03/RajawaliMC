// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

public interface EntitySubPredicate
{
    public static final Codec<EntitySubPredicate> CODEC = BuiltInRegistries.ENTITY_SUB_PREDICATE_TYPE.byNameCodec().dispatch((Function<? super EntitySubPredicate, ? extends MapCodec<? extends EntitySubPredicate>>)EntitySubPredicate::codec, (Function<? super MapCodec<? extends EntitySubPredicate>, ? extends MapCodec<? extends EntitySubPredicate>>)Function.identity());
    
    MapCodec<? extends EntitySubPredicate> codec();
    
    boolean matches(final Entity p0, final ServerLevel p1, final Vec3 p2);
}
