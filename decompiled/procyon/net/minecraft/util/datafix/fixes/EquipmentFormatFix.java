// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.util.Pair;
import java.util.function.Function;
import com.mojang.serialization.DynamicOps;
import java.util.function.Predicate;
import java.util.List;
import com.mojang.datafixers.util.Unit;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class EquipmentFormatFix extends DataFix
{
    public EquipmentFormatFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> typeRaw = this.getInputSchema().getTypeRaw(References.ITEM_STACK);
        final Type<?> typeRaw2 = this.getOutputSchema().getTypeRaw(References.ITEM_STACK);
        final OpticFinder<?> opticFinder = typeRaw.findField("id");
        return this.fix(typeRaw, typeRaw2, opticFinder);
    }
    
    private <ItemStackOld, ItemStackNew> TypeRewriteRule fix(final Type<ItemStackOld> oldItemStackType, final Type<ItemStackNew> newItemStackType, final OpticFinder<?> optic) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     3: invokeinterface com/mojang/datafixers/DSL$TypeReference.typeName:()Ljava/lang/String;
        //     8: ldc             "ArmorItems"
        //    10: aload_1         /* oldItemStackType */
        //    11: invokestatic    com/mojang/datafixers/DSL.list:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/List$ListType;
        //    14: invokestatic    com/mojang/datafixers/DSL.field:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/Tag$TagType;
        //    17: invokestatic    com/mojang/datafixers/DSL.optional:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //    20: ldc             "HandItems"
        //    22: aload_1         /* oldItemStackType */
        //    23: invokestatic    com/mojang/datafixers/DSL.list:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/List$ListType;
        //    26: invokestatic    com/mojang/datafixers/DSL.field:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/Tag$TagType;
        //    29: invokestatic    com/mojang/datafixers/DSL.optional:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //    32: ldc             "body_armor_item"
        //    34: aload_1         /* oldItemStackType */
        //    35: invokestatic    com/mojang/datafixers/DSL.field:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/Tag$TagType;
        //    38: invokestatic    com/mojang/datafixers/DSL.optional:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //    41: ldc             "saddle"
        //    43: aload_1         /* oldItemStackType */
        //    44: invokestatic    com/mojang/datafixers/DSL.field:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/Tag$TagType;
        //    47: invokestatic    com/mojang/datafixers/DSL.optional:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //    50: invokestatic    com/mojang/datafixers/DSL.and:(Lcom/mojang/datafixers/types/Type;Lcom/mojang/datafixers/types/Type;Lcom/mojang/datafixers/types/Type;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //    53: invokestatic    com/mojang/datafixers/DSL.named:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //    56: astore          type
        //    58: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY_EQUIPMENT:Lcom/mojang/datafixers/DSL$TypeReference;
        //    61: invokeinterface com/mojang/datafixers/DSL$TypeReference.typeName:()Ljava/lang/String;
        //    66: ldc             "equipment"
        //    68: ldc             "mainhand"
        //    70: aload_2         /* newItemStackType */
        //    71: invokestatic    com/mojang/datafixers/DSL.field:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/Tag$TagType;
        //    74: invokestatic    com/mojang/datafixers/DSL.optional:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //    77: ldc             "offhand"
        //    79: aload_2         /* newItemStackType */
        //    80: invokestatic    com/mojang/datafixers/DSL.field:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/Tag$TagType;
        //    83: invokestatic    com/mojang/datafixers/DSL.optional:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //    86: ldc             "feet"
        //    88: aload_2         /* newItemStackType */
        //    89: invokestatic    com/mojang/datafixers/DSL.field:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/Tag$TagType;
        //    92: invokestatic    com/mojang/datafixers/DSL.optional:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //    95: ldc             "legs"
        //    97: aload_2         /* newItemStackType */
        //    98: invokestatic    com/mojang/datafixers/DSL.field:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/Tag$TagType;
        //   101: invokestatic    com/mojang/datafixers/DSL.optional:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //   104: ldc             "chest"
        //   106: aload_2         /* newItemStackType */
        //   107: invokestatic    com/mojang/datafixers/DSL.field:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/Tag$TagType;
        //   110: invokestatic    com/mojang/datafixers/DSL.optional:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //   113: ldc             "head"
        //   115: aload_2         /* newItemStackType */
        //   116: invokestatic    com/mojang/datafixers/DSL.field:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/Tag$TagType;
        //   119: invokestatic    com/mojang/datafixers/DSL.optional:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //   122: ldc             "body"
        //   124: aload_2         /* newItemStackType */
        //   125: invokestatic    com/mojang/datafixers/DSL.field:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/Tag$TagType;
        //   128: invokestatic    com/mojang/datafixers/DSL.optional:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //   131: ldc             "saddle"
        //   133: aload_2         /* newItemStackType */
        //   134: invokestatic    com/mojang/datafixers/DSL.field:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/Tag$TagType;
        //   137: invokestatic    com/mojang/datafixers/DSL.optional:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //   140: invokestatic    com/mojang/datafixers/DSL.remainderType:()Lcom/mojang/datafixers/types/Type;
        //   143: invokestatic    com/mojang/datafixers/DSL.and:(Lcom/mojang/datafixers/types/Type;Lcom/mojang/datafixers/types/Type;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //   146: invokestatic    com/mojang/datafixers/DSL.and:(Lcom/mojang/datafixers/types/Type;Lcom/mojang/datafixers/types/Type;Lcom/mojang/datafixers/types/Type;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //   149: invokestatic    com/mojang/datafixers/DSL.and:(Lcom/mojang/datafixers/types/Type;Lcom/mojang/datafixers/types/Type;Lcom/mojang/datafixers/types/Type;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //   152: invokestatic    com/mojang/datafixers/DSL.field:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/templates/Tag$TagType;
        //   155: invokestatic    com/mojang/datafixers/DSL.optional:(Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //   158: invokestatic    com/mojang/datafixers/DSL.named:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;)Lcom/mojang/datafixers/types/Type;
        //   161: astore          type1
        //   163: aload           type
        //   165: aload_0         /* this */
        //   166: invokevirtual   net/minecraft/util/datafix/fixes/EquipmentFormatFix.getInputSchema:()Lcom/mojang/datafixers/schemas/Schema;
        //   169: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY_EQUIPMENT:Lcom/mojang/datafixers/DSL$TypeReference;
        //   172: invokevirtual   com/mojang/datafixers/schemas/Schema.getType:(Lcom/mojang/datafixers/DSL$TypeReference;)Lcom/mojang/datafixers/types/Type;
        //   175: invokevirtual   com/mojang/datafixers/types/Type.equals:(Ljava/lang/Object;)Z
        //   178: ifne            191
        //   181: new             Ljava/lang/IllegalStateException;
        //   184: dup            
        //   185: ldc             "Input entity_equipment type does not match expected"
        //   187: invokespecial   java/lang/IllegalStateException.<init>:(Ljava/lang/String;)V
        //   190: athrow         
        //   191: aload           type1
        //   193: aload_0         /* this */
        //   194: invokevirtual   net/minecraft/util/datafix/fixes/EquipmentFormatFix.getOutputSchema:()Lcom/mojang/datafixers/schemas/Schema;
        //   197: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY_EQUIPMENT:Lcom/mojang/datafixers/DSL$TypeReference;
        //   200: invokevirtual   com/mojang/datafixers/schemas/Schema.getType:(Lcom/mojang/datafixers/DSL$TypeReference;)Lcom/mojang/datafixers/types/Type;
        //   203: invokevirtual   com/mojang/datafixers/types/Type.equals:(Ljava/lang/Object;)Z
        //   206: ifne            219
        //   209: new             Ljava/lang/IllegalStateException;
        //   212: dup            
        //   213: ldc             "Output entity_equipment type does not match expected"
        //   215: invokespecial   java/lang/IllegalStateException.<init>:(Ljava/lang/String;)V
        //   218: athrow         
        //   219: aload_0         /* this */
        //   220: ldc             "EquipmentFormatFix"
        //   222: aload           type
        //   224: aload           type1
        //   226: aload_1         /* oldItemStackType */
        //   227: aload_3         /* optic */
        //   228: invokedynamic   BootstrapMethod #0, apply:(Lcom/mojang/datafixers/types/Type;Lcom/mojang/datafixers/OpticFinder;)Ljava/util/function/Function;
        //   233: invokevirtual   net/minecraft/util/datafix/fixes/EquipmentFormatFix.fixTypeEverywhere:(Ljava/lang/String;Lcom/mojang/datafixers/types/Type;Lcom/mojang/datafixers/types/Type;Ljava/util/function/Function;)Lcom/mojang/datafixers/TypeRewriteRule;
        //   236: areturn        
        //    Signature:
        //  <ItemStackOld:Ljava/lang/Object;ItemStackNew:Ljava/lang/Object;>(Lcom/mojang/datafixers/types/Type<TItemStackOld;>;Lcom/mojang/datafixers/types/Type<TItemStackNew;>;Lcom/mojang/datafixers/OpticFinder<*>;)Lcom/mojang/datafixers/TypeRewriteRule;
        //    StackMapTable: 00 02 FD 00 BF 07 00 3F 07 00 3F 1B
        // 
        // The error that occurred was:
        // 
        // java.lang.UnsupportedOperationException: The requested operation is not supported.
        //     at com.strobel.util.ContractUtils.unsupported(ContractUtils.java:27)
        //     at com.strobel.assembler.metadata.TypeReference.getRawType(TypeReference.java:284)
        //     at com.strobel.assembler.metadata.TypeReference.getRawType(TypeReference.java:279)
        //     at com.strobel.assembler.metadata.TypeReference.makeGenericType(TypeReference.java:154)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitParameterizedType(TypeSubstitutionVisitor.java:225)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitParameterizedType(TypeSubstitutionVisitor.java:25)
        //     at com.strobel.assembler.metadata.CoreMetadataFactory$UnresolvedGenericType.accept(CoreMetadataFactory.java:653)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visit(TypeSubstitutionVisitor.java:40)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitParameterizedType(TypeSubstitutionVisitor.java:211)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitParameterizedType(TypeSubstitutionVisitor.java:25)
        //     at com.strobel.assembler.metadata.CoreMetadataFactory$UnresolvedGenericType.accept(CoreMetadataFactory.java:653)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visit(TypeSubstitutionVisitor.java:40)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitParameterizedType(TypeSubstitutionVisitor.java:211)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitParameterizedType(TypeSubstitutionVisitor.java:25)
        //     at com.strobel.assembler.metadata.CoreMetadataFactory$UnresolvedGenericType.accept(CoreMetadataFactory.java:653)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visit(TypeSubstitutionVisitor.java:40)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitParameterizedType(TypeSubstitutionVisitor.java:211)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitParameterizedType(TypeSubstitutionVisitor.java:25)
        //     at com.strobel.assembler.metadata.CoreMetadataFactory$UnresolvedGenericType.accept(CoreMetadataFactory.java:653)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visit(TypeSubstitutionVisitor.java:40)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitMethod(TypeSubstitutionVisitor.java:314)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2586)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2535)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2535)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2535)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:892)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:684)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:667)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:373)
        //     at com.strobel.decompiler.ast.TypeAnalysis.run(TypeAnalysis.java:95)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:109)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:42)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:206)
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
    
    @SafeVarargs
    private static boolean areAllEmpty(final Either<?, Unit>... items) {
        for (final Either<?, Unit> either : items) {
            if (either.right().isEmpty()) {
                return false;
            }
        }
        return true;
    }
    
    private static <ItemStack> Either<ItemStack, Unit> getItemFromList(final int index, final List<ItemStack> list, final Predicate<ItemStack> predicate) {
        if (index >= list.size()) {
            return Either.right(Unit.INSTANCE);
        }
        final ItemStack object = list.get(index);
        return predicate.test(object) ? Either.right(Unit.INSTANCE) : Either.left(object);
    }
}
