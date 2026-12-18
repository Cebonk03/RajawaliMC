// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Collection;
import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.component.FireworkExplosion;
import java.util.function.Function;
import io.papermc.paper.util.MCUtil;
import org.bukkit.craftbukkit.inventory.CraftMetaFirework;
import org.bukkit.FireworkEffect;
import java.util.List;
import org.bukkit.craftbukkit.util.Handleable;

record PaperFireworks(net.minecraft.world.item.component.Fireworks impl) implements Fireworks, Handleable<net.minecraft.world.item.component.Fireworks> {
    @Override
    public net.minecraft.world.item.component.Fireworks getHandle() {
        return this.impl;
    }
    
    @Override
    public List<FireworkEffect> effects() {
        return MCUtil.transformUnmodifiable((List<?>)this.impl.explosions(), (Function<? super Object, ? extends FireworkEffect>)CraftMetaFirework::getEffect);
    }
    
    @Override
    public int flightDuration() {
        return this.impl.flightDuration();
    }
    
    static final class BuilderImpl implements Builder
    {
        private final List<FireworkExplosion> effects;
        private int duration;
        
        BuilderImpl() {
            this.effects = new ObjectArrayList<FireworkExplosion>();
            this.duration = 0;
        }
        
        @Override
        public Builder flightDuration(final int duration) {
            Preconditions.checkArgument(duration >= 0 && duration <= 255, "duration must be an unsigned byte ([%s, %s]), was %s", (Object)0, 255, duration);
            this.duration = duration;
            return this;
        }
        
        @Override
        public Builder addEffect(final FireworkEffect effect) {
            Preconditions.checkArgument(this.effects.size() + 1 <= 256, "Cannot have more than %s effects, had %s", 256, this.effects.size() + 1);
            this.effects.add(CraftMetaFirework.getExplosion(effect));
            return this;
        }
        
        @Override
        public Builder addEffects(final List<FireworkEffect> effects) {
            Preconditions.checkArgument(this.effects.size() + effects.size() <= 256, "Cannot have more than %s effects, had %s", 256, this.effects.size() + effects.size());
            MCUtil.addAndConvert(this.effects, (Collection<FireworkEffect>)effects, (Function<? super FireworkEffect, ?>)CraftMetaFirework::getExplosion);
            return this;
        }
        
        @Override
        public Fireworks build() {
            return new PaperFireworks(new net.minecraft.world.item.component.Fireworks(this.duration, new ObjectArrayList<FireworkExplosion>(this.effects)));
        }
    }
}
