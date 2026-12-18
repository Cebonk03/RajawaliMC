// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.bukkit.potion.PotionEffect;
import java.util.List;
import org.bukkit.Color;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface PotionContents
{
    @Contract(value = "-> new", pure = true)
    default Builder potionContents() {
        return ItemComponentTypesBridge.bridge().potionContents();
    }
    
    @Contract(pure = true)
    PotionType potion();
    
    @Contract(pure = true)
    Color customColor();
    
    @Contract(pure = true)
    List<PotionEffect> customEffects();
    
    @Contract(pure = true)
    String customName();
    
    @Contract(pure = true)
    List<PotionEffect> allEffects();
    
    @Contract(pure = true)
    Color computeEffectiveColor();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<PotionContents>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder potion(final PotionType p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder customColor(final Color p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder customName(final String p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addCustomEffect(final PotionEffect p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addCustomEffects(final List<PotionEffect> p0);
    }
}
