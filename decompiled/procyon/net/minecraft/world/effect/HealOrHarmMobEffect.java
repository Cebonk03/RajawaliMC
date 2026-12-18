// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import io.papermc.paper.event.entity.EntityEffectTickEvent;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;

class HealOrHarmMobEffect extends InstantenousMobEffect
{
    private final boolean isHarm;
    
    public HealOrHarmMobEffect(final MobEffectCategory category, final int color, final boolean isHarm) {
        super(category, color);
        this.isHarm = isHarm;
    }
    
    @Override
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
        if (this.isHarm == entity.isInvertedHealAndHarm()) {
            entity.heal((float)Math.max(4 << amplifier, 0), EntityRegainHealthEvent.RegainReason.MAGIC);
        }
        else {
            entity.hurtServer(level, entity.damageSources().magic(), (float)(6 << amplifier));
        }
        return true;
    }
    
    @Override
    public void applyInstantenousEffect(final ServerLevel level, final Entity source, final Entity indirectSource, final LivingEntity entity, final int amplifier, final double health) {
        if (!new EntityEffectTickEvent(entity.getBukkitLivingEntity(), CraftPotionEffectType.minecraftToBukkit(this), amplifier).callEvent()) {
            return;
        }
        if (this.isHarm == entity.isInvertedHealAndHarm()) {
            final int i = (int)(health * (4 << amplifier) + 0.5);
            entity.heal((float)i, EntityRegainHealthEvent.RegainReason.MAGIC);
        }
        else {
            final int i = (int)(health * (6 << amplifier) + 0.5);
            if (source == null) {
                entity.hurtServer(level, entity.damageSources().magic(), (float)i);
            }
            else {
                entity.hurtServer(level, entity.damageSources().indirectMagic(source, indirectSource), (float)i);
            }
        }
    }
}
