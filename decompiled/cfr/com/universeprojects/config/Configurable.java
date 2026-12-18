/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.config;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(value=RetentionPolicy.RUNTIME)
public @interface Configurable {
    public String fullPath() default "_";

    public String label() default "_";

    public String comment() default "";

    public String rec() default "";

    public String shouldSkip() default "";
}

