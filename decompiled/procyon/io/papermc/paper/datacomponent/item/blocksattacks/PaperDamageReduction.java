// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.blocksattacks;

import com.google.common.base.Preconditions;
import org.bukkit.Keyed;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.registries.Registries;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.damage.DamageType;
import io.papermc.paper.registry.set.RegistryKeySet;
import net.minecraft.world.item.component.BlocksAttacks;

record PaperDamageReduction(BlocksAttacks.DamageReduction internal) implements DamageReduction {
    @Override
    public RegistryKeySet<DamageType> type() {
        return this.internal.type().map(set -> PaperRegistrySets.convertToApi(RegistryKey.DAMAGE_TYPE, (HolderSet<Object>)set)).orElse(null);
    }
    
    @Override
    public float horizontalBlockingAngle() {
        return this.internal.horizontalBlockingAngle();
    }
    
    @Override
    public float base() {
        return this.internal.base();
    }
    
    @Override
    public float factor() {
        return this.internal.factor();
    }
    
    static final class BuilderImpl implements Builder
    {
        private Optional<HolderSet<net.minecraft.world.damagesource.DamageType>> type;
        private float horizontalBlockingAngle;
        private float base;
        private float factor;
        
        BuilderImpl() {
            this.type = Optional.empty();
            this.horizontalBlockingAngle = 90.0f;
            this.base = 0.0f;
            this.factor = 1.0f;
        }
        
        @Override
        public Builder type(final RegistryKeySet<DamageType> type) {
            this.type = Optional.ofNullable(type).map(set -> PaperRegistrySets.convertToNms((ResourceKey<? extends Registry<Object>>)Registries.DAMAGE_TYPE, Conversions.global().lookup(), (RegistryKeySet<Keyed>)set));
            return this;
        }
        
        @Override
        public Builder horizontalBlockingAngle(final float horizontalBlockingAngle) {
            Preconditions.checkArgument(horizontalBlockingAngle > 0.0f, "horizontalBlockingAngle must be positive and not zero, was %s", (Object)horizontalBlockingAngle);
            this.horizontalBlockingAngle = horizontalBlockingAngle;
            return this;
        }
        
        @Override
        public Builder base(final float base) {
            this.base = base;
            return this;
        }
        
        @Override
        public Builder factor(final float factor) {
            this.factor = factor;
            return this;
        }
        
        @Override
        public DamageReduction build() {
            return new PaperDamageReduction(new BlocksAttacks.DamageReduction(this.horizontalBlockingAngle, this.type, this.base, this.factor));
        }
    }
}
