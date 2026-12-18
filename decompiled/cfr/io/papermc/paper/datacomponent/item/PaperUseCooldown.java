/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.datacomponent.item.UseCooldown;
import java.util.Optional;
import net.kyori.adventure.key.Key;
import net.minecraft.resources.Identifier;
import org.bukkit.craftbukkit.util.Handleable;
import org.jspecify.annotations.Nullable;

public record PaperUseCooldown(net.minecraft.world.item.component.UseCooldown impl) implements UseCooldown,
Handleable<net.minecraft.world.item.component.UseCooldown>
{
    private static transient /* synthetic */ String hKSpOUyskW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.component.UseCooldown getHandle() {
        return this.impl;
    }

    @Override
    public float seconds() {
        return this.impl.seconds();
    }

    @Override
    public @Nullable Key cooldownGroup() {
        return this.impl.cooldownGroup().map(PaperAdventure::asAdventure).orElse(null);
    }

    static final class BuilderImpl
    implements UseCooldown.Builder {
        private final float seconds;
        private Optional<Identifier> cooldownGroup = Optional.empty();
        private static transient /* synthetic */ String hCDvrNCEmK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl(float seconds) {
            this.seconds = seconds;
        }

        @Override
        public UseCooldown.Builder cooldownGroup(@Nullable Key key) {
            this.cooldownGroup = Optional.ofNullable(key).map(PaperAdventure::asVanilla);
            return this;
        }

        @Override
        public UseCooldown build() {
            return new PaperUseCooldown(new net.minecraft.world.item.component.UseCooldown(this.seconds, this.cooldownGroup));
        }
    }
}

