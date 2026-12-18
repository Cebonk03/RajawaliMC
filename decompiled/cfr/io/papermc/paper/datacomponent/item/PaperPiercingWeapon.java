/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.datacomponent.item.PiercingWeapon;
import java.util.Optional;
import net.kyori.adventure.key.Key;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.craftbukkit.util.Handleable;
import org.jspecify.annotations.Nullable;

public record PaperPiercingWeapon(net.minecraft.world.item.component.PiercingWeapon impl) implements PiercingWeapon,
Handleable<net.minecraft.world.item.component.PiercingWeapon>
{
    private static transient /* synthetic */ String opNWgPmhsv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.component.PiercingWeapon getHandle() {
        return this.impl;
    }

    @Override
    public boolean dealsKnockback() {
        return this.impl.dealsKnockback();
    }

    @Override
    public boolean dismounts() {
        return this.impl.dismounts();
    }

    @Override
    public @Nullable Key sound() {
        return this.impl.sound().map(Holder::value).map(SoundEvent::location).map(PaperAdventure::asAdventure).orElse(null);
    }

    @Override
    public @Nullable Key hitSound() {
        return this.impl.hitSound().map(Holder::value).map(SoundEvent::location).map(PaperAdventure::asAdventure).orElse(null);
    }

    static final class BuilderImpl
    implements PiercingWeapon.Builder {
        private boolean dealsKnockback = true;
        private boolean dismounts = false;
        private @Nullable Key sound = null;
        private @Nullable Key hitSound = null;
        private static transient /* synthetic */ String HEDbknfNVA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        @Override
        public PiercingWeapon.Builder dealsKnockback(boolean dealsKnockback) {
            this.dealsKnockback = dealsKnockback;
            return this;
        }

        @Override
        public PiercingWeapon.Builder dismounts(boolean dismounts) {
            this.dismounts = dismounts;
            return this;
        }

        @Override
        public PiercingWeapon.Builder sound(@Nullable Key sound) {
            this.sound = sound;
            return this;
        }

        @Override
        public PiercingWeapon.Builder hitSound(@Nullable Key sound) {
            this.hitSound = sound;
            return this;
        }

        @Override
        public PiercingWeapon build() {
            return new PaperPiercingWeapon(new net.minecraft.world.item.component.PiercingWeapon(this.dealsKnockback, this.dismounts, Optional.ofNullable(this.sound).map(PaperAdventure::resolveSound), Optional.ofNullable(this.hitSound).map(PaperAdventure::resolveSound)));
        }
    }
}

