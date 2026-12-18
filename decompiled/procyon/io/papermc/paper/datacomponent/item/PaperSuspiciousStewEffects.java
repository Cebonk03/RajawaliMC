// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.function.Consumer;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import io.papermc.paper.util.MCUtil;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import io.papermc.paper.potion.SuspiciousEffectEntry;
import java.util.List;
import org.bukkit.craftbukkit.util.Handleable;

record PaperSuspiciousStewEffects(net.minecraft.world.item.component.SuspiciousStewEffects impl) implements SuspiciousStewEffects, Handleable<net.minecraft.world.item.component.SuspiciousStewEffects> {
    @Override
    public net.minecraft.world.item.component.SuspiciousStewEffects getHandle() {
        return this.impl;
    }
    
    @Override
    public List<SuspiciousEffectEntry> effects() {
        return MCUtil.transformUnmodifiable((List<?>)this.impl.effects(), entry -> SuspiciousEffectEntry.create(CraftPotionEffectType.minecraftHolderToBukkit(entry.effect()), entry.duration()));
    }
    
    static final class BuilderImpl implements Builder
    {
        private final List<net.minecraft.world.item.component.SuspiciousStewEffects.Entry> effects;
        
        BuilderImpl() {
            this.effects = new ObjectArrayList<net.minecraft.world.item.component.SuspiciousStewEffects.Entry>();
        }
        
        @Override
        public Builder add(final SuspiciousEffectEntry entry) {
            this.effects.add(new net.minecraft.world.item.component.SuspiciousStewEffects.Entry(CraftPotionEffectType.bukkitToMinecraftHolder(entry.effect()), entry.duration()));
            return this;
        }
        
        @Override
        public Builder addAll(final Collection<SuspiciousEffectEntry> entries) {
            entries.forEach(this::add);
            return this;
        }
        
        @Override
        public SuspiciousStewEffects build() {
            if (this.effects.isEmpty()) {
                return new PaperSuspiciousStewEffects(net.minecraft.world.item.component.SuspiciousStewEffects.EMPTY);
            }
            return new PaperSuspiciousStewEffects(new net.minecraft.world.item.component.SuspiciousStewEffects(new ObjectArrayList<net.minecraft.world.item.component.SuspiciousStewEffects.Entry>(this.effects)));
        }
    }
}
