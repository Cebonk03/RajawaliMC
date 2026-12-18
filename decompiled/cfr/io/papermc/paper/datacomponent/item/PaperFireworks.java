/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import io.papermc.paper.datacomponent.item.Fireworks;
import io.papermc.paper.util.MCUtil;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.world.item.component.FireworkExplosion;
import org.bukkit.FireworkEffect;
import org.bukkit.craftbukkit.inventory.CraftMetaFirework;
import org.bukkit.craftbukkit.util.Handleable;
import org.jetbrains.annotations.Unmodifiable;

public record PaperFireworks(net.minecraft.world.item.component.Fireworks impl) implements Fireworks,
Handleable<net.minecraft.world.item.component.Fireworks>
{
    private static transient /* synthetic */ String kxlyJTaaeq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.component.Fireworks getHandle() {
        return this.impl;
    }

    @Override
    public @Unmodifiable List<FireworkEffect> effects() {
        return MCUtil.transformUnmodifiable(this.impl.explosions(), CraftMetaFirework::getEffect);
    }

    @Override
    public int flightDuration() {
        return this.impl.flightDuration();
    }

    static final class BuilderImpl
    implements Fireworks.Builder {
        private final List<FireworkExplosion> effects = new ObjectArrayList<FireworkExplosion>();
        private int duration = 0;
        private static transient /* synthetic */ String tTrDCywmSH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        @Override
        public Fireworks.Builder flightDuration(int duration) {
            Preconditions.checkArgument(duration >= 0 && duration <= 255, "duration must be an unsigned byte ([%s, %s]), was %s", (Object)0, (Object)255, (Object)duration);
            this.duration = duration;
            return this;
        }

        @Override
        public Fireworks.Builder addEffect(FireworkEffect effect) {
            Preconditions.checkArgument(this.effects.size() + 1 <= 256, "Cannot have more than %s effects, had %s", 256, this.effects.size() + 1);
            this.effects.add(CraftMetaFirework.getExplosion(effect));
            return this;
        }

        @Override
        public Fireworks.Builder addEffects(List<FireworkEffect> effects) {
            Preconditions.checkArgument(this.effects.size() + effects.size() <= 256, "Cannot have more than %s effects, had %s", 256, this.effects.size() + effects.size());
            MCUtil.addAndConvert(this.effects, effects, CraftMetaFirework::getExplosion);
            return this;
        }

        @Override
        public Fireworks build() {
            return new PaperFireworks(new net.minecraft.world.item.component.Fireworks(this.duration, new ObjectArrayList<FireworkExplosion>(this.effects)));
        }
    }
}

