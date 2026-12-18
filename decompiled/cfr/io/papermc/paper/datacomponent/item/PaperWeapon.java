/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import io.papermc.paper.datacomponent.item.Weapon;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperWeapon(net.minecraft.world.item.component.Weapon impl) implements Weapon,
Handleable<net.minecraft.world.item.component.Weapon>
{
    private static transient /* synthetic */ String dxjAJzEhDL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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

    static final class BuilderImpl
    implements Weapon.Builder {
        private int itemDamagePerAttack = 1;
        private float disableBlockingForSeconds;
        private static transient /* synthetic */ String FTCoEPGaTr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        @Override
        public Weapon.Builder itemDamagePerAttack(int damage) {
            Preconditions.checkArgument(damage >= 0, "damage must be non-negative, was %s", damage);
            this.itemDamagePerAttack = damage;
            return this;
        }

        @Override
        public Weapon.Builder disableBlockingForSeconds(float seconds) {
            Preconditions.checkArgument(seconds >= 0.0f, "seconds must be non-negative, was %s", (Object)Float.valueOf(seconds));
            this.disableBlockingForSeconds = seconds;
            return this;
        }

        @Override
        public Weapon build() {
            return new PaperWeapon(new net.minecraft.world.item.component.Weapon(this.itemDamagePerAttack, this.disableBlockingForSeconds));
        }
    }
}

