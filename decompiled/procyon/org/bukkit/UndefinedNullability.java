// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.jetbrains.annotations.ApiStatus;
import java.lang.annotation.Documented;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;

@Retention(RetentionPolicy.CLASS)
@Documented
@Deprecated(since = "1.13.2")
@ApiStatus.Internal
public @interface UndefinedNullability {
    String value() default "";
}
