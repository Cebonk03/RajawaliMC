// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Type;
import net.minecraft.util.Util;
import java.util.function.Function;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import java.util.Optional;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class EntitySpawnerItemVariantComponentFix extends DataFix
{
    public EntitySpawnerItemVariantComponentFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    public final TypeRewriteRule makeRule() {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     1: invokevirtual   net/minecraft/util/datafix/fixes/EntitySpawnerItemVariantComponentFix.getInputSchema:()Lcom/mojang/datafixers/schemas/Schema;
        //     4: getstatic       net/minecraft/util/datafix/fixes/References.ITEM_STACK:Lcom/mojang/datafixers/DSL$TypeReference;
        //     7: invokevirtual   com/mojang/datafixers/schemas/Schema.getType:(Lcom/mojang/datafixers/DSL$TypeReference;)Lcom/mojang/datafixers/types/Type;
        //    10: astore_1        /* type */
        //    11: ldc             "id"
        //    13: getstatic       net/minecraft/util/datafix/fixes/References.ITEM_NAME:Lcom/mojang/datafixers/DSL$TypeReference;
        //    16: invokeinterface com/mojang/datafixers/DSL$TypeReference.typeName:()Ljava/lang/String;
        //    21: invokestatic    net/minecraft/util/datafix/schemas/NamespacedSchema.namespacedString:()Lcom/mojang/datafixers/types/Type;
        //    24: invokestatic    com/mojang/datafixers/DSL.named:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //    27: invokestatic    com/mojang/datafixers/DSL.fieldFinder:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/OpticFinder;
        //    30: astore_2        /* opticFinder */
        //    31: aload_1         /* type */
        //    32: ldc             "components"
        //    34: invokevirtual   com/mojang/datafixers/types/Type.findField:(Ljava/lang/String;)Lcom/mojang/datafixers/OpticFinder;
        //    37: astore_3        /* opticFinder1 */
        //    38: aload_0         /* this */
        //    39: ldc             "ItemStack bucket_entity_data variants to separate components"
        //    41: aload_1         /* type */
        //    42: aload_2         /* opticFinder */
        //    43: aload_3         /* opticFinder1 */
        //    44: invokedynamic   BootstrapMethod #0, apply:(Lcom/mojang/datafixers/OpticFinder;Lcom/mojang/datafixers/OpticFinder;)Ljava/util/function/Function;
        //    49: invokevirtual   net/minecraft/util/datafix/fixes/EntitySpawnerItemVariantComponentFix.fixTypeEverywhereTyped:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;Ljava/util/function/Function;)Lcom/mojang/datafixers/TypeRewriteRule;
        //    52: areturn        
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
    
    private static String getBaseColor(final int variant) {
        return ExtraDataFixUtils.dyeColorIdToName(variant >> 16 & 0xFF);
    }
    
    private static String getPatternColor(final int variant) {
        return ExtraDataFixUtils.dyeColorIdToName(variant >> 24 & 0xFF);
    }
    
    private static String getPattern(final int variant) {
        return switch (variant & 0xFFFF) {
            case 1 -> "flopper";
            case 256 -> "sunstreak";
            case 257 -> "stripey";
            case 512 -> "snooper";
            case 513 -> "glitter";
            case 768 -> "dasher";
            case 769 -> "blockfish";
            case 1024 -> "brinely";
            case 1025 -> "betty";
            case 1280 -> "spotty";
            case 1281 -> "clayfish";
            default -> "kob";
        };
    }
    
    private static <T> Dynamic<T> fixTropicalFishBucket(final Dynamic<T> data, final Dynamic<T> entityData) {
        final Optional<Number> optional = entityData.get("BucketVariantTag").asNumber().result();
        if (optional.isEmpty()) {
            return data;
        }
        final int i = optional.get().intValue();
        final String pattern = getPattern(i);
        final String baseColor = getBaseColor(i);
        final String patternColor = getPatternColor(i);
        return data.update("minecraft:bucket_entity_data", dynamic -> dynamic.remove("BucketVariantTag")).set("minecraft:tropical_fish/pattern", data.createString(pattern)).set("minecraft:tropical_fish/base_color", data.createString(baseColor)).set("minecraft:tropical_fish/pattern_color", data.createString(patternColor));
    }
    
    private static <T> Dynamic<T> fixAxolotlBucket(final Dynamic<T> data, final Dynamic<T> entityData) {
        final Optional<Number> optional = entityData.get("Variant").asNumber().result();
        if (optional.isEmpty()) {
            return data;
        }
        final String string = switch (optional.get().intValue()) {
            case 1 -> "wild";
            case 2 -> "gold";
            case 3 -> "cyan";
            case 4 -> "blue";
            default -> "lucy";
        };
        return data.update("minecraft:bucket_entity_data", dynamic -> dynamic.remove("Variant")).set("minecraft:axolotl/variant", data.createString(string));
    }
    
    private static <T> Dynamic<T> fixSalmonBucket(final Dynamic<T> data, final Dynamic<T> entityData) {
        final Optional<Dynamic<T>> optional = entityData.get("type").result();
        return optional.isEmpty() ? data : data.update("minecraft:bucket_entity_data", dynamic -> dynamic.remove("type")).set("minecraft:salmon/size", optional.get());
    }
    
    private static <T> Dynamic<T> fixPainting(Dynamic<T> data) {
        final Optional<Dynamic<T>> optional = data.get("minecraft:entity_data").result();
        if (optional.isEmpty()) {
            return data;
        }
        if (optional.get().get("id").asString().result().filter(string -> string.equals("minecraft:painting")).isEmpty()) {
            return data;
        }
        final Optional<Dynamic<T>> optional2 = optional.get().get("variant").result();
        final Dynamic<T> dynamic = optional.get().remove("variant");
        if (dynamic.remove("id").equals(dynamic.emptyMap())) {
            data = data.remove("minecraft:entity_data");
        }
        else {
            data = data.set("minecraft:entity_data", dynamic);
        }
        if (optional2.isPresent()) {
            data = data.set("minecraft:painting/variant", optional2.get());
        }
        return data;
    }
    
    @FunctionalInterface
    interface Fixer extends Function<Typed<?>, Typed<?>>
    {
        default Typed<?> apply(final Typed<?> data) {
            return (Typed<?>)data.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixRemainder);
        }
        
        default <T> Dynamic<T> fixRemainder(final Dynamic<T> data) {
            return data.get("minecraft:bucket_entity_data").result().map(dynamic -> this.fixRemainder(data, (Dynamic<Object>)dynamic)).orElse(data);
        }
        
         <T> Dynamic<T> fixRemainder(final Dynamic<T> p0, final Dynamic<T> p1);
    }
}
