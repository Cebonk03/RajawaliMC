// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.Level;

public class GlowInkSacItem extends Item implements SignApplicator
{
    public GlowInkSacItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public boolean tryApplyToSign(final Level level, final SignBlockEntity sign, final boolean isFront, final Player player) {
        if (sign.updateText(signText -> signText.setHasGlowingText(true), isFront)) {
            level.playSound(null, sign.getBlockPos(), SoundEvents.GLOW_INK_SAC_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
            return true;
        }
        return false;
    }
}
