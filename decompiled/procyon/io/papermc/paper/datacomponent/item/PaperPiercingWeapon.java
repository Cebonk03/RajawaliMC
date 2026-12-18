// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Optional;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.sounds.SoundEvent;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.kyori.adventure.key.Key;
import org.bukkit.craftbukkit.util.Handleable;

record PaperPiercingWeapon(net.minecraft.world.item.component.PiercingWeapon impl) implements PiercingWeapon, Handleable<net.minecraft.world.item.component.PiercingWeapon> {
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
    public Key sound() {
        return this.impl.sound().map((Function<? super Holder<SoundEvent>, ?>)Holder::value).map((Function<? super Object, ?>)SoundEvent::location).map((Function<? super Object, ? extends Key>)PaperAdventure::asAdventure).orElse(null);
    }
    
    @Override
    public Key hitSound() {
        return this.impl.hitSound().map((Function<? super Holder<SoundEvent>, ?>)Holder::value).map((Function<? super Object, ?>)SoundEvent::location).map((Function<? super Object, ? extends Key>)PaperAdventure::asAdventure).orElse(null);
    }
    
    static final class BuilderImpl implements Builder
    {
        private boolean dealsKnockback;
        private boolean dismounts;
        private Key sound;
        private Key hitSound;
        
        BuilderImpl() {
            this.dealsKnockback = true;
            this.dismounts = false;
            this.sound = null;
            this.hitSound = null;
        }
        
        @Override
        public Builder dealsKnockback(final boolean dealsKnockback) {
            this.dealsKnockback = dealsKnockback;
            return this;
        }
        
        @Override
        public Builder dismounts(final boolean dismounts) {
            this.dismounts = dismounts;
            return this;
        }
        
        @Override
        public Builder sound(final Key sound) {
            this.sound = sound;
            return this;
        }
        
        @Override
        public Builder hitSound(final Key sound) {
            this.hitSound = sound;
            return this;
        }
        
        @Override
        public PiercingWeapon build() {
            return new PaperPiercingWeapon(new net.minecraft.world.item.component.PiercingWeapon(this.dealsKnockback, this.dismounts, Optional.ofNullable(this.sound).map((Function<? super Key, ? extends Holder<SoundEvent>>)PaperAdventure::resolveSound), Optional.ofNullable(this.hitSound).map((Function<? super Key, ? extends Holder<SoundEvent>>)PaperAdventure::resolveSound)));
        }
    }
}
