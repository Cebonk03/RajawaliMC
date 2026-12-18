// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.settings.impl;

import java.util.Locale;
import net.minecraft.world.entity.EntityType;
import com.universeprojects.settings.UniverseSetting;

public class ProjectileHitBox extends UniverseSetting
{
    @Override
    public void updateSettings() {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     3: invokeinterface java/util/List.iterator:()Ljava/util/Iterator;
        //     8: astore_1       
        //     9: aload_1        
        //    10: invokeinterface java/util/Iterator.hasNext:()Z
        //    15: ifeq            74
        //    18: aload_1        
        //    19: invokeinterface java/util/Iterator.next:()Ljava/lang/Object;
        //    24: checkcast       Ljava/lang/String;
        //    27: astore_2        /* boxConfig */
        //    28: aload_2         /* boxConfig */
        //    29: ldc             ";"
        //    31: invokevirtual   java/lang/String.split:(Ljava/lang/String;)[Ljava/lang/String;
        //    34: astore_3       
        //    35: aload_3        
        //    36: arraylength    
        //    37: iconst_4       
        //    38: if_icmplt       9
        //    41: aload_3        
        //    42: arraylength    
        //    43: iconst_5       
        //    44: if_icmple       50
        //    47: goto            9
        //    50: aload_3        
        //    51: iconst_0       
        //    52: aaload         
        //    53: getstatic       java/util/Locale.ROOT:Ljava/util/Locale;
        //    56: invokevirtual   java/lang/String.toLowerCase:(Ljava/util/Locale;)Ljava/lang/String;
        //    59: invokestatic    net/minecraft/world/entity/EntityType.byString:(Ljava/lang/String;)Ljava/util/Optional;
        //    62: aload_3        
        //    63: invokedynamic   BootstrapMethod #0, accept:([Ljava/lang/String;)Ljava/util/function/Consumer;
        //    68: invokevirtual   java/util/Optional.ifPresent:(Ljava/util/function/Consumer;)V
        //    71: goto            9
        //    74: return         
        //    StackMapTable: 00 03 FC 00 09 07 00 23 FD 00 28 07 00 2D 07 00 35 F8 00 17
        // 
        // The error that occurred was:
        // 
        // java.lang.NullPointerException: Cannot invoke "com.strobel.assembler.metadata.TypeReference.getSimpleType()" because the return value of "com.strobel.decompiler.ast.Variable.getType()" is null
        //     at com.strobel.decompiler.languages.java.ast.NameVariables.generateNameForVariable(NameVariables.java:252)
        //     at com.strobel.decompiler.languages.java.ast.NameVariables.assignNamesToVariables(NameVariables.java:185)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.nameVariables(AstMethodBodyBuilder.java:1482)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.populateVariables(AstMethodBodyBuilder.java:1411)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:210)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:93)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethodBody(AstBuilder.java:868)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethod(AstBuilder.java:761)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addTypeMembers(AstBuilder.java:638)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeCore(AstBuilder.java:605)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeNoCache(AstBuilder.java:195)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createType(AstBuilder.java:162)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addType(AstBuilder.java:137)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.buildAst(JavaLanguage.java:71)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.decompileType(JavaLanguage.java:59)
        //     at com.strobel.decompiler.DecompilerDriver.decompileType(DecompilerDriver.java:333)
        //     at com.strobel.decompiler.DecompilerDriver.decompileJar(DecompilerDriver.java:254)
        //     at com.strobel.decompiler.DecompilerDriver.main(DecompilerDriver.java:144)
        // 
        throw new IllegalStateException("An error occurred while decompiling this method.");
    }
}
