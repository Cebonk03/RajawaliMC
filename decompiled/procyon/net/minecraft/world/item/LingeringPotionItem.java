// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.Position;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class LingeringPotionItem extends ThrowablePotionItem
{
    public LingeringPotionItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final InteractionResult wrapper = super.use(level, player, hand);
        if (wrapper instanceof InteractionResult.Fail) {
            return wrapper;
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LINGERING_POTION_THROW, SoundSource.NEUTRAL, 0.5f, 0.4f / (level.getRandom().nextFloat() * 0.4f + 0.8f));
        return wrapper;
    }
    
    @Override
    protected AbstractThrownPotion createPotion(final ServerLevel level, final LivingEntity entity, final ItemStack stack) {
        return new ThrownLingeringPotion(level, entity, stack);
    }
    
    @Override
    protected AbstractThrownPotion createPotion(final Level level, final Position position, final ItemStack stack) {
        return new ThrownLingeringPotion(level, position.x(), position.y(), position.z(), stack);
    }
}
