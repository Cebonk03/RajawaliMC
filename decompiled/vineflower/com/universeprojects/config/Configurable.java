package com.universeprojects.config;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface Configurable {
   String fullPath() default "_";

   String label() default "_";

   String comment() default "";

   String rec() default "";

   String shouldSkip() default "";
}
