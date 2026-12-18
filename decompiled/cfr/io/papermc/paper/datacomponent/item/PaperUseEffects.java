/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import io.papermc.paper.datacomponent.item.UseEffects;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperUseEffects(net.minecraft.world.item.component.UseEffects impl) implements UseEffects,
Handleable<net.minecraft.world.item.component.UseEffects>
{
    private static transient /* synthetic */ String wxLrBmTqIW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.component.UseEffects getHandle() {
        return this.impl;
    }

    @Override
    public boolean canSprint() {
        return this.impl.canSprint();
    }

    @Override
    public boolean interactVibrations() {
        return this.impl.interactVibrations();
    }

    @Override
    public float speedMultiplier() {
        return this.impl.speedMultiplier();
    }

    static final class BuilderImpl
    implements UseEffects.Builder {
        private boolean canSprint = net.minecraft.world.item.component.UseEffects.DEFAULT.canSprint();
        private boolean interactVibrations = net.minecraft.world.item.component.UseEffects.DEFAULT.interactVibrations();
        private float speedMultiplier = net.minecraft.world.item.component.UseEffects.DEFAULT.speedMultiplier();
        private static transient /* synthetic */ String fvInXgutEK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        @Override
        public UseEffects.Builder canSprint(boolean canSprint) {
            this.canSprint = canSprint;
            return this;
        }

        @Override
        public UseEffects.Builder interactVibrations(boolean interactVibrations) {
            this.interactVibrations = interactVibrations;
            return this;
        }

        @Override
        public UseEffects.Builder speedMultiplier(float speedMultiplier) {
            Preconditions.checkArgument(speedMultiplier >= 0.0f && speedMultiplier <= 1.0f, "speedMultiplier must be between 0.0 and 1.0 (inclusive)");
            this.speedMultiplier = speedMultiplier;
            return this;
        }

        @Override
        public UseEffects build() {
            return new PaperUseEffects(new net.minecraft.world.item.component.UseEffects(this.canSprint, this.interactVibrations, this.speedMultiplier));
        }
    }
}

