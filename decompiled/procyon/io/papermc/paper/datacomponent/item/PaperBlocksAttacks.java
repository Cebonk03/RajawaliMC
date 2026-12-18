// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Collection;
import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.sounds.SoundEvent;
import net.kyori.adventure.key.Key;
import java.util.Optional;
import io.papermc.paper.registry.PaperRegistries;
import org.bukkit.damage.DamageType;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.datacomponent.item.blocksattacks.PaperItemDamageFunction;
import io.papermc.paper.datacomponent.item.blocksattacks.ItemDamageFunction;
import java.util.function.Function;
import io.papermc.paper.datacomponent.item.blocksattacks.PaperDamageReduction;
import io.papermc.paper.datacomponent.item.blocksattacks.DamageReduction;
import java.util.List;
import org.bukkit.craftbukkit.util.Handleable;

record PaperBlocksAttacks(net.minecraft.world.item.component.BlocksAttacks impl) implements BlocksAttacks, Handleable<net.minecraft.world.item.component.BlocksAttacks> {
    @Override
    public net.minecraft.world.item.component.BlocksAttacks getHandle() {
        return this.impl;
    }
    
    @Override
    public float blockDelaySeconds() {
        return this.impl.blockDelaySeconds();
    }
    
    @Override
    public float disableCooldownScale() {
        return this.impl.disableCooldownScale();
    }
    
    @Override
    public List<DamageReduction> damageReductions() {
        return this.impl.damageReductions().stream().map((Function<? super Object, ?>)PaperDamageReduction::new).map(paperDamageReduction -> paperDamageReduction).toList();
    }
    
    @Override
    public ItemDamageFunction itemDamage() {
        return new PaperItemDamageFunction(this.impl.itemDamage());
    }
    
    @Override
    public TagKey<DamageType> bypassedBy() {
        final Optional<TagKey<DamageType>> tagKey = this.impl.bypassedBy().map((Function<? super net.minecraft.tags.TagKey<net.minecraft.world.damagesource.DamageType>, ? extends TagKey<DamageType>>)PaperRegistries::fromNms);
        return tagKey.orElse(null);
    }
    
    @Override
    public Key blockSound() {
        return this.impl.blockSound().map(holder -> PaperAdventure.asAdventure(holder.value().location())).orElse(null);
    }
    
    @Override
    public Key disableSound() {
        return this.impl.disableSound().map(holder -> PaperAdventure.asAdventure(holder.value().location())).orElse(null);
    }
    
    static final class BuilderImpl implements Builder
    {
        private float blockDelaySeconds;
        private float disableCooldownScale;
        private List<DamageReduction> damageReductions;
        private ItemDamageFunction itemDamage;
        private TagKey<DamageType> bypassedBy;
        private Key blockSound;
        private Key disableSound;
        
        BuilderImpl() {
            this.disableCooldownScale = 1.0f;
            this.damageReductions = new ObjectArrayList<DamageReduction>();
            this.itemDamage = new PaperItemDamageFunction(net.minecraft.world.item.component.BlocksAttacks.ItemDamageFunction.DEFAULT);
        }
        
        @Override
        public Builder blockDelaySeconds(final float delay) {
            Preconditions.checkArgument(delay >= 0.0f, "delay must be non-negative, was %s", (Object)delay);
            this.blockDelaySeconds = delay;
            return this;
        }
        
        @Override
        public Builder disableCooldownScale(final float scale) {
            Preconditions.checkArgument(scale >= 0.0f, "scale must be non-negative, was %s", (Object)scale);
            this.disableCooldownScale = scale;
            return this;
        }
        
        @Override
        public Builder addDamageReduction(final DamageReduction reduction) {
            this.damageReductions.add(reduction);
            return this;
        }
        
        @Override
        public Builder damageReductions(final List<DamageReduction> reductions) {
            this.damageReductions = new ObjectArrayList<DamageReduction>(reductions);
            return this;
        }
        
        @Override
        public Builder itemDamage(final ItemDamageFunction function) {
            this.itemDamage = function;
            return this;
        }
        
        @Override
        public Builder bypassedBy(final TagKey<DamageType> bypassedBy) {
            this.bypassedBy = bypassedBy;
            return this;
        }
        
        @Override
        public Builder blockSound(final Key sound) {
            this.blockSound = sound;
            return this;
        }
        
        @Override
        public Builder disableSound(final Key sound) {
            this.disableSound = sound;
            return this;
        }
        
        @Override
        public BlocksAttacks build() {
            return new PaperBlocksAttacks(new net.minecraft.world.item.component.BlocksAttacks(this.blockDelaySeconds, this.disableCooldownScale, this.damageReductions.stream().map(damageReduction -> ((PaperDamageReduction)damageReduction).internal()).toList(), ((PaperItemDamageFunction)this.itemDamage).internal(), Optional.ofNullable(this.bypassedBy).map((Function<? super TagKey<DamageType>, ? extends net.minecraft.tags.TagKey<net.minecraft.world.damagesource.DamageType>>)PaperRegistries::toNms), Optional.ofNullable(this.blockSound).map((Function<? super Key, ? extends Holder<SoundEvent>>)PaperAdventure::resolveSound), Optional.ofNullable(this.disableSound).map((Function<? super Key, ? extends Holder<SoundEvent>>)PaperAdventure::resolveSound)));
        }
    }
}
