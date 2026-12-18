// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.annotation;

import org.jetbrains.annotations.ApiStatus;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;

@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.METHOD, ElementType.CONSTRUCTOR })
@ApiStatus.Internal
public @interface DoNotUse {
}
