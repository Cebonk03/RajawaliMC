// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Collection;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.Holder;
import io.papermc.paper.datacomponent.DataComponentBuilder;
import java.util.function.Function;
import io.papermc.paper.util.MCUtil;
import io.papermc.paper.datacomponent.item.consumable.PaperConsumableEffect;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import java.util.List;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.sounds.SoundEvent;
import net.kyori.adventure.key.Key;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import org.bukkit.craftbukkit.util.Handleable;

record PaperConsumable(net.minecraft.world.item.component.Consumable impl) implements Consumable, Handleable<net.minecraft.world.item.component.Consumable> {
    private static final ItemUseAnimation[] VALUES;
    
    @Override
    public net.minecraft.world.item.component.Consumable getHandle() {
        return this.impl;
    }
    
    @Override
    public float consumeSeconds() {
        return this.impl.consumeSeconds();
    }
    
    @Override
    public ItemUseAnimation animation() {
        return PaperConsumable.VALUES[this.impl.animation().ordinal()];
    }
    
    @Override
    public Key sound() {
        return PaperAdventure.asAdventure(this.impl.sound().value().location());
    }
    
    @Override
    public boolean hasConsumeParticles() {
        return this.impl.hasConsumeParticles();
    }
    
    @Override
    public List<ConsumeEffect> consumeEffects() {
        return MCUtil.transformUnmodifiable((List<?>)this.impl.onConsumeEffects(), (Function<? super Object, ? extends ConsumeEffect>)PaperConsumableEffect::fromVanilla);
    }
    
    @Override
    public Builder toBuilder() {
        return new BuilderImpl().consumeSeconds(this.consumeSeconds()).animation(this.animation()).sound(this.sound()).addEffects(this.consumeEffects());
    }
    
    static {
        VALUES = ItemUseAnimation.values();
    }
    
    static final class BuilderImpl implements Builder
    {
        private static final net.minecraft.world.item.ItemUseAnimation[] VALUES;
        private float consumeSeconds;
        private net.minecraft.world.item.ItemUseAnimation consumeAnimation;
        private Holder<SoundEvent> eatSound;
        private boolean hasConsumeParticles;
        private final List<net.minecraft.world.item.consume_effects.ConsumeEffect> effects;
        
        BuilderImpl() {
            this.consumeSeconds = 1.6f;
            this.consumeAnimation = net.minecraft.world.item.ItemUseAnimation.EAT;
            this.eatSound = SoundEvents.GENERIC_EAT;
            this.hasConsumeParticles = true;
            this.effects = new ObjectArrayList<net.minecraft.world.item.consume_effects.ConsumeEffect>();
        }
        
        @Override
        public Builder consumeSeconds(final float consumeSeconds) {
            Preconditions.checkArgument(consumeSeconds >= 0.0f, "consumeSeconds must be non-negative, was %s", (Object)consumeSeconds);
            this.consumeSeconds = consumeSeconds;
            return this;
        }
        
        @Override
        public Builder animation(final ItemUseAnimation animation) {
            this.consumeAnimation = BuilderImpl.VALUES[animation.ordinal()];
            return this;
        }
        
        @Override
        public Builder sound(final Key sound) {
            this.eatSound = PaperAdventure.resolveSound(sound);
            return this;
        }
        
        @Override
        public Builder hasConsumeParticles(final boolean hasConsumeParticles) {
            this.hasConsumeParticles = hasConsumeParticles;
            return this;
        }
        
        @Override
        public Builder effects(final List<ConsumeEffect> effects) {
            this.effects.clear();
            return this.addEffects(effects);
        }
        
        @Override
        public Builder addEffect(final ConsumeEffect effect) {
            this.effects.add(PaperConsumableEffect.toVanilla(effect));
            return this;
        }
        
        @Override
        public Builder addEffects(final List<ConsumeEffect> effects) {
            for (final ConsumeEffect effect : effects) {
                this.effects.add(PaperConsumableEffect.toVanilla(effect));
            }
            return this;
        }
        
        @Override
        public Consumable build() {
            return new PaperConsumable(new net.minecraft.world.item.component.Consumable(this.consumeSeconds, this.consumeAnimation, this.eatSound, this.hasConsumeParticles, new ObjectArrayList<net.minecraft.world.item.consume_effects.ConsumeEffect>(this.effects)));
        }
        
        static {
            VALUES = net.minecraft.world.item.ItemUseAnimation.values();
        }
    }
}
