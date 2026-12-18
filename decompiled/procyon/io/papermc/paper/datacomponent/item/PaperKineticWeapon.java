// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Optional;
import com.google.common.base.Preconditions;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.kyori.adventure.key.Key;
import java.util.function.Function;
import org.bukkit.craftbukkit.util.Handleable;

record PaperKineticWeapon(net.minecraft.world.item.component.KineticWeapon impl) implements KineticWeapon, Handleable<net.minecraft.world.item.component.KineticWeapon> {
    private static net.minecraft.world.item.component.KineticWeapon.Condition toNms(final Condition api) {
        Label_0021: {
            if (!(api instanceof PaperKineticWeaponCondition)) {
                break Label_0021;
            }
            final PaperKineticWeaponCondition paperKineticWeaponCondition = (PaperKineticWeaponCondition)api;
            try {
                final net.minecraft.world.item.component.KineticWeapon.Condition cond = paperKineticWeaponCondition.impl();
                return cond;
                throw new UnsupportedOperationException("Could not decode " + String.valueOf(api));
            }
            catch (final Throwable cause) {
                throw new MatchException(cause.toString(), cause);
            }
        }
    }
    
    @Override
    public net.minecraft.world.item.component.KineticWeapon getHandle() {
        return this.impl;
    }
    
    @Override
    public int contactCooldownTicks() {
        return this.impl.contactCooldownTicks();
    }
    
    @Override
    public int delayTicks() {
        return this.impl.delayTicks();
    }
    
    @Override
    public Condition dismountConditions() {
        return this.impl.dismountConditions().map((Function<? super net.minecraft.world.item.component.KineticWeapon.Condition, ? extends Condition>)PaperKineticWeaponCondition::new).orElse(null);
    }
    
    @Override
    public Condition knockbackConditions() {
        return this.impl.knockbackConditions().map((Function<? super net.minecraft.world.item.component.KineticWeapon.Condition, ? extends Condition>)PaperKineticWeaponCondition::new).orElse(null);
    }
    
    @Override
    public Condition damageConditions() {
        return this.impl.damageConditions().map((Function<? super net.minecraft.world.item.component.KineticWeapon.Condition, ? extends Condition>)PaperKineticWeaponCondition::new).orElse(null);
    }
    
    @Override
    public float forwardMovement() {
        return this.impl.forwardMovement();
    }
    
    @Override
    public float damageMultiplier() {
        return this.impl.damageMultiplier();
    }
    
    @Override
    public Key sound() {
        return this.impl.sound().map((Function<? super Holder<SoundEvent>, ?>)Holder::value).map((Function<? super Object, ?>)SoundEvent::location).map((Function<? super Object, ? extends Key>)PaperAdventure::asAdventure).orElse(null);
    }
    
    @Override
    public Key hitSound() {
        return this.impl.hitSound().map((Function<? super Holder<SoundEvent>, ?>)Holder::value).map((Function<? super Object, ?>)SoundEvent::location).map((Function<? super Object, ? extends Key>)PaperAdventure::asAdventure).orElse(null);
    }
    
    record PaperKineticWeaponCondition(net.minecraft.world.item.component.KineticWeapon.Condition impl) implements Condition, Handleable<net.minecraft.world.item.component.KineticWeapon.Condition> {
        @Override
        public net.minecraft.world.item.component.KineticWeapon.Condition getHandle() {
            return this.impl;
        }
        
        @Override
        public int maxDurationTicks() {
            return this.impl.maxDurationTicks();
        }
        
        @Override
        public float minSpeed() {
            return this.impl.minSpeed();
        }
        
        @Override
        public float minRelativeSpeed() {
            return this.impl.minRelativeSpeed();
        }
    }
    
    static final class BuilderImpl implements Builder
    {
        private int contactCooldownTicks;
        private int delayTicks;
        private net.minecraft.world.item.component.KineticWeapon.Condition dismountConditions;
        private net.minecraft.world.item.component.KineticWeapon.Condition knockbackConditions;
        private net.minecraft.world.item.component.KineticWeapon.Condition damageConditions;
        private Key sound;
        private Key hitSound;
        private float damageMultiplier;
        private float forwardMovement;
        
        BuilderImpl() {
            this.contactCooldownTicks = 10;
            this.delayTicks = 0;
            this.sound = null;
            this.hitSound = null;
            this.damageMultiplier = 1.0f;
            this.forwardMovement = 0.0f;
        }
        
        @Override
        public Builder contactCooldownTicks(final int ticks) {
            Preconditions.checkArgument(ticks >= 0, (Object)"contactCooldownTicks must be non-negative");
            this.contactCooldownTicks = ticks;
            return this;
        }
        
        @Override
        public Builder delayTicks(final int ticks) {
            Preconditions.checkArgument(ticks >= 0, (Object)"delayTicks must be non-negative");
            this.delayTicks = ticks;
            return this;
        }
        
        @Override
        public Builder dismountConditions(final Condition condition) {
            this.dismountConditions = ((condition == null) ? null : PaperKineticWeapon.toNms(condition));
            return this;
        }
        
        @Override
        public Builder knockbackConditions(final Condition condition) {
            this.knockbackConditions = ((condition == null) ? null : PaperKineticWeapon.toNms(condition));
            return this;
        }
        
        @Override
        public Builder damageConditions(final Condition condition) {
            this.damageConditions = ((condition == null) ? null : PaperKineticWeapon.toNms(condition));
            return this;
        }
        
        @Override
        public Builder damageMultiplier(final float damageMultiplier) {
            this.damageMultiplier = damageMultiplier;
            return this;
        }
        
        @Override
        public Builder forwardMovement(final float forwardMovement) {
            this.forwardMovement = forwardMovement;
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
        public KineticWeapon build() {
            return new PaperKineticWeapon(new net.minecraft.world.item.component.KineticWeapon(this.contactCooldownTicks, this.delayTicks, Optional.ofNullable(this.dismountConditions), Optional.ofNullable(this.knockbackConditions), Optional.ofNullable(this.damageConditions), this.forwardMovement, this.damageMultiplier, Optional.ofNullable(this.sound).map((Function<? super Key, ? extends Holder<SoundEvent>>)PaperAdventure::resolveSound), Optional.ofNullable(this.hitSound).map((Function<? super Key, ? extends Holder<SoundEvent>>)PaperAdventure::resolveSound)));
        }
    }
}
