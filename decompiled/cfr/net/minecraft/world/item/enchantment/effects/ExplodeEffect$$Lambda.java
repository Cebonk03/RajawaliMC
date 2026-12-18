/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function12;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.ExplodeEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

final class ExplodeEffect$$Lambda
implements Function12 {
    private static transient /* synthetic */ String JHJtxPpcyh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ExplodeEffect$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9, Object object10, Object object11, Object object12) {
        return new ExplodeEffect((Boolean)object, (Optional)object2, (Optional)object3, (Optional)object4, (Vec3)object5, (LevelBasedValue)object6, (Boolean)object7, (Level.ExplosionInteraction)object8, (ParticleOptions)object9, (ParticleOptions)object10, (WeightedList)object11, (Holder)object12);
    }
}

