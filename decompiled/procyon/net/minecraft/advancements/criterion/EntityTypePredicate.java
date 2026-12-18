// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.HolderSet;

record EntityTypePredicate(HolderSet<EntityType<?>> types) {
    public static final Codec<EntityTypePredicate> CODEC;
    
    public static EntityTypePredicate of(final HolderGetter<EntityType<?>> entityTypeRegistry, final EntityType<?> entityType) {
        return new EntityTypePredicate((HolderSet<EntityType<?>>)HolderSet.direct(entityType.builtInRegistryHolder()));
    }
    
    public static EntityTypePredicate of(final HolderGetter<EntityType<?>> entityTypeRegistry, final TagKey<EntityType<?>> entityTypeTag) {
        return new EntityTypePredicate(entityTypeRegistry.getOrThrow(entityTypeTag));
    }
    
    public boolean matches(final EntityType<?> type) {
        return type.is(this.types);
    }
    
    static {
        CODEC = RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.ENTITY_TYPE).xmap((Function<? super HolderSet<Object>, ? extends EntityTypePredicate>)EntityTypePredicate::new, (Function<? super EntityTypePredicate, ? extends HolderSet<Object>>)EntityTypePredicate::types);
    }
}
