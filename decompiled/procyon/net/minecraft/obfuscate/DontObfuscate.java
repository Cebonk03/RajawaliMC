// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.obfuscate;

import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;
import java.lang.annotation.ElementType;
import javax.annotation.meta.TypeQualifierDefault;

@TypeQualifierDefault({ ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.CLASS)
public @interface DontObfuscate {
}
