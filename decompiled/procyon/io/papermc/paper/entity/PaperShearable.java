// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.sound.Sound;

public interface PaperShearable extends Shearable
{
    net.minecraft.world.entity.Shearable getHandle();
    
    default boolean readyToBeSheared() {
        return this.getHandle().readyForShearing();
    }
    
    default void shear(@NotNull final Sound.Source source) {
        final Level level = this.getHandle().level();
        if (level instanceof final ServerLevel serverLevel) {
            this.getHandle().shear(serverLevel, PaperAdventure.asVanilla(source), new ItemStack(Items.SHEARS));
        }
    }
}
