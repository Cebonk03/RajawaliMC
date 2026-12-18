// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.function.Function;
import io.papermc.paper.util.MCUtil;
import io.papermc.paper.datacomponent.item.consumable.PaperConsumableEffect;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import java.util.List;
import org.bukkit.craftbukkit.util.Handleable;

record PaperDeathProtection(net.minecraft.world.item.component.DeathProtection impl) implements DeathProtection, Handleable<net.minecraft.world.item.component.DeathProtection> {
    @Override
    public net.minecraft.world.item.component.DeathProtection getHandle() {
        return this.impl;
    }
    
    @Override
    public List<ConsumeEffect> deathEffects() {
        return MCUtil.transformUnmodifiable((List<?>)this.impl.deathEffects(), (Function<? super Object, ? extends ConsumeEffect>)PaperConsumableEffect::fromVanilla);
    }
    
    static final class BuilderImpl implements Builder
    {
        private final List<net.minecraft.world.item.consume_effects.ConsumeEffect> effects;
        
        BuilderImpl() {
            this.effects = new ArrayList<net.minecraft.world.item.consume_effects.ConsumeEffect>();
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
        public DeathProtection build() {
            return new PaperDeathProtection(new net.minecraft.world.item.component.DeathProtection(this.effects));
        }
    }
}
