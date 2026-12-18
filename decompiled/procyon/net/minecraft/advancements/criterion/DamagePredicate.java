// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;
import java.util.Optional;

record DamagePredicate(MinMaxBounds.Doubles dealtDamage, MinMaxBounds.Doubles takenDamage, Optional<EntityPredicate> sourceEntity, Optional<Boolean> blocked, Optional<DamageSourcePredicate> type) {
    public static final Codec<DamagePredicate> CODEC;
    
    public boolean matches(final ServerPlayer player, final DamageSource damageSource, final float dealtDamage, final float takenDamage, final boolean blocked) {
        return this.dealtDamage.matches(dealtDamage) && this.takenDamage.matches(takenDamage) && (!this.sourceEntity.isPresent() || this.sourceEntity.get().matches(player, damageSource.getEntity())) && (!this.blocked.isPresent() || this.blocked.get() == blocked) && (!this.type.isPresent() || this.type.get().matches(player, damageSource));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(MinMaxBounds.Doubles.CODEC.optionalFieldOf("dealt", MinMaxBounds.Doubles.ANY).forGetter(DamagePredicate::dealtDamage), MinMaxBounds.Doubles.CODEC.optionalFieldOf("taken", MinMaxBounds.Doubles.ANY).forGetter(DamagePredicate::takenDamage), EntityPredicate.CODEC.optionalFieldOf("source_entity").forGetter(DamagePredicate::sourceEntity), Codec.BOOL.optionalFieldOf("blocked").forGetter(DamagePredicate::blocked), DamageSourcePredicate.CODEC.optionalFieldOf("type").forGetter(DamagePredicate::type)).apply(instance, DamagePredicate::new));
    }
    
    public static class Builder
    {
        private MinMaxBounds.Doubles dealtDamage;
        private MinMaxBounds.Doubles takenDamage;
        private Optional<EntityPredicate> sourceEntity;
        private Optional<Boolean> blocked;
        private Optional<DamageSourcePredicate> type;
        
        public Builder() {
            this.dealtDamage = MinMaxBounds.Doubles.ANY;
            this.takenDamage = MinMaxBounds.Doubles.ANY;
            this.sourceEntity = Optional.empty();
            this.blocked = Optional.empty();
            this.type = Optional.empty();
        }
        
        public static Builder damageInstance() {
            return new Builder();
        }
        
        public Builder dealtDamage(final MinMaxBounds.Doubles dealtDamage) {
            this.dealtDamage = dealtDamage;
            return this;
        }
        
        public Builder takenDamage(final MinMaxBounds.Doubles takenDamage) {
            this.takenDamage = takenDamage;
            return this;
        }
        
        public Builder sourceEntity(final EntityPredicate sourceEntity) {
            this.sourceEntity = Optional.of(sourceEntity);
            return this;
        }
        
        public Builder blocked(final Boolean blocked) {
            this.blocked = Optional.of(blocked);
            return this;
        }
        
        public Builder type(final DamageSourcePredicate type) {
            this.type = Optional.of(type);
            return this;
        }
        
        public Builder type(final DamageSourcePredicate.Builder typeBuilder) {
            this.type = Optional.of(typeBuilder.build());
            return this;
        }
        
        public DamagePredicate build() {
            return new DamagePredicate(this.dealtDamage, this.takenDamage, this.sourceEntity, this.blocked, this.type);
        }
    }
}
