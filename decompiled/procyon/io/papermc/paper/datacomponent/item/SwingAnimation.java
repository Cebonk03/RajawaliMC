// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface SwingAnimation
{
    @Contract(value = "-> new", pure = true)
    default Builder swingAnimation() {
        return ItemComponentTypesBridge.bridge().swingAnimation();
    }
    
    @Contract(pure = true)
    Animation type();
    
    @Contract(pure = true)
    int duration();
    
    public enum Animation
    {
        NONE, 
        WHACK, 
        STAB;
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<SwingAnimation>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder type(final Animation p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder duration(final int p0);
    }
}
