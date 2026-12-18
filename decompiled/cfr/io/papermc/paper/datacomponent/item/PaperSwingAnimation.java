/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import io.papermc.paper.datacomponent.item.SwingAnimation;
import net.minecraft.world.item.SwingAnimationType;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperSwingAnimation(net.minecraft.world.item.component.SwingAnimation impl) implements SwingAnimation,
Handleable<net.minecraft.world.item.component.SwingAnimation>
{
    private static transient /* synthetic */ String bCWQldETTz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.component.SwingAnimation getHandle() {
        return this.impl;
    }

    @Override
    public SwingAnimation.Animation type() {
        return SwingAnimation.Animation.valueOf(this.impl.type().name());
    }

    @Override
    public int duration() {
        return this.impl.duration();
    }

    static final class BuilderImpl
    implements SwingAnimation.Builder {
        private SwingAnimationType type = net.minecraft.world.item.component.SwingAnimation.DEFAULT.type();
        private int duration = net.minecraft.world.item.component.SwingAnimation.DEFAULT.duration();
        private static transient /* synthetic */ String EKpceWQUYK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        @Override
        public SwingAnimation.Builder type(SwingAnimation.Animation type) {
            this.type = SwingAnimationType.valueOf(type.name());
            return this;
        }

        @Override
        public SwingAnimation.Builder duration(int duration) {
            Preconditions.checkArgument(duration > 0, "duration must be positive");
            this.duration = duration;
            return this;
        }

        @Override
        public SwingAnimation build() {
            return new PaperSwingAnimation(new net.minecraft.world.item.component.SwingAnimation(this.type, this.duration));
        }
    }
}

