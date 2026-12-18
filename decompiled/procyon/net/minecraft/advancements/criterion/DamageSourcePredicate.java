// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.world.damagesource.DamageType;
import java.util.List;

record DamageSourcePredicate(List<TagPredicate<DamageType>> tags, Optional<EntityPredicate> directEntity, Optional<EntityPredicate> sourceEntity, Optional<Boolean> isDirect) {
    public static final Codec<DamageSourcePredicate> CODEC;
    
    public boolean matches(final ServerPlayer player, final DamageSource damageSource) {
        return this.matches(player.level(), player.position(), damageSource);
    }
    
    public boolean matches(final ServerLevel level, final Vec3 position, final DamageSource damageSource) {
        for (final TagPredicate<DamageType> tagPredicate : this.tags) {
            if (!tagPredicate.matches(damageSource.typeHolder())) {
                return false;
            }
        }
        return (!this.directEntity.isPresent() || this.directEntity.get().matches(level, position, damageSource.getDirectEntity())) && (!this.sourceEntity.isPresent() || this.sourceEntity.get().matches(level, position, damageSource.getEntity())) && (!this.isDirect.isPresent() || this.isDirect.get() == damageSource.isDirect());
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(TagPredicate.codec((ResourceKey<? extends Registry<Object>>)Registries.DAMAGE_TYPE).listOf().optionalFieldOf("tags", List.of()).forGetter(DamageSourcePredicate::tags), EntityPredicate.CODEC.optionalFieldOf("direct_entity").forGetter(DamageSourcePredicate::directEntity), EntityPredicate.CODEC.optionalFieldOf("source_entity").forGetter(DamageSourcePredicate::sourceEntity), Codec.BOOL.optionalFieldOf("is_direct").forGetter(DamageSourcePredicate::isDirect)).apply(instance, DamageSourcePredicate::new));
    }
    
    public static class Builder
    {
        private final ImmutableList.Builder<TagPredicate<DamageType>> tags;
        private Optional<EntityPredicate> directEntity;
        private Optional<EntityPredicate> sourceEntity;
        private Optional<Boolean> isDirect;
        
        public Builder() {
            this.tags = ImmutableList.builder();
            this.directEntity = Optional.empty();
            this.sourceEntity = Optional.empty();
            this.isDirect = Optional.empty();
        }
        
        public static Builder damageType() {
            return new Builder();
        }
        
        public Builder tag(final TagPredicate<DamageType> tag) {
            this.tags.add(tag);
            return this;
        }
        
        public Builder direct(final EntityPredicate.Builder directEntity) {
            this.directEntity = Optional.of(directEntity.build());
            return this;
        }
        
        public Builder source(final EntityPredicate.Builder sourceEntity) {
            this.sourceEntity = Optional.of(sourceEntity.build());
            return this;
        }
        
        public Builder isDirect(final boolean isDirect) {
            this.isDirect = Optional.of(isDirect);
            return this;
        }
        
        public DamageSourcePredicate build() {
            return new DamageSourcePredicate(this.tags.build(), this.directEntity, this.sourceEntity, this.isDirect);
        }
    }
}
