// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.effect;

import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;

class SaturationMobEffect extends InstantenousMobEffect
{
    protected SaturationMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }
    
    @Override
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
        if (entity instanceof final Player player) {
            final int oldFoodLevel = player.getFoodData().foodLevel;
            final FoodLevelChangeEvent event = CraftEventFactory.callFoodLevelChangeEvent(player, amplifier + 1 + oldFoodLevel);
            if (!event.isCancelled()) {
                player.getFoodData().eat(event.getFoodLevel() - oldFoodLevel, 1.0f);
            }
            ((CraftPlayer)player.getBukkitEntity()).sendHealthUpdate();
        }
        return true;
    }
}
