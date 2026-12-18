// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.config;

import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;

@Retention(RetentionPolicy.RUNTIME)
public @interface Configurable {
    String fullPath() default "_";
    
    String label() default "_";
    
    String comment() default "";
    
    String rec() default "";
    
    String shouldSkip() default "";
}
