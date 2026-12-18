/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.SuspiciousStewEffects;
import io.papermc.paper.potion.SuspiciousEffectEntry;
import io.papermc.paper.util.MCUtil;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import org.bukkit.craftbukkit.util.Handleable;
import org.jetbrains.annotations.Unmodifiable;

public record PaperSuspiciousStewEffects(net.minecraft.world.item.component.SuspiciousStewEffects impl) implements SuspiciousStewEffects,
Handleable<net.minecraft.world.item.component.SuspiciousStewEffects>
{
    private static transient /* synthetic */ String LTRfEwSxBx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.component.SuspiciousStewEffects getHandle() {
        return this.impl;
    }

    @Override
    public @Unmodifiable List<SuspiciousEffectEntry> effects() {
        return MCUtil.transformUnmodifiable(this.impl.effects(), entry -> SuspiciousEffectEntry.create(CraftPotionEffectType.minecraftHolderToBukkit(entry.effect()), entry.duration()));
    }

    static final class BuilderImpl
    implements SuspiciousStewEffects.Builder {
        private final List<SuspiciousStewEffects.Entry> effects = new ObjectArrayList<SuspiciousStewEffects.Entry>();
        private static transient /* synthetic */ String IvZLdZtMju = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        @Override
        public SuspiciousStewEffects.Builder add(SuspiciousEffectEntry entry) {
            this.effects.add(new SuspiciousStewEffects.Entry(CraftPotionEffectType.bukkitToMinecraftHolder(entry.effect()), entry.duration()));
            return this;
        }

        @Override
        public SuspiciousStewEffects.Builder addAll(Collection<SuspiciousEffectEntry> entries) {
            entries.forEach(this::add);
            return this;
        }

        @Override
        public SuspiciousStewEffects build() {
            if (this.effects.isEmpty()) {
                return new PaperSuspiciousStewEffects(net.minecraft.world.item.component.SuspiciousStewEffects.EMPTY);
            }
            return new PaperSuspiciousStewEffects(new net.minecraft.world.item.component.SuspiciousStewEffects(new ObjectArrayList<SuspiciousStewEffects.Entry>(this.effects)));
        }
    }
}

