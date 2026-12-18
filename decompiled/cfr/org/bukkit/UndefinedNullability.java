/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import org.jetbrains.annotations.ApiStatus;

@Retention(value=RetentionPolicy.CLASS)
@Documented
@Deprecated(since="1.13.2")
@ApiStatus.Internal
public @interface UndefinedNullability {
    public String value() default "";
}

