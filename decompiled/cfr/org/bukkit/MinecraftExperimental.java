/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.jetbrains.annotations.ApiStatus;

@Documented
@Retention(value=RetentionPolicy.CLASS)
@Target(value={ElementType.TYPE, ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.FIELD, ElementType.PACKAGE})
@ApiStatus.Internal
public @interface MinecraftExperimental {
    public Requires value();

    @ApiStatus.Internal
    public static enum Requires {
        TRADE_REBALANCE,
        REDSTONE_EXPERIMENTS,
        MINECART_IMPROVEMENTS;

    }
}

