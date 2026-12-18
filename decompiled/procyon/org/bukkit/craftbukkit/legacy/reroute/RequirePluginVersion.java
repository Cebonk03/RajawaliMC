// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy.reroute;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;

@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.METHOD, ElementType.TYPE })
public @interface RequirePluginVersion {
    String value() default "";
    
    String minInclusive() default "";
    
    String maxInclusive() default "";
}
