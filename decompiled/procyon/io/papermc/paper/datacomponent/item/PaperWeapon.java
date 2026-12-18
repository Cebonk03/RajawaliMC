// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.util.Handleable;

record PaperWeapon(net.minecraft.world.item.component.Weapon impl) implements Weapon, Handleable<net.minecraft.world.item.component.Weapon> {
    @Override
    public net.minecraft.world.item.component.Weapon getHandle() {
        return this.impl;
    }
    
    @Override
    public int itemDamagePerAttack() {
        return this.impl.itemDamagePerAttack();
    }
    
    @Override
    public float disableBlockingForSeconds() {
        return this.impl.disableBlockingForSeconds();
    }
    
    static final class BuilderImpl implements Builder
    {
        private int itemDamagePerAttack;
        private float disableBlockingForSeconds;
        
        BuilderImpl() {
            this.itemDamagePerAttack = 1;
        }
        
        @Override
        public Builder itemDamagePerAttack(final int damage) {
            Preconditions.checkArgument(damage >= 0, "damage must be non-negative, was %s", damage);
            this.itemDamagePerAttack = damage;
            return this;
        }
        
        @Override
        public Builder disableBlockingForSeconds(final float seconds) {
            Preconditions.checkArgument(seconds >= 0.0f, "seconds must be non-negative, was %s", (Object)seconds);
            this.disableBlockingForSeconds = seconds;
            return this;
        }
        
        @Override
        public Weapon build() {
            return new PaperWeapon(new net.minecraft.world.item.component.Weapon(this.itemDamagePerAttack, this.disableBlockingForSeconds));
        }
    }
}
