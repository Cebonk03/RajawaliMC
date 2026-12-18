// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.jetbrains.annotations.ApiStatus;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;
import java.lang.annotation.Documented;

@Documented
@Retention(RetentionPolicy.CLASS)
@Target({ ElementType.TYPE, ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.FIELD, ElementType.PACKAGE })
@ApiStatus.Internal
public @interface MinecraftExperimental {
    Requires value();
    
    @ApiStatus.Internal
    public enum Requires
    {
        TRADE_REBALANCE, 
        REDSTONE_EXPERIMENTS, 
        MINECART_IMPROVEMENTS;
    }
}
