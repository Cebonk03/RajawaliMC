// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix;

import com.google.common.collect.ImmutableMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import java.util.function.UnaryOperator;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.concurrent.CompletableFuture;
import com.mojang.datafixers.DSL;
import java.util.Set;
import net.minecraft.SharedConstants;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DataFixerBuilder;
import com.mojang.datafixers.schemas.Schema;
import java.util.function.BiFunction;

public class DataFixers
{
    private static final BiFunction<Integer, Schema, Schema> SAME;
    private static final BiFunction<Integer, Schema, Schema> SAME_NAMESPACED;
    private static final DataFixerBuilder.Result DATA_FIXER;
    public static final int BLENDING_VERSION = 4295;
    
    private DataFixers() {
    }
    
    public static DataFixer getDataFixer() {
        return DataFixers.DATA_FIXER.fixer();
    }
    
    private static DataFixerBuilder.Result createFixerUpper() {
        final DataFixerBuilder dataFixerBuilder = new DataFixerBuilder(SharedConstants.getCurrentVersion().dataVersion().version());
        addFixers(dataFixerBuilder);
        return dataFixerBuilder.build();
    }
    
    public static CompletableFuture<?> optimize(final Set<DSL.TypeReference> references) {
        if (references.isEmpty()) {
            return CompletableFuture.completedFuture((Object)null);
        }
        final Executor singleThreadExecutor = Executors.newSingleThreadExecutor(new ThreadFactoryBuilder().setNameFormat("Datafixer Bootstrap").setDaemon(true).setPriority(1).build());
        return DataFixers.DATA_FIXER.optimize(references, singleThreadExecutor);
    }
    
    private static void addFixers(final DataFixerBuilder builder) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     1: bipush          99
        //     3: invokedynamic   BootstrapMethod #0, apply:()Ljava/util/function/BiFunction;
        //     8: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //    11: pop            
        //    12: aload_0         /* builder */
        //    13: bipush          100
        //    15: invokedynamic   BootstrapMethod #1, apply:()Ljava/util/function/BiFunction;
        //    20: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //    23: astore_1        /* schema */
        //    24: aload_0         /* builder */
        //    25: new             Lnet/minecraft/util/datafix/fixes/EntityEquipmentToArmorAndHandFix;
        //    28: dup            
        //    29: aload_1         /* schema */
        //    30: invokespecial   net/minecraft/util/datafix/fixes/EntityEquipmentToArmorAndHandFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //    33: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //    36: aload_0         /* builder */
        //    37: bipush          101
        //    39: getstatic       net/minecraft/util/datafix/DataFixers.SAME:Ljava/util/function/BiFunction;
        //    42: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //    45: astore_2        /* schema1 */
        //    46: aload_0         /* builder */
        //    47: new             Lnet/minecraft/util/datafix/fixes/VillagerSetCanPickUpLootFix;
        //    50: dup            
        //    51: aload_2         /* schema1 */
        //    52: invokespecial   net/minecraft/util/datafix/fixes/VillagerSetCanPickUpLootFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //    55: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //    58: aload_0         /* builder */
        //    59: bipush          102
        //    61: invokedynamic   BootstrapMethod #2, apply:()Ljava/util/function/BiFunction;
        //    66: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //    69: astore_3        /* schema2 */
        //    70: aload_0         /* builder */
        //    71: new             Lnet/minecraft/util/datafix/fixes/ItemIdFix;
        //    74: dup            
        //    75: aload_3         /* schema2 */
        //    76: iconst_1       
        //    77: invokespecial   net/minecraft/util/datafix/fixes/ItemIdFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //    80: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //    83: aload_0         /* builder */
        //    84: new             Lnet/minecraft/util/datafix/fixes/ItemPotionFix;
        //    87: dup            
        //    88: aload_3         /* schema2 */
        //    89: iconst_0       
        //    90: invokespecial   net/minecraft/util/datafix/fixes/ItemPotionFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //    93: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //    96: aload_0         /* builder */
        //    97: bipush          105
        //    99: getstatic       net/minecraft/util/datafix/DataFixers.SAME:Ljava/util/function/BiFunction;
        //   102: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   105: astore          schema3
        //   107: aload_0         /* builder */
        //   108: new             Lnet/minecraft/util/datafix/fixes/ItemSpawnEggFix;
        //   111: dup            
        //   112: aload           schema3
        //   114: iconst_1       
        //   115: invokespecial   net/minecraft/util/datafix/fixes/ItemSpawnEggFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   118: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   121: aload_0         /* builder */
        //   122: bipush          106
        //   124: invokedynamic   BootstrapMethod #3, apply:()Ljava/util/function/BiFunction;
        //   129: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   132: astore          schema4
        //   134: aload_0         /* builder */
        //   135: new             Lnet/minecraft/util/datafix/fixes/MobSpawnerEntityIdentifiersFix;
        //   138: dup            
        //   139: aload           schema4
        //   141: iconst_1       
        //   142: invokespecial   net/minecraft/util/datafix/fixes/MobSpawnerEntityIdentifiersFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   145: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   148: aload_0         /* builder */
        //   149: bipush          107
        //   151: invokedynamic   BootstrapMethod #4, apply:()Ljava/util/function/BiFunction;
        //   156: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   159: astore          schema5
        //   161: aload_0         /* builder */
        //   162: new             Lnet/minecraft/util/datafix/fixes/EntityMinecartIdentifiersFix;
        //   165: dup            
        //   166: aload           schema5
        //   168: invokespecial   net/minecraft/util/datafix/fixes/EntityMinecartIdentifiersFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //   171: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   174: aload_0         /* builder */
        //   175: bipush          108
        //   177: getstatic       net/minecraft/util/datafix/DataFixers.SAME:Ljava/util/function/BiFunction;
        //   180: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   183: astore          schema6
        //   185: aload_0         /* builder */
        //   186: new             Lnet/minecraft/util/datafix/fixes/EntityStringUuidFix;
        //   189: dup            
        //   190: aload           schema6
        //   192: iconst_1       
        //   193: invokespecial   net/minecraft/util/datafix/fixes/EntityStringUuidFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   196: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   199: aload_0         /* builder */
        //   200: bipush          109
        //   202: getstatic       net/minecraft/util/datafix/DataFixers.SAME:Ljava/util/function/BiFunction;
        //   205: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   208: astore          schema7
        //   210: aload_0         /* builder */
        //   211: new             Lnet/minecraft/util/datafix/fixes/EntityHealthFix;
        //   214: dup            
        //   215: aload           schema7
        //   217: iconst_1       
        //   218: invokespecial   net/minecraft/util/datafix/fixes/EntityHealthFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   221: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   224: aload_0         /* builder */
        //   225: bipush          110
        //   227: getstatic       net/minecraft/util/datafix/DataFixers.SAME:Ljava/util/function/BiFunction;
        //   230: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   233: astore          schema8
        //   235: aload_0         /* builder */
        //   236: new             Lnet/minecraft/util/datafix/fixes/EntityHorseSaddleFix;
        //   239: dup            
        //   240: aload           schema8
        //   242: iconst_1       
        //   243: invokespecial   net/minecraft/util/datafix/fixes/EntityHorseSaddleFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   246: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   249: aload_0         /* builder */
        //   250: bipush          111
        //   252: getstatic       net/minecraft/util/datafix/DataFixers.SAME:Ljava/util/function/BiFunction;
        //   255: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   258: astore          schema9
        //   260: aload_0         /* builder */
        //   261: new             Lnet/minecraft/util/datafix/fixes/EntityPaintingItemFrameDirectionFix;
        //   264: dup            
        //   265: aload           schema9
        //   267: iconst_1       
        //   268: invokespecial   net/minecraft/util/datafix/fixes/EntityPaintingItemFrameDirectionFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   271: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   274: aload_0         /* builder */
        //   275: bipush          113
        //   277: getstatic       net/minecraft/util/datafix/DataFixers.SAME:Ljava/util/function/BiFunction;
        //   280: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   283: astore          schema10
        //   285: aload_0         /* builder */
        //   286: new             Lnet/minecraft/util/datafix/fixes/EntityRedundantChanceTagsFix;
        //   289: dup            
        //   290: aload           schema10
        //   292: iconst_1       
        //   293: invokespecial   net/minecraft/util/datafix/fixes/EntityRedundantChanceTagsFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   296: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   299: aload_0         /* builder */
        //   300: sipush          135
        //   303: invokedynamic   BootstrapMethod #5, apply:()Ljava/util/function/BiFunction;
        //   308: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   311: astore          schema11
        //   313: aload_0         /* builder */
        //   314: new             Lnet/minecraft/util/datafix/fixes/EntityRidingToPassengersFix;
        //   317: dup            
        //   318: aload           schema11
        //   320: iconst_1       
        //   321: invokespecial   net/minecraft/util/datafix/fixes/EntityRidingToPassengersFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   324: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   327: aload_0         /* builder */
        //   328: sipush          143
        //   331: invokedynamic   BootstrapMethod #6, apply:()Ljava/util/function/BiFunction;
        //   336: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   339: astore          schema12
        //   341: aload_0         /* builder */
        //   342: new             Lnet/minecraft/util/datafix/fixes/EntityTippedArrowFix;
        //   345: dup            
        //   346: aload           schema12
        //   348: iconst_1       
        //   349: invokespecial   net/minecraft/util/datafix/fixes/EntityTippedArrowFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   352: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   355: aload_0         /* builder */
        //   356: sipush          147
        //   359: getstatic       net/minecraft/util/datafix/DataFixers.SAME:Ljava/util/function/BiFunction;
        //   362: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   365: astore          schema13
        //   367: aload_0         /* builder */
        //   368: new             Lnet/minecraft/util/datafix/fixes/EntityArmorStandSilentFix;
        //   371: dup            
        //   372: aload           schema13
        //   374: iconst_1       
        //   375: invokespecial   net/minecraft/util/datafix/fixes/EntityArmorStandSilentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   378: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   381: aload_0         /* builder */
        //   382: sipush          165
        //   385: getstatic       net/minecraft/util/datafix/DataFixers.SAME:Ljava/util/function/BiFunction;
        //   388: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   391: astore          schema14
        //   393: aload_0         /* builder */
        //   394: new             Lnet/minecraft/util/datafix/fixes/SignTextStrictJsonFix;
        //   397: dup            
        //   398: aload           schema14
        //   400: invokespecial   net/minecraft/util/datafix/fixes/SignTextStrictJsonFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //   403: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   406: aload_0         /* builder */
        //   407: new             Lnet/minecraft/util/datafix/fixes/WrittenBookPagesStrictJsonFix;
        //   410: dup            
        //   411: aload           schema14
        //   413: invokespecial   net/minecraft/util/datafix/fixes/WrittenBookPagesStrictJsonFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //   416: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   419: aload_0         /* builder */
        //   420: sipush          501
        //   423: invokedynamic   BootstrapMethod #7, apply:()Ljava/util/function/BiFunction;
        //   428: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   431: astore          schema15
        //   433: aload_0         /* builder */
        //   434: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //   437: dup            
        //   438: aload           schema15
        //   440: ldc_w           "Add 1.10 entities fix"
        //   443: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //   446: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //   449: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   452: aload_0         /* builder */
        //   453: sipush          502
        //   456: getstatic       net/minecraft/util/datafix/DataFixers.SAME:Ljava/util/function/BiFunction;
        //   459: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   462: astore          schema16
        //   464: aload_0         /* builder */
        //   465: aload           schema16
        //   467: ldc_w           "cooked_fished item renamer"
        //   470: invokedynamic   BootstrapMethod #8, apply:()Ljava/util/function/Function;
        //   475: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //   478: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   481: aload_0         /* builder */
        //   482: new             Lnet/minecraft/util/datafix/fixes/EntityZombieVillagerTypeFix;
        //   485: dup            
        //   486: aload           schema16
        //   488: iconst_0       
        //   489: invokespecial   net/minecraft/util/datafix/fixes/EntityZombieVillagerTypeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   492: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   495: aload_0         /* builder */
        //   496: sipush          505
        //   499: getstatic       net/minecraft/util/datafix/DataFixers.SAME:Ljava/util/function/BiFunction;
        //   502: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   505: astore          schema17
        //   507: aload_0         /* builder */
        //   508: new             Lnet/minecraft/util/datafix/fixes/OptionsForceVBOFix;
        //   511: dup            
        //   512: aload           schema17
        //   514: iconst_0       
        //   515: invokespecial   net/minecraft/util/datafix/fixes/OptionsForceVBOFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   518: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   521: aload_0         /* builder */
        //   522: sipush          700
        //   525: invokedynamic   BootstrapMethod #9, apply:()Ljava/util/function/BiFunction;
        //   530: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   533: astore          schema18
        //   535: aload_0         /* builder */
        //   536: new             Lnet/minecraft/util/datafix/fixes/EntityElderGuardianSplitFix;
        //   539: dup            
        //   540: aload           schema18
        //   542: iconst_1       
        //   543: invokespecial   net/minecraft/util/datafix/fixes/EntityElderGuardianSplitFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   546: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   549: aload_0         /* builder */
        //   550: sipush          701
        //   553: invokedynamic   BootstrapMethod #10, apply:()Ljava/util/function/BiFunction;
        //   558: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   561: astore          schema19
        //   563: aload_0         /* builder */
        //   564: new             Lnet/minecraft/util/datafix/fixes/EntitySkeletonSplitFix;
        //   567: dup            
        //   568: aload           schema19
        //   570: iconst_1       
        //   571: invokespecial   net/minecraft/util/datafix/fixes/EntitySkeletonSplitFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   574: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   577: aload_0         /* builder */
        //   578: sipush          702
        //   581: invokedynamic   BootstrapMethod #11, apply:()Ljava/util/function/BiFunction;
        //   586: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   589: astore          schema20
        //   591: aload_0         /* builder */
        //   592: new             Lnet/minecraft/util/datafix/fixes/EntityZombieSplitFix;
        //   595: dup            
        //   596: aload           schema20
        //   598: invokespecial   net/minecraft/util/datafix/fixes/EntityZombieSplitFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //   601: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   604: aload_0         /* builder */
        //   605: sipush          703
        //   608: invokedynamic   BootstrapMethod #12, apply:()Ljava/util/function/BiFunction;
        //   613: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   616: astore          schema21
        //   618: aload_0         /* builder */
        //   619: new             Lnet/minecraft/util/datafix/fixes/EntityHorseSplitFix;
        //   622: dup            
        //   623: aload           schema21
        //   625: iconst_1       
        //   626: invokespecial   net/minecraft/util/datafix/fixes/EntityHorseSplitFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   629: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   632: aload_0         /* builder */
        //   633: sipush          704
        //   636: invokedynamic   BootstrapMethod #13, apply:()Ljava/util/function/BiFunction;
        //   641: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   644: astore          schema22
        //   646: aload_0         /* builder */
        //   647: new             Lnet/minecraft/util/datafix/fixes/BlockEntityIdFix;
        //   650: dup            
        //   651: aload           schema22
        //   653: iconst_1       
        //   654: invokespecial   net/minecraft/util/datafix/fixes/BlockEntityIdFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   657: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   660: aload_0         /* builder */
        //   661: sipush          705
        //   664: invokedynamic   BootstrapMethod #14, apply:()Ljava/util/function/BiFunction;
        //   669: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   672: astore          schema23
        //   674: aload_0         /* builder */
        //   675: new             Lnet/minecraft/util/datafix/fixes/EntityIdFix;
        //   678: dup            
        //   679: aload           schema23
        //   681: iconst_1       
        //   682: invokespecial   net/minecraft/util/datafix/fixes/EntityIdFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   685: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   688: aload_0         /* builder */
        //   689: sipush          804
        //   692: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //   695: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   698: astore          schema24
        //   700: aload_0         /* builder */
        //   701: new             Lnet/minecraft/util/datafix/fixes/ItemBannerColorFix;
        //   704: dup            
        //   705: aload           schema24
        //   707: iconst_1       
        //   708: invokespecial   net/minecraft/util/datafix/fixes/ItemBannerColorFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   711: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   714: aload_0         /* builder */
        //   715: sipush          806
        //   718: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //   721: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   724: astore          schema25
        //   726: aload_0         /* builder */
        //   727: new             Lnet/minecraft/util/datafix/fixes/ItemWaterPotionFix;
        //   730: dup            
        //   731: aload           schema25
        //   733: iconst_0       
        //   734: invokespecial   net/minecraft/util/datafix/fixes/ItemWaterPotionFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   737: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   740: aload_0         /* builder */
        //   741: sipush          808
        //   744: invokedynamic   BootstrapMethod #15, apply:()Ljava/util/function/BiFunction;
        //   749: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   752: astore          schema26
        //   754: aload_0         /* builder */
        //   755: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //   758: dup            
        //   759: aload           schema26
        //   761: ldc_w           "added shulker box"
        //   764: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //   767: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //   770: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   773: aload_0         /* builder */
        //   774: sipush          808
        //   777: iconst_1       
        //   778: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //   781: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   784: astore          schema27
        //   786: aload_0         /* builder */
        //   787: new             Lnet/minecraft/util/datafix/fixes/EntityShulkerColorFix;
        //   790: dup            
        //   791: aload           schema27
        //   793: iconst_0       
        //   794: invokespecial   net/minecraft/util/datafix/fixes/EntityShulkerColorFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   797: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   800: aload_0         /* builder */
        //   801: sipush          813
        //   804: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //   807: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   810: astore          schema28
        //   812: aload_0         /* builder */
        //   813: new             Lnet/minecraft/util/datafix/fixes/ItemShulkerBoxColorFix;
        //   816: dup            
        //   817: aload           schema28
        //   819: iconst_0       
        //   820: invokespecial   net/minecraft/util/datafix/fixes/ItemShulkerBoxColorFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   823: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   826: aload_0         /* builder */
        //   827: new             Lnet/minecraft/util/datafix/fixes/BlockEntityShulkerBoxColorFix;
        //   830: dup            
        //   831: aload           schema28
        //   833: iconst_0       
        //   834: invokespecial   net/minecraft/util/datafix/fixes/BlockEntityShulkerBoxColorFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   837: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   840: aload_0         /* builder */
        //   841: sipush          816
        //   844: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //   847: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   850: astore          schema29
        //   852: aload_0         /* builder */
        //   853: new             Lnet/minecraft/util/datafix/fixes/OptionsLowerCaseLanguageFix;
        //   856: dup            
        //   857: aload           schema29
        //   859: iconst_0       
        //   860: invokespecial   net/minecraft/util/datafix/fixes/OptionsLowerCaseLanguageFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   863: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   866: aload_0         /* builder */
        //   867: sipush          820
        //   870: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //   873: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   876: astore          schema30
        //   878: aload_0         /* builder */
        //   879: aload           schema30
        //   881: ldc_w           "totem item renamer"
        //   884: ldc_w           "minecraft:totem"
        //   887: ldc_w           "minecraft:totem_of_undying"
        //   890: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        //   893: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //   896: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   899: aload_0         /* builder */
        //   900: sipush          1022
        //   903: invokedynamic   BootstrapMethod #16, apply:()Ljava/util/function/BiFunction;
        //   908: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   911: astore          schema31
        //   913: aload_0         /* builder */
        //   914: new             Lnet/minecraft/util/datafix/fixes/WriteAndReadFix;
        //   917: dup            
        //   918: aload           schema31
        //   920: ldc_w           "added shoulder entities to players"
        //   923: getstatic       net/minecraft/util/datafix/fixes/References.PLAYER:Lcom/mojang/datafixers/DSL$TypeReference;
        //   926: invokespecial   net/minecraft/util/datafix/fixes/WriteAndReadFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //   929: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   932: aload_0         /* builder */
        //   933: sipush          1125
        //   936: invokedynamic   BootstrapMethod #17, apply:()Ljava/util/function/BiFunction;
        //   941: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   944: astore          schema32
        //   946: aload_0         /* builder */
        //   947: new             Lnet/minecraft/util/datafix/fixes/ChunkBedBlockEntityInjecterFix;
        //   950: dup            
        //   951: aload           schema32
        //   953: iconst_1       
        //   954: invokespecial   net/minecraft/util/datafix/fixes/ChunkBedBlockEntityInjecterFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   957: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   960: aload_0         /* builder */
        //   961: new             Lnet/minecraft/util/datafix/fixes/BedItemColorFix;
        //   964: dup            
        //   965: aload           schema32
        //   967: iconst_0       
        //   968: invokespecial   net/minecraft/util/datafix/fixes/BedItemColorFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   971: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //   974: aload_0         /* builder */
        //   975: sipush          1344
        //   978: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //   981: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //   984: astore          schema33
        //   986: aload_0         /* builder */
        //   987: new             Lnet/minecraft/util/datafix/fixes/OptionsKeyLwjgl3Fix;
        //   990: dup            
        //   991: aload           schema33
        //   993: iconst_0       
        //   994: invokespecial   net/minecraft/util/datafix/fixes/OptionsKeyLwjgl3Fix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //   997: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1000: aload_0         /* builder */
        //  1001: sipush          1446
        //  1004: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  1007: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1010: astore          schema34
        //  1012: aload_0         /* builder */
        //  1013: new             Lnet/minecraft/util/datafix/fixes/OptionsKeyTranslationFix;
        //  1016: dup            
        //  1017: aload           schema34
        //  1019: iconst_0       
        //  1020: invokespecial   net/minecraft/util/datafix/fixes/OptionsKeyTranslationFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1023: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1026: aload_0         /* builder */
        //  1027: sipush          1450
        //  1030: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  1033: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1036: astore          schema35
        //  1038: aload_0         /* builder */
        //  1039: new             Lnet/minecraft/util/datafix/fixes/BlockStateStructureTemplateFix;
        //  1042: dup            
        //  1043: aload           schema35
        //  1045: iconst_0       
        //  1046: invokespecial   net/minecraft/util/datafix/fixes/BlockStateStructureTemplateFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1049: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1052: aload_0         /* builder */
        //  1053: sipush          1451
        //  1056: invokedynamic   BootstrapMethod #18, apply:()Ljava/util/function/BiFunction;
        //  1061: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1064: astore          schema36
        //  1066: aload_0         /* builder */
        //  1067: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  1070: dup            
        //  1071: aload           schema36
        //  1073: ldc_w           "AddTrappedChestFix"
        //  1076: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  1079: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  1082: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1085: aload_0         /* builder */
        //  1086: sipush          1451
        //  1089: iconst_1       
        //  1090: invokedynamic   BootstrapMethod #19, apply:()Ljava/util/function/BiFunction;
        //  1095: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1098: astore          schema37
        //  1100: aload_0         /* builder */
        //  1101: new             Lnet/minecraft/util/datafix/fixes/ChunkPalettedStorageFix;
        //  1104: dup            
        //  1105: aload           schema37
        //  1107: iconst_1       
        //  1108: invokespecial   net/minecraft/util/datafix/fixes/ChunkPalettedStorageFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1111: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1114: aload_0         /* builder */
        //  1115: sipush          1451
        //  1118: iconst_2       
        //  1119: invokedynamic   BootstrapMethod #20, apply:()Ljava/util/function/BiFunction;
        //  1124: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1127: astore          schema38
        //  1129: aload_0         /* builder */
        //  1130: new             Lnet/minecraft/util/datafix/fixes/BlockEntityBlockStateFix;
        //  1133: dup            
        //  1134: aload           schema38
        //  1136: iconst_1       
        //  1137: invokespecial   net/minecraft/util/datafix/fixes/BlockEntityBlockStateFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1140: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1143: aload_0         /* builder */
        //  1144: sipush          1451
        //  1147: iconst_3       
        //  1148: invokedynamic   BootstrapMethod #21, apply:()Ljava/util/function/BiFunction;
        //  1153: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1156: astore          schema39
        //  1158: aload_0         /* builder */
        //  1159: new             Lnet/minecraft/util/datafix/fixes/EntityBlockStateFix;
        //  1162: dup            
        //  1163: aload           schema39
        //  1165: iconst_1       
        //  1166: invokespecial   net/minecraft/util/datafix/fixes/EntityBlockStateFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1169: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1172: aload_0         /* builder */
        //  1173: new             Lnet/minecraft/util/datafix/fixes/ItemStackMapIdFix;
        //  1176: dup            
        //  1177: aload           schema39
        //  1179: iconst_0       
        //  1180: invokespecial   net/minecraft/util/datafix/fixes/ItemStackMapIdFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1183: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1186: aload_0         /* builder */
        //  1187: sipush          1451
        //  1190: iconst_4       
        //  1191: invokedynamic   BootstrapMethod #22, apply:()Ljava/util/function/BiFunction;
        //  1196: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1199: astore          schema40
        //  1201: aload_0         /* builder */
        //  1202: new             Lnet/minecraft/util/datafix/fixes/BlockNameFlatteningFix;
        //  1205: dup            
        //  1206: aload           schema40
        //  1208: iconst_1       
        //  1209: invokespecial   net/minecraft/util/datafix/fixes/BlockNameFlatteningFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1212: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1215: aload_0         /* builder */
        //  1216: new             Lnet/minecraft/util/datafix/fixes/ItemStackTheFlatteningFix;
        //  1219: dup            
        //  1220: aload           schema40
        //  1222: iconst_0       
        //  1223: invokespecial   net/minecraft/util/datafix/fixes/ItemStackTheFlatteningFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1226: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1229: aload_0         /* builder */
        //  1230: sipush          1451
        //  1233: iconst_5       
        //  1234: invokedynamic   BootstrapMethod #23, apply:()Ljava/util/function/BiFunction;
        //  1239: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1242: astore          schema41
        //  1244: aload_0         /* builder */
        //  1245: new             Lnet/minecraft/util/datafix/fixes/RemoveBlockEntityTagFix;
        //  1248: dup            
        //  1249: aload           schema41
        //  1251: ldc_w           "minecraft:noteblock"
        //  1254: ldc_w           "minecraft:flower_pot"
        //  1257: invokestatic    java/util/Set.of:(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Set;
        //  1260: invokespecial   net/minecraft/util/datafix/fixes/RemoveBlockEntityTagFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/util/Set;)V
        //  1263: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1266: aload_0         /* builder */
        //  1267: new             Lnet/minecraft/util/datafix/fixes/ItemStackSpawnEggFix;
        //  1270: dup            
        //  1271: aload           schema41
        //  1273: iconst_0       
        //  1274: ldc_w           "minecraft:spawn_egg"
        //  1277: invokespecial   net/minecraft/util/datafix/fixes/ItemStackSpawnEggFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;)V
        //  1280: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1283: aload_0         /* builder */
        //  1284: new             Lnet/minecraft/util/datafix/fixes/EntityWolfColorFix;
        //  1287: dup            
        //  1288: aload           schema41
        //  1290: iconst_0       
        //  1291: invokespecial   net/minecraft/util/datafix/fixes/EntityWolfColorFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1294: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1297: aload_0         /* builder */
        //  1298: new             Lnet/minecraft/util/datafix/fixes/BlockEntityBannerColorFix;
        //  1301: dup            
        //  1302: aload           schema41
        //  1304: iconst_0       
        //  1305: invokespecial   net/minecraft/util/datafix/fixes/BlockEntityBannerColorFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1308: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1311: aload_0         /* builder */
        //  1312: new             Lnet/minecraft/util/datafix/fixes/LevelFlatGeneratorInfoFix;
        //  1315: dup            
        //  1316: aload           schema41
        //  1318: iconst_0       
        //  1319: invokespecial   net/minecraft/util/datafix/fixes/LevelFlatGeneratorInfoFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1322: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1325: aload_0         /* builder */
        //  1326: sipush          1451
        //  1329: bipush          6
        //  1331: invokedynamic   BootstrapMethod #24, apply:()Ljava/util/function/BiFunction;
        //  1336: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1339: astore          schema42
        //  1341: aload_0         /* builder */
        //  1342: new             Lnet/minecraft/util/datafix/fixes/StatsCounterFix;
        //  1345: dup            
        //  1346: aload           schema42
        //  1348: iconst_1       
        //  1349: invokespecial   net/minecraft/util/datafix/fixes/StatsCounterFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1352: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1355: aload_0         /* builder */
        //  1356: new             Lnet/minecraft/util/datafix/fixes/BlockEntityJukeboxFix;
        //  1359: dup            
        //  1360: aload           schema42
        //  1362: iconst_0       
        //  1363: invokespecial   net/minecraft/util/datafix/fixes/BlockEntityJukeboxFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1366: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1369: aload_0         /* builder */
        //  1370: sipush          1451
        //  1373: bipush          7
        //  1375: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  1378: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1381: astore          schema43
        //  1383: aload_0         /* builder */
        //  1384: new             Lnet/minecraft/util/datafix/fixes/VillagerTradeFix;
        //  1387: dup            
        //  1388: aload           schema43
        //  1390: invokespecial   net/minecraft/util/datafix/fixes/VillagerTradeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  1393: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1396: aload_0         /* builder */
        //  1397: sipush          1456
        //  1400: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  1403: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1406: astore          schema44
        //  1408: aload_0         /* builder */
        //  1409: new             Lnet/minecraft/util/datafix/fixes/EntityItemFrameDirectionFix;
        //  1412: dup            
        //  1413: aload           schema44
        //  1415: iconst_0       
        //  1416: invokespecial   net/minecraft/util/datafix/fixes/EntityItemFrameDirectionFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1419: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1422: aload_0         /* builder */
        //  1423: sipush          1458
        //  1426: invokedynamic   BootstrapMethod #25, apply:()Ljava/util/function/BiFunction;
        //  1431: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1434: astore          schema45
        //  1436: aload_0         /* builder */
        //  1437: new             Lnet/minecraft/util/datafix/DataFixers$1;
        //  1440: dup            
        //  1441: aload           schema45
        //  1443: iconst_0       
        //  1444: invokespecial   net/minecraft/util/datafix/DataFixers$1.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1447: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1450: aload_0         /* builder */
        //  1451: new             Lnet/minecraft/util/datafix/fixes/EntityCustomNameToComponentFix;
        //  1454: dup            
        //  1455: aload           schema45
        //  1457: invokespecial   net/minecraft/util/datafix/fixes/EntityCustomNameToComponentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  1460: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1463: aload_0         /* builder */
        //  1464: new             Lnet/minecraft/util/datafix/fixes/ItemCustomNameToComponentFix;
        //  1467: dup            
        //  1468: aload           schema45
        //  1470: invokespecial   net/minecraft/util/datafix/fixes/ItemCustomNameToComponentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  1473: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1476: aload_0         /* builder */
        //  1477: new             Lnet/minecraft/util/datafix/fixes/BlockEntityCustomNameToComponentFix;
        //  1480: dup            
        //  1481: aload           schema45
        //  1483: invokespecial   net/minecraft/util/datafix/fixes/BlockEntityCustomNameToComponentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  1486: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1489: aload_0         /* builder */
        //  1490: sipush          1460
        //  1493: invokedynamic   BootstrapMethod #26, apply:()Ljava/util/function/BiFunction;
        //  1498: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1501: astore          schema46
        //  1503: aload_0         /* builder */
        //  1504: new             Lnet/minecraft/util/datafix/fixes/EntityPaintingMotiveFix;
        //  1507: dup            
        //  1508: aload           schema46
        //  1510: iconst_0       
        //  1511: invokespecial   net/minecraft/util/datafix/fixes/EntityPaintingMotiveFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1514: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1517: aload_0         /* builder */
        //  1518: sipush          1466
        //  1521: invokedynamic   BootstrapMethod #27, apply:()Ljava/util/function/BiFunction;
        //  1526: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1529: astore          schema47
        //  1531: aload_0         /* builder */
        //  1532: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  1535: dup            
        //  1536: aload           schema47
        //  1538: ldc_w           "Add DUMMY block entity"
        //  1541: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  1544: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  1547: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1550: aload_0         /* builder */
        //  1551: new             Lnet/minecraft/util/datafix/fixes/ChunkToProtochunkFix;
        //  1554: dup            
        //  1555: aload           schema47
        //  1557: iconst_1       
        //  1558: invokespecial   net/minecraft/util/datafix/fixes/ChunkToProtochunkFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1561: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1564: aload_0         /* builder */
        //  1565: sipush          1470
        //  1568: invokedynamic   BootstrapMethod #28, apply:()Ljava/util/function/BiFunction;
        //  1573: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1576: astore          schema48
        //  1578: aload_0         /* builder */
        //  1579: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  1582: dup            
        //  1583: aload           schema48
        //  1585: ldc_w           "Add 1.13 entities fix"
        //  1588: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  1591: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  1594: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1597: aload_0         /* builder */
        //  1598: sipush          1474
        //  1601: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  1604: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1607: astore          schema49
        //  1609: aload_0         /* builder */
        //  1610: new             Lnet/minecraft/util/datafix/fixes/ColorlessShulkerEntityFix;
        //  1613: dup            
        //  1614: aload           schema49
        //  1616: iconst_0       
        //  1617: invokespecial   net/minecraft/util/datafix/fixes/ColorlessShulkerEntityFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1620: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1623: aload_0         /* builder */
        //  1624: aload           schema49
        //  1626: ldc_w           "Colorless shulker block fixer"
        //  1629: invokedynamic   BootstrapMethod #29, apply:()Ljava/util/function/Function;
        //  1634: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  1637: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1640: aload_0         /* builder */
        //  1641: aload           schema49
        //  1643: ldc_w           "Colorless shulker item fixer"
        //  1646: invokedynamic   BootstrapMethod #30, apply:()Ljava/util/function/Function;
        //  1651: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  1654: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1657: aload_0         /* builder */
        //  1658: sipush          1475
        //  1661: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  1664: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1667: astore          schema50
        //  1669: aload_0         /* builder */
        //  1670: aload           schema50
        //  1672: ldc_w           "Flowing fixer"
        //  1675: ldc_w           "minecraft:flowing_water"
        //  1678: ldc_w           "minecraft:water"
        //  1681: ldc_w           "minecraft:flowing_lava"
        //  1684: ldc_w           "minecraft:lava"
        //  1687: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  1690: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  1693: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  1696: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1699: aload_0         /* builder */
        //  1700: sipush          1480
        //  1703: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  1706: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1709: astore          schema51
        //  1711: aload_0         /* builder */
        //  1712: aload           schema51
        //  1714: ldc_w           "Rename coral blocks"
        //  1717: getstatic       net/minecraft/util/datafix/fixes/RenamedCoralFix.RENAMED_IDS:Ljava/util/Map;
        //  1720: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  1723: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  1726: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1729: aload_0         /* builder */
        //  1730: aload           schema51
        //  1732: ldc_w           "Rename coral items"
        //  1735: getstatic       net/minecraft/util/datafix/fixes/RenamedCoralFix.RENAMED_IDS:Ljava/util/Map;
        //  1738: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  1741: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  1744: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1747: aload_0         /* builder */
        //  1748: sipush          1481
        //  1751: invokedynamic   BootstrapMethod #31, apply:()Ljava/util/function/BiFunction;
        //  1756: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1759: astore          schema52
        //  1761: aload_0         /* builder */
        //  1762: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  1765: dup            
        //  1766: aload           schema52
        //  1768: ldc_w           "Add conduit"
        //  1771: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  1774: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  1777: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1780: aload_0         /* builder */
        //  1781: sipush          1483
        //  1784: invokedynamic   BootstrapMethod #32, apply:()Ljava/util/function/BiFunction;
        //  1789: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1792: astore          schema53
        //  1794: aload_0         /* builder */
        //  1795: new             Lnet/minecraft/util/datafix/fixes/EntityPufferfishRenameFix;
        //  1798: dup            
        //  1799: aload           schema53
        //  1801: iconst_1       
        //  1802: invokespecial   net/minecraft/util/datafix/fixes/EntityPufferfishRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1805: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1808: aload_0         /* builder */
        //  1809: aload           schema53
        //  1811: ldc_w           "Rename pufferfish egg item"
        //  1814: getstatic       net/minecraft/util/datafix/fixes/EntityPufferfishRenameFix.RENAMED_IDS:Ljava/util/Map;
        //  1817: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  1820: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  1823: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1826: aload_0         /* builder */
        //  1827: sipush          1484
        //  1830: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  1833: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1836: astore          schema54
        //  1838: aload_0         /* builder */
        //  1839: aload           schema54
        //  1841: ldc_w           "Rename seagrass items"
        //  1844: ldc_w           "minecraft:sea_grass"
        //  1847: ldc_w           "minecraft:seagrass"
        //  1850: ldc_w           "minecraft:tall_sea_grass"
        //  1853: ldc_w           "minecraft:tall_seagrass"
        //  1856: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  1859: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  1862: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  1865: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1868: aload_0         /* builder */
        //  1869: aload           schema54
        //  1871: ldc_w           "Rename seagrass blocks"
        //  1874: ldc_w           "minecraft:sea_grass"
        //  1877: ldc_w           "minecraft:seagrass"
        //  1880: ldc_w           "minecraft:tall_sea_grass"
        //  1883: ldc_w           "minecraft:tall_seagrass"
        //  1886: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  1889: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  1892: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  1895: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1898: aload_0         /* builder */
        //  1899: new             Lnet/minecraft/util/datafix/fixes/HeightmapRenamingFix;
        //  1902: dup            
        //  1903: aload           schema54
        //  1905: iconst_0       
        //  1906: invokespecial   net/minecraft/util/datafix/fixes/HeightmapRenamingFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1909: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1912: aload_0         /* builder */
        //  1913: sipush          1486
        //  1916: invokedynamic   BootstrapMethod #33, apply:()Ljava/util/function/BiFunction;
        //  1921: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1924: astore          schema55
        //  1926: aload_0         /* builder */
        //  1927: new             Lnet/minecraft/util/datafix/fixes/EntityCodSalmonFix;
        //  1930: dup            
        //  1931: aload           schema55
        //  1933: iconst_1       
        //  1934: invokespecial   net/minecraft/util/datafix/fixes/EntityCodSalmonFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  1937: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1940: aload_0         /* builder */
        //  1941: aload           schema55
        //  1943: ldc_w           "Rename cod/salmon egg items"
        //  1946: getstatic       net/minecraft/util/datafix/fixes/EntityCodSalmonFix.RENAMED_EGG_IDS:Ljava/util/Map;
        //  1949: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  1952: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  1955: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  1958: aload_0         /* builder */
        //  1959: sipush          1487
        //  1962: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  1965: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  1968: astore          schema56
        //  1970: aload_0         /* builder */
        //  1971: aload           schema56
        //  1973: ldc_w           "Rename prismarine_brick(s)_* blocks"
        //  1976: ldc_w           "minecraft:prismarine_bricks_slab"
        //  1979: ldc_w           "minecraft:prismarine_brick_slab"
        //  1982: ldc_w           "minecraft:prismarine_bricks_stairs"
        //  1985: ldc_w           "minecraft:prismarine_brick_stairs"
        //  1988: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  1991: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  1994: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  1997: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2000: aload_0         /* builder */
        //  2001: aload           schema56
        //  2003: ldc_w           "Rename prismarine_brick(s)_* items"
        //  2006: ldc_w           "minecraft:prismarine_bricks_slab"
        //  2009: ldc_w           "minecraft:prismarine_brick_slab"
        //  2012: ldc_w           "minecraft:prismarine_bricks_stairs"
        //  2015: ldc_w           "minecraft:prismarine_brick_stairs"
        //  2018: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  2021: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  2024: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  2027: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2030: aload_0         /* builder */
        //  2031: sipush          1488
        //  2034: invokedynamic   BootstrapMethod #34, apply:()Ljava/util/function/BiFunction;
        //  2039: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2042: astore          schema57
        //  2044: aload_0         /* builder */
        //  2045: aload           schema57
        //  2047: ldc_w           "Rename kelp/kelptop"
        //  2050: ldc_w           "minecraft:kelp_top"
        //  2053: ldc_w           "minecraft:kelp"
        //  2056: ldc_w           "minecraft:kelp"
        //  2059: ldc_w           "minecraft:kelp_plant"
        //  2062: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  2065: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  2068: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  2071: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2074: aload_0         /* builder */
        //  2075: aload           schema57
        //  2077: ldc_w           "Rename kelptop"
        //  2080: ldc_w           "minecraft:kelp_top"
        //  2083: ldc_w           "minecraft:kelp"
        //  2086: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        //  2089: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  2092: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2095: aload_0         /* builder */
        //  2096: new             Lnet/minecraft/util/datafix/DataFixers$2;
        //  2099: dup            
        //  2100: aload           schema57
        //  2102: iconst_1       
        //  2103: ldc_w           "Command block block entity custom name fix"
        //  2106: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  2109: ldc_w           "minecraft:command_block"
        //  2112: invokespecial   net/minecraft/util/datafix/DataFixers$2.<init>:(Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;)V
        //  2115: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2118: aload_0         /* builder */
        //  2119: new             Lnet/minecraft/util/datafix/DataFixers$3;
        //  2122: dup            
        //  2123: aload           schema57
        //  2125: iconst_0       
        //  2126: invokespecial   net/minecraft/util/datafix/DataFixers$3.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  2129: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2132: aload_0         /* builder */
        //  2133: new             Lnet/minecraft/util/datafix/fixes/IglooMetadataRemovalFix;
        //  2136: dup            
        //  2137: aload           schema57
        //  2139: iconst_0       
        //  2140: invokespecial   net/minecraft/util/datafix/fixes/IglooMetadataRemovalFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  2143: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2146: aload_0         /* builder */
        //  2147: sipush          1490
        //  2150: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2153: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2156: astore          schema58
        //  2158: aload_0         /* builder */
        //  2159: aload           schema58
        //  2161: ldc_w           "Rename melon_block"
        //  2164: ldc_w           "minecraft:melon_block"
        //  2167: ldc_w           "minecraft:melon"
        //  2170: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        //  2173: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  2176: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2179: aload_0         /* builder */
        //  2180: aload           schema58
        //  2182: ldc_w           "Rename melon_block/melon/speckled_melon"
        //  2185: ldc_w           "minecraft:melon_block"
        //  2188: ldc_w           "minecraft:melon"
        //  2191: ldc_w           "minecraft:melon"
        //  2194: ldc_w           "minecraft:melon_slice"
        //  2197: ldc_w           "minecraft:speckled_melon"
        //  2200: ldc_w           "minecraft:glistering_melon_slice"
        //  2203: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  2206: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  2209: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  2212: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2215: aload_0         /* builder */
        //  2216: sipush          1492
        //  2219: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2222: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2225: astore          schema59
        //  2227: aload_0         /* builder */
        //  2228: new             Lnet/minecraft/util/datafix/fixes/ChunkStructuresTemplateRenameFix;
        //  2231: dup            
        //  2232: aload           schema59
        //  2234: iconst_0       
        //  2235: invokespecial   net/minecraft/util/datafix/fixes/ChunkStructuresTemplateRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  2238: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2241: aload_0         /* builder */
        //  2242: sipush          1494
        //  2245: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2248: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2251: astore          schema60
        //  2253: aload_0         /* builder */
        //  2254: new             Lnet/minecraft/util/datafix/fixes/ItemStackEnchantmentNamesFix;
        //  2257: dup            
        //  2258: aload           schema60
        //  2260: iconst_0       
        //  2261: invokespecial   net/minecraft/util/datafix/fixes/ItemStackEnchantmentNamesFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  2264: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2267: aload_0         /* builder */
        //  2268: sipush          1496
        //  2271: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2274: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2277: astore          schema61
        //  2279: aload_0         /* builder */
        //  2280: new             Lnet/minecraft/util/datafix/fixes/LeavesFix;
        //  2283: dup            
        //  2284: aload           schema61
        //  2286: iconst_0       
        //  2287: invokespecial   net/minecraft/util/datafix/fixes/LeavesFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  2290: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2293: aload_0         /* builder */
        //  2294: sipush          1500
        //  2297: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2300: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2303: astore          schema62
        //  2305: aload_0         /* builder */
        //  2306: new             Lnet/minecraft/util/datafix/fixes/BlockEntityKeepPacked;
        //  2309: dup            
        //  2310: aload           schema62
        //  2312: iconst_0       
        //  2313: invokespecial   net/minecraft/util/datafix/fixes/BlockEntityKeepPacked.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  2316: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2319: aload_0         /* builder */
        //  2320: sipush          1501
        //  2323: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2326: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2329: astore          schema63
        //  2331: aload_0         /* builder */
        //  2332: new             Lnet/minecraft/util/datafix/fixes/AdvancementsFix;
        //  2335: dup            
        //  2336: aload           schema63
        //  2338: iconst_0       
        //  2339: invokespecial   net/minecraft/util/datafix/fixes/AdvancementsFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  2342: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2345: aload_0         /* builder */
        //  2346: sipush          1502
        //  2349: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2352: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2355: astore          schema64
        //  2357: aload_0         /* builder */
        //  2358: new             Lnet/minecraft/util/datafix/fixes/NamespacedTypeRenameFix;
        //  2361: dup            
        //  2362: aload           schema64
        //  2364: ldc_w           "Recipes fix"
        //  2367: getstatic       net/minecraft/util/datafix/fixes/References.RECIPE:Lcom/mojang/datafixers/DSL$TypeReference;
        //  2370: getstatic       net/minecraft/util/datafix/fixes/RecipesFix.RECIPES:Ljava/util/Map;
        //  2373: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  2376: invokespecial   net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        //  2379: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2382: aload_0         /* builder */
        //  2383: sipush          1506
        //  2386: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2389: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2392: astore          schema65
        //  2394: aload_0         /* builder */
        //  2395: new             Lnet/minecraft/util/datafix/fixes/LevelDataGeneratorOptionsFix;
        //  2398: dup            
        //  2399: aload           schema65
        //  2401: iconst_0       
        //  2402: invokespecial   net/minecraft/util/datafix/fixes/LevelDataGeneratorOptionsFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  2405: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2408: aload_0         /* builder */
        //  2409: sipush          1510
        //  2412: invokedynamic   BootstrapMethod #35, apply:()Ljava/util/function/BiFunction;
        //  2417: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2420: astore          schema66
        //  2422: aload_0         /* builder */
        //  2423: aload           schema66
        //  2425: ldc_w           "Block renamening fix"
        //  2428: getstatic       net/minecraft/util/datafix/fixes/EntityTheRenameningFix.RENAMED_BLOCKS:Ljava/util/Map;
        //  2431: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  2434: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  2437: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2440: aload_0         /* builder */
        //  2441: aload           schema66
        //  2443: ldc_w           "Item renamening fix"
        //  2446: getstatic       net/minecraft/util/datafix/fixes/EntityTheRenameningFix.RENAMED_ITEMS:Ljava/util/Map;
        //  2449: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  2452: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  2455: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2458: aload_0         /* builder */
        //  2459: new             Lnet/minecraft/util/datafix/fixes/NamespacedTypeRenameFix;
        //  2462: dup            
        //  2463: aload           schema66
        //  2465: ldc_w           "Recipes renamening fix"
        //  2468: getstatic       net/minecraft/util/datafix/fixes/References.RECIPE:Lcom/mojang/datafixers/DSL$TypeReference;
        //  2471: getstatic       net/minecraft/util/datafix/fixes/RecipesRenameningFix.RECIPES:Ljava/util/Map;
        //  2474: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  2477: invokespecial   net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        //  2480: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2483: aload_0         /* builder */
        //  2484: new             Lnet/minecraft/util/datafix/fixes/EntityTheRenameningFix;
        //  2487: dup            
        //  2488: aload           schema66
        //  2490: iconst_1       
        //  2491: invokespecial   net/minecraft/util/datafix/fixes/EntityTheRenameningFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  2494: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2497: aload_0         /* builder */
        //  2498: new             Lnet/minecraft/util/datafix/fixes/StatsRenameFix;
        //  2501: dup            
        //  2502: aload           schema66
        //  2504: ldc_w           "SwimStatsRenameFix"
        //  2507: ldc_w           "minecraft:swim_one_cm"
        //  2510: ldc_w           "minecraft:walk_on_water_one_cm"
        //  2513: ldc_w           "minecraft:dive_one_cm"
        //  2516: ldc_w           "minecraft:walk_under_water_one_cm"
        //  2519: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  2522: invokespecial   net/minecraft/util/datafix/fixes/StatsRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Map;)V
        //  2525: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2528: aload_0         /* builder */
        //  2529: sipush          1514
        //  2532: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2535: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2538: astore          schema67
        //  2540: aload_0         /* builder */
        //  2541: new             Lnet/minecraft/util/datafix/fixes/ScoreboardDisplayNameFix;
        //  2544: dup            
        //  2545: aload           schema67
        //  2547: ldc_w           "ObjectiveDisplayNameFix"
        //  2550: getstatic       net/minecraft/util/datafix/fixes/References.OBJECTIVE:Lcom/mojang/datafixers/DSL$TypeReference;
        //  2553: invokespecial   net/minecraft/util/datafix/fixes/ScoreboardDisplayNameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  2556: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2559: aload_0         /* builder */
        //  2560: new             Lnet/minecraft/util/datafix/fixes/ScoreboardDisplayNameFix;
        //  2563: dup            
        //  2564: aload           schema67
        //  2566: ldc_w           "TeamDisplayNameFix"
        //  2569: getstatic       net/minecraft/util/datafix/fixes/References.TEAM:Lcom/mojang/datafixers/DSL$TypeReference;
        //  2572: invokespecial   net/minecraft/util/datafix/fixes/ScoreboardDisplayNameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  2575: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2578: aload_0         /* builder */
        //  2579: new             Lnet/minecraft/util/datafix/fixes/ObjectiveRenderTypeFix;
        //  2582: dup            
        //  2583: aload           schema67
        //  2585: invokespecial   net/minecraft/util/datafix/fixes/ObjectiveRenderTypeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  2588: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2591: aload_0         /* builder */
        //  2592: sipush          1515
        //  2595: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2598: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2601: astore          schema68
        //  2603: aload_0         /* builder */
        //  2604: aload           schema68
        //  2606: ldc_w           "Rename coral fan blocks"
        //  2609: getstatic       net/minecraft/util/datafix/fixes/RenamedCoralFansFix.RENAMED_IDS:Ljava/util/Map;
        //  2612: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  2615: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  2618: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2621: aload_0         /* builder */
        //  2622: sipush          1624
        //  2625: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2628: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2631: astore          schema69
        //  2633: aload_0         /* builder */
        //  2634: new             Lnet/minecraft/util/datafix/fixes/TrappedChestBlockEntityFix;
        //  2637: dup            
        //  2638: aload           schema69
        //  2640: iconst_0       
        //  2641: invokespecial   net/minecraft/util/datafix/fixes/TrappedChestBlockEntityFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  2644: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2647: aload_0         /* builder */
        //  2648: sipush          1800
        //  2651: invokedynamic   BootstrapMethod #36, apply:()Ljava/util/function/BiFunction;
        //  2656: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2659: astore          schema70
        //  2661: aload_0         /* builder */
        //  2662: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  2665: dup            
        //  2666: aload           schema70
        //  2668: ldc_w           "Added 1.14 mobs fix"
        //  2671: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  2674: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  2677: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2680: aload_0         /* builder */
        //  2681: aload           schema70
        //  2683: ldc_w           "Rename dye items"
        //  2686: getstatic       net/minecraft/util/datafix/fixes/DyeItemRenameFix.RENAMED_IDS:Ljava/util/Map;
        //  2689: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  2692: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  2695: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2698: aload_0         /* builder */
        //  2699: sipush          1801
        //  2702: invokedynamic   BootstrapMethod #37, apply:()Ljava/util/function/BiFunction;
        //  2707: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2710: astore          schema71
        //  2712: aload_0         /* builder */
        //  2713: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  2716: dup            
        //  2717: aload           schema71
        //  2719: ldc_w           "Added Illager Beast"
        //  2722: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  2725: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  2728: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2731: aload_0         /* builder */
        //  2732: sipush          1802
        //  2735: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2738: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2741: astore          schema72
        //  2743: aload_0         /* builder */
        //  2744: aload           schema72
        //  2746: ldc_w           "Rename sign blocks & stone slabs"
        //  2749: ldc_w           "minecraft:stone_slab"
        //  2752: ldc_w           "minecraft:smooth_stone_slab"
        //  2755: ldc_w           "minecraft:sign"
        //  2758: ldc_w           "minecraft:oak_sign"
        //  2761: ldc_w           "minecraft:wall_sign"
        //  2764: ldc_w           "minecraft:oak_wall_sign"
        //  2767: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  2770: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  2773: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  2776: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2779: aload_0         /* builder */
        //  2780: aload           schema72
        //  2782: ldc_w           "Rename sign item & stone slabs"
        //  2785: ldc_w           "minecraft:stone_slab"
        //  2788: ldc_w           "minecraft:smooth_stone_slab"
        //  2791: ldc_w           "minecraft:sign"
        //  2794: ldc_w           "minecraft:oak_sign"
        //  2797: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  2800: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  2803: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  2806: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2809: aload_0         /* builder */
        //  2810: sipush          1803
        //  2813: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2816: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2819: astore          schema73
        //  2821: aload_0         /* builder */
        //  2822: new             Lnet/minecraft/util/datafix/fixes/ItemLoreFix;
        //  2825: dup            
        //  2826: aload           schema73
        //  2828: invokespecial   net/minecraft/util/datafix/fixes/ItemLoreFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  2831: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2834: aload_0         /* builder */
        //  2835: sipush          1904
        //  2838: invokedynamic   BootstrapMethod #38, apply:()Ljava/util/function/BiFunction;
        //  2843: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2846: astore          schema74
        //  2848: aload_0         /* builder */
        //  2849: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  2852: dup            
        //  2853: aload           schema74
        //  2855: ldc_w           "Added Cats"
        //  2858: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  2861: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  2864: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2867: aload_0         /* builder */
        //  2868: new             Lnet/minecraft/util/datafix/fixes/EntityCatSplitFix;
        //  2871: dup            
        //  2872: aload           schema74
        //  2874: iconst_0       
        //  2875: invokespecial   net/minecraft/util/datafix/fixes/EntityCatSplitFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  2878: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2881: aload_0         /* builder */
        //  2882: sipush          1905
        //  2885: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2888: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2891: astore          schema75
        //  2893: aload_0         /* builder */
        //  2894: new             Lnet/minecraft/util/datafix/fixes/ChunkStatusFix;
        //  2897: dup            
        //  2898: aload           schema75
        //  2900: iconst_0       
        //  2901: invokespecial   net/minecraft/util/datafix/fixes/ChunkStatusFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  2904: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2907: aload_0         /* builder */
        //  2908: sipush          1906
        //  2911: invokedynamic   BootstrapMethod #39, apply:()Ljava/util/function/BiFunction;
        //  2916: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2919: astore          schema76
        //  2921: aload_0         /* builder */
        //  2922: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  2925: dup            
        //  2926: aload           schema76
        //  2928: ldc_w           "Add POI Blocks"
        //  2931: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  2934: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  2937: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2940: aload_0         /* builder */
        //  2941: sipush          1909
        //  2944: invokedynamic   BootstrapMethod #40, apply:()Ljava/util/function/BiFunction;
        //  2949: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2952: astore          schema77
        //  2954: aload_0         /* builder */
        //  2955: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  2958: dup            
        //  2959: aload           schema77
        //  2961: ldc_w           "Add jigsaw"
        //  2964: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  2967: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  2970: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2973: aload_0         /* builder */
        //  2974: sipush          1911
        //  2977: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  2980: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  2983: astore          schema78
        //  2985: aload_0         /* builder */
        //  2986: new             Lnet/minecraft/util/datafix/fixes/ChunkStatusFix2;
        //  2989: dup            
        //  2990: aload           schema78
        //  2992: iconst_0       
        //  2993: invokespecial   net/minecraft/util/datafix/fixes/ChunkStatusFix2.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  2996: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  2999: aload_0         /* builder */
        //  3000: sipush          1914
        //  3003: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3006: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3009: astore          schema79
        //  3011: aload_0         /* builder */
        //  3012: new             Lnet/minecraft/util/datafix/fixes/WeaponSmithChestLootTableFix;
        //  3015: dup            
        //  3016: aload           schema79
        //  3018: iconst_0       
        //  3019: invokespecial   net/minecraft/util/datafix/fixes/WeaponSmithChestLootTableFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3022: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3025: aload_0         /* builder */
        //  3026: sipush          1917
        //  3029: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3032: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3035: astore          schema80
        //  3037: aload_0         /* builder */
        //  3038: new             Lnet/minecraft/util/datafix/fixes/CatTypeFix;
        //  3041: dup            
        //  3042: aload           schema80
        //  3044: iconst_0       
        //  3045: invokespecial   net/minecraft/util/datafix/fixes/CatTypeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3048: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3051: aload_0         /* builder */
        //  3052: sipush          1918
        //  3055: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3058: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3061: astore          schema81
        //  3063: aload_0         /* builder */
        //  3064: new             Lnet/minecraft/util/datafix/fixes/VillagerDataFix;
        //  3067: dup            
        //  3068: aload           schema81
        //  3070: ldc_w           "minecraft:villager"
        //  3073: invokespecial   net/minecraft/util/datafix/fixes/VillagerDataFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        //  3076: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3079: aload_0         /* builder */
        //  3080: new             Lnet/minecraft/util/datafix/fixes/VillagerDataFix;
        //  3083: dup            
        //  3084: aload           schema81
        //  3086: ldc_w           "minecraft:zombie_villager"
        //  3089: invokespecial   net/minecraft/util/datafix/fixes/VillagerDataFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        //  3092: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3095: aload_0         /* builder */
        //  3096: sipush          1920
        //  3099: invokedynamic   BootstrapMethod #41, apply:()Ljava/util/function/BiFunction;
        //  3104: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3107: astore          schema82
        //  3109: aload_0         /* builder */
        //  3110: new             Lnet/minecraft/util/datafix/fixes/NewVillageFix;
        //  3113: dup            
        //  3114: aload           schema82
        //  3116: iconst_0       
        //  3117: invokespecial   net/minecraft/util/datafix/fixes/NewVillageFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3120: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3123: aload_0         /* builder */
        //  3124: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  3127: dup            
        //  3128: aload           schema82
        //  3130: ldc_w           "Add campfire"
        //  3133: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  3136: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  3139: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3142: aload_0         /* builder */
        //  3143: sipush          1925
        //  3146: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3149: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3152: astore          schema83
        //  3154: aload_0         /* builder */
        //  3155: new             Lnet/minecraft/util/datafix/fixes/MapIdFix;
        //  3158: dup            
        //  3159: aload           schema83
        //  3161: invokespecial   net/minecraft/util/datafix/fixes/MapIdFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  3164: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3167: aload_0         /* builder */
        //  3168: sipush          1928
        //  3171: invokedynamic   BootstrapMethod #42, apply:()Ljava/util/function/BiFunction;
        //  3176: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3179: astore          schema84
        //  3181: aload_0         /* builder */
        //  3182: new             Lnet/minecraft/util/datafix/fixes/EntityRavagerRenameFix;
        //  3185: dup            
        //  3186: aload           schema84
        //  3188: iconst_1       
        //  3189: invokespecial   net/minecraft/util/datafix/fixes/EntityRavagerRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3192: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3195: aload_0         /* builder */
        //  3196: aload           schema84
        //  3198: ldc_w           "Rename ravager egg item"
        //  3201: getstatic       net/minecraft/util/datafix/fixes/EntityRavagerRenameFix.RENAMED_IDS:Ljava/util/Map;
        //  3204: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  3207: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  3210: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3213: aload_0         /* builder */
        //  3214: sipush          1929
        //  3217: invokedynamic   BootstrapMethod #43, apply:()Ljava/util/function/BiFunction;
        //  3222: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3225: astore          schema85
        //  3227: aload_0         /* builder */
        //  3228: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  3231: dup            
        //  3232: aload           schema85
        //  3234: ldc_w           "Add Wandering Trader and Trader Llama"
        //  3237: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  3240: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  3243: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3246: aload_0         /* builder */
        //  3247: sipush          1931
        //  3250: invokedynamic   BootstrapMethod #44, apply:()Ljava/util/function/BiFunction;
        //  3255: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3258: astore          schema86
        //  3260: aload_0         /* builder */
        //  3261: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  3264: dup            
        //  3265: aload           schema86
        //  3267: ldc_w           "Added Fox"
        //  3270: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  3273: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  3276: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3279: aload_0         /* builder */
        //  3280: sipush          1936
        //  3283: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3286: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3289: astore          schema87
        //  3291: aload_0         /* builder */
        //  3292: new             Lnet/minecraft/util/datafix/fixes/OptionsAddTextBackgroundFix;
        //  3295: dup            
        //  3296: aload           schema87
        //  3298: iconst_0       
        //  3299: invokespecial   net/minecraft/util/datafix/fixes/OptionsAddTextBackgroundFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3302: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3305: aload_0         /* builder */
        //  3306: sipush          1946
        //  3309: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3312: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3315: astore          schema88
        //  3317: aload_0         /* builder */
        //  3318: new             Lnet/minecraft/util/datafix/fixes/ReorganizePoi;
        //  3321: dup            
        //  3322: aload           schema88
        //  3324: iconst_0       
        //  3325: invokespecial   net/minecraft/util/datafix/fixes/ReorganizePoi.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3328: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3331: aload_0         /* builder */
        //  3332: sipush          1948
        //  3335: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3338: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3341: astore          schema89
        //  3343: aload_0         /* builder */
        //  3344: new             Lnet/minecraft/util/datafix/fixes/OminousBannerRenameFix;
        //  3347: dup            
        //  3348: aload           schema89
        //  3350: invokespecial   net/minecraft/util/datafix/fixes/OminousBannerRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  3353: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3356: aload_0         /* builder */
        //  3357: sipush          1953
        //  3360: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3363: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3366: astore          schema90
        //  3368: aload_0         /* builder */
        //  3369: new             Lnet/minecraft/util/datafix/fixes/OminousBannerBlockEntityRenameFix;
        //  3372: dup            
        //  3373: aload           schema90
        //  3375: iconst_0       
        //  3376: invokespecial   net/minecraft/util/datafix/fixes/OminousBannerBlockEntityRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3379: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3382: aload_0         /* builder */
        //  3383: sipush          1955
        //  3386: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3389: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3392: astore          schema91
        //  3394: aload_0         /* builder */
        //  3395: new             Lnet/minecraft/util/datafix/fixes/VillagerRebuildLevelAndXpFix;
        //  3398: dup            
        //  3399: aload           schema91
        //  3401: iconst_0       
        //  3402: invokespecial   net/minecraft/util/datafix/fixes/VillagerRebuildLevelAndXpFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3405: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3408: aload_0         /* builder */
        //  3409: new             Lnet/minecraft/util/datafix/fixes/ZombieVillagerRebuildXpFix;
        //  3412: dup            
        //  3413: aload           schema91
        //  3415: iconst_0       
        //  3416: invokespecial   net/minecraft/util/datafix/fixes/ZombieVillagerRebuildXpFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3419: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3422: aload_0         /* builder */
        //  3423: sipush          1961
        //  3426: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3429: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3432: astore          schema92
        //  3434: aload_0         /* builder */
        //  3435: new             Lnet/minecraft/util/datafix/fixes/ChunkLightRemoveFix;
        //  3438: dup            
        //  3439: aload           schema92
        //  3441: iconst_0       
        //  3442: invokespecial   net/minecraft/util/datafix/fixes/ChunkLightRemoveFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3445: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3448: aload_0         /* builder */
        //  3449: sipush          1963
        //  3452: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3455: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3458: astore          schema93
        //  3460: aload_0         /* builder */
        //  3461: new             Lnet/minecraft/util/datafix/fixes/RemoveGolemGossipFix;
        //  3464: dup            
        //  3465: aload           schema93
        //  3467: iconst_0       
        //  3468: invokespecial   net/minecraft/util/datafix/fixes/RemoveGolemGossipFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3471: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3474: aload_0         /* builder */
        //  3475: sipush          2100
        //  3478: invokedynamic   BootstrapMethod #45, apply:()Ljava/util/function/BiFunction;
        //  3483: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3486: astore          schema94
        //  3488: aload_0         /* builder */
        //  3489: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  3492: dup            
        //  3493: aload           schema94
        //  3495: ldc_w           "Added Bee and Bee Stinger"
        //  3498: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  3501: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  3504: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3507: aload_0         /* builder */
        //  3508: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  3511: dup            
        //  3512: aload           schema94
        //  3514: ldc_w           "Add beehive"
        //  3517: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  3520: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  3523: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3526: aload_0         /* builder */
        //  3527: new             Lnet/minecraft/util/datafix/fixes/NamespacedTypeRenameFix;
        //  3530: dup            
        //  3531: aload           schema94
        //  3533: ldc_w           "Rename sugar recipe"
        //  3536: getstatic       net/minecraft/util/datafix/fixes/References.RECIPE:Lcom/mojang/datafixers/DSL$TypeReference;
        //  3539: ldc_w           "minecraft:sugar"
        //  3542: ldc_w           "minecraft:sugar_from_sugar_cane"
        //  3545: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        //  3548: invokespecial   net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        //  3551: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3554: aload_0         /* builder */
        //  3555: new             Lnet/minecraft/util/datafix/fixes/AdvancementsRenameFix;
        //  3558: dup            
        //  3559: aload           schema94
        //  3561: iconst_0       
        //  3562: ldc_w           "Rename sugar recipe advancement"
        //  3565: ldc_w           "minecraft:recipes/misc/sugar"
        //  3568: ldc_w           "minecraft:recipes/misc/sugar_from_sugar_cane"
        //  3571: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        //  3574: invokespecial   net/minecraft/util/datafix/fixes/AdvancementsRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;Ljava/util/function/Function;)V
        //  3577: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3580: aload_0         /* builder */
        //  3581: sipush          2202
        //  3584: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3587: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3590: astore          schema95
        //  3592: aload_0         /* builder */
        //  3593: new             Lnet/minecraft/util/datafix/fixes/ChunkBiomeFix;
        //  3596: dup            
        //  3597: aload           schema95
        //  3599: iconst_0       
        //  3600: invokespecial   net/minecraft/util/datafix/fixes/ChunkBiomeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3603: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3606: aload_0         /* builder */
        //  3607: sipush          2209
        //  3610: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3613: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3616: astore          schema96
        //  3618: ldc_w           "minecraft:bee_hive"
        //  3621: ldc_w           "minecraft:beehive"
        //  3624: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        //  3627: astore          unaryOperator
        //  3629: aload_0         /* builder */
        //  3630: aload           schema96
        //  3632: ldc_w           "Rename bee_hive item to beehive"
        //  3635: aload           unaryOperator
        //  3637: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  3640: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3643: aload_0         /* builder */
        //  3644: new             Lnet/minecraft/util/datafix/fixes/PoiTypeRenameFix;
        //  3647: dup            
        //  3648: aload           schema96
        //  3650: ldc_w           "Rename bee_hive poi to beehive"
        //  3653: aload           unaryOperator
        //  3655: invokespecial   net/minecraft/util/datafix/fixes/PoiTypeRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)V
        //  3658: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3661: aload_0         /* builder */
        //  3662: aload           schema96
        //  3664: ldc_w           "Rename bee_hive block to beehive"
        //  3667: aload           unaryOperator
        //  3669: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  3672: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3675: aload_0         /* builder */
        //  3676: sipush          2211
        //  3679: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3682: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3685: astore          schema97
        //  3687: aload_0         /* builder */
        //  3688: new             Lnet/minecraft/util/datafix/fixes/StructureReferenceCountFix;
        //  3691: dup            
        //  3692: aload           schema97
        //  3694: iconst_0       
        //  3695: invokespecial   net/minecraft/util/datafix/fixes/StructureReferenceCountFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3698: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3701: aload_0         /* builder */
        //  3702: sipush          2218
        //  3705: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3708: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3711: astore          schema98
        //  3713: aload_0         /* builder */
        //  3714: new             Lnet/minecraft/util/datafix/fixes/ForcePoiRebuild;
        //  3717: dup            
        //  3718: aload           schema98
        //  3720: iconst_0       
        //  3721: invokespecial   net/minecraft/util/datafix/fixes/ForcePoiRebuild.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3724: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3727: aload_0         /* builder */
        //  3728: sipush          2501
        //  3731: invokedynamic   BootstrapMethod #46, apply:()Ljava/util/function/BiFunction;
        //  3736: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3739: astore          schema99
        //  3741: aload_0         /* builder */
        //  3742: new             Lnet/minecraft/util/datafix/fixes/FurnaceRecipeFix;
        //  3745: dup            
        //  3746: aload           schema99
        //  3748: iconst_1       
        //  3749: invokespecial   net/minecraft/util/datafix/fixes/FurnaceRecipeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3752: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3755: aload_0         /* builder */
        //  3756: sipush          2502
        //  3759: invokedynamic   BootstrapMethod #47, apply:()Ljava/util/function/BiFunction;
        //  3764: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3767: astore          schema100
        //  3769: aload_0         /* builder */
        //  3770: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  3773: dup            
        //  3774: aload           schema100
        //  3776: ldc_w           "Added Hoglin"
        //  3779: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  3782: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  3785: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3788: aload_0         /* builder */
        //  3789: sipush          2503
        //  3792: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3795: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3798: astore          schema101
        //  3800: aload_0         /* builder */
        //  3801: new             Lnet/minecraft/util/datafix/fixes/WallPropertyFix;
        //  3804: dup            
        //  3805: aload           schema101
        //  3807: iconst_0       
        //  3808: invokespecial   net/minecraft/util/datafix/fixes/WallPropertyFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  3811: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3814: aload_0         /* builder */
        //  3815: new             Lnet/minecraft/util/datafix/fixes/AdvancementsRenameFix;
        //  3818: dup            
        //  3819: aload           schema101
        //  3821: iconst_0       
        //  3822: ldc_w           "Composter category change"
        //  3825: ldc_w           "minecraft:recipes/misc/composter"
        //  3828: ldc_w           "minecraft:recipes/decorations/composter"
        //  3831: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        //  3834: invokespecial   net/minecraft/util/datafix/fixes/AdvancementsRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;Ljava/util/function/Function;)V
        //  3837: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3840: aload_0         /* builder */
        //  3841: sipush          2505
        //  3844: invokedynamic   BootstrapMethod #48, apply:()Ljava/util/function/BiFunction;
        //  3849: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3852: astore          schema102
        //  3854: aload_0         /* builder */
        //  3855: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  3858: dup            
        //  3859: aload           schema102
        //  3861: ldc_w           "Added Piglin"
        //  3864: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  3867: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  3870: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3873: aload_0         /* builder */
        //  3874: new             Lnet/minecraft/util/datafix/fixes/MemoryExpiryDataFix;
        //  3877: dup            
        //  3878: aload           schema102
        //  3880: ldc_w           "minecraft:villager"
        //  3883: invokespecial   net/minecraft/util/datafix/fixes/MemoryExpiryDataFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        //  3886: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3889: aload_0         /* builder */
        //  3890: sipush          2508
        //  3893: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  3896: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3899: astore          schema103
        //  3901: aload_0         /* builder */
        //  3902: aload           schema103
        //  3904: ldc_w           "Renamed fungi items to fungus"
        //  3907: ldc_w           "minecraft:warped_fungi"
        //  3910: ldc_w           "minecraft:warped_fungus"
        //  3913: ldc_w           "minecraft:crimson_fungi"
        //  3916: ldc_w           "minecraft:crimson_fungus"
        //  3919: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  3922: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  3925: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  3928: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3931: aload_0         /* builder */
        //  3932: aload           schema103
        //  3934: ldc_w           "Renamed fungi blocks to fungus"
        //  3937: ldc_w           "minecraft:warped_fungi"
        //  3940: ldc_w           "minecraft:warped_fungus"
        //  3943: ldc_w           "minecraft:crimson_fungi"
        //  3946: ldc_w           "minecraft:crimson_fungus"
        //  3949: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  3952: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  3955: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  3958: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3961: aload_0         /* builder */
        //  3962: sipush          2509
        //  3965: invokedynamic   BootstrapMethod #49, apply:()Ljava/util/function/BiFunction;
        //  3970: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  3973: astore          schema104
        //  3975: aload_0         /* builder */
        //  3976: new             Lnet/minecraft/util/datafix/fixes/EntityZombifiedPiglinRenameFix;
        //  3979: dup            
        //  3980: aload           schema104
        //  3982: invokespecial   net/minecraft/util/datafix/fixes/EntityZombifiedPiglinRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  3985: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  3988: aload_0         /* builder */
        //  3989: aload           schema104
        //  3991: ldc_w           "Rename zombie pigman egg item"
        //  3994: getstatic       net/minecraft/util/datafix/fixes/EntityZombifiedPiglinRenameFix.RENAMED_IDS:Ljava/util/Map;
        //  3997: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  4000: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  4003: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4006: aload_0         /* builder */
        //  4007: sipush          2511
        //  4010: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4013: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4016: astore          schema105
        //  4018: aload_0         /* builder */
        //  4019: new             Lnet/minecraft/util/datafix/fixes/EntityProjectileOwnerFix;
        //  4022: dup            
        //  4023: aload           schema105
        //  4025: invokespecial   net/minecraft/util/datafix/fixes/EntityProjectileOwnerFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4028: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4031: aload_0         /* builder */
        //  4032: sipush          2511
        //  4035: iconst_1       
        //  4036: invokedynamic   BootstrapMethod #50, apply:()Ljava/util/function/BiFunction;
        //  4041: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4044: astore          schema106
        //  4046: aload_0         /* builder */
        //  4047: new             Lnet/minecraft/util/datafix/fixes/NamedEntityConvertUncheckedFix;
        //  4050: dup            
        //  4051: aload           schema106
        //  4053: ldc_w           "SplashPotionItemFieldRenameFix"
        //  4056: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  4059: ldc_w           "minecraft:potion"
        //  4062: invokespecial   net/minecraft/util/datafix/fixes/NamedEntityConvertUncheckedFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;)V
        //  4065: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4068: aload_0         /* builder */
        //  4069: sipush          2514
        //  4072: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4075: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4078: astore          schema107
        //  4080: aload_0         /* builder */
        //  4081: new             Lnet/minecraft/util/datafix/fixes/EntityUUIDFix;
        //  4084: dup            
        //  4085: aload           schema107
        //  4087: invokespecial   net/minecraft/util/datafix/fixes/EntityUUIDFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4090: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4093: aload_0         /* builder */
        //  4094: new             Lnet/minecraft/util/datafix/fixes/BlockEntityUUIDFix;
        //  4097: dup            
        //  4098: aload           schema107
        //  4100: invokespecial   net/minecraft/util/datafix/fixes/BlockEntityUUIDFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4103: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4106: aload_0         /* builder */
        //  4107: new             Lnet/minecraft/util/datafix/fixes/PlayerUUIDFix;
        //  4110: dup            
        //  4111: aload           schema107
        //  4113: invokespecial   net/minecraft/util/datafix/fixes/PlayerUUIDFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4116: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4119: aload_0         /* builder */
        //  4120: new             Lnet/minecraft/util/datafix/fixes/LevelUUIDFix;
        //  4123: dup            
        //  4124: aload           schema107
        //  4126: invokespecial   net/minecraft/util/datafix/fixes/LevelUUIDFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4129: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4132: aload_0         /* builder */
        //  4133: new             Lnet/minecraft/util/datafix/fixes/SavedDataUUIDFix;
        //  4136: dup            
        //  4137: aload           schema107
        //  4139: invokespecial   net/minecraft/util/datafix/fixes/SavedDataUUIDFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4142: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4145: aload_0         /* builder */
        //  4146: new             Lnet/minecraft/util/datafix/fixes/ItemStackUUIDFix;
        //  4149: dup            
        //  4150: aload           schema107
        //  4152: invokespecial   net/minecraft/util/datafix/fixes/ItemStackUUIDFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4155: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4158: aload_0         /* builder */
        //  4159: sipush          2516
        //  4162: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4165: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4168: astore          schema108
        //  4170: aload_0         /* builder */
        //  4171: new             Lnet/minecraft/util/datafix/fixes/GossipUUIDFix;
        //  4174: dup            
        //  4175: aload           schema108
        //  4177: ldc_w           "minecraft:villager"
        //  4180: invokespecial   net/minecraft/util/datafix/fixes/GossipUUIDFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        //  4183: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4186: aload_0         /* builder */
        //  4187: new             Lnet/minecraft/util/datafix/fixes/GossipUUIDFix;
        //  4190: dup            
        //  4191: aload           schema108
        //  4193: ldc_w           "minecraft:zombie_villager"
        //  4196: invokespecial   net/minecraft/util/datafix/fixes/GossipUUIDFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        //  4199: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4202: aload_0         /* builder */
        //  4203: sipush          2518
        //  4206: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4209: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4212: astore          schema109
        //  4214: aload_0         /* builder */
        //  4215: new             Lnet/minecraft/util/datafix/fixes/JigsawPropertiesFix;
        //  4218: dup            
        //  4219: aload           schema109
        //  4221: iconst_0       
        //  4222: invokespecial   net/minecraft/util/datafix/fixes/JigsawPropertiesFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  4225: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4228: aload_0         /* builder */
        //  4229: new             Lnet/minecraft/util/datafix/fixes/JigsawRotationFix;
        //  4232: dup            
        //  4233: aload           schema109
        //  4235: invokespecial   net/minecraft/util/datafix/fixes/JigsawRotationFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4238: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4241: aload_0         /* builder */
        //  4242: sipush          2519
        //  4245: invokedynamic   BootstrapMethod #51, apply:()Ljava/util/function/BiFunction;
        //  4250: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4253: astore          schema110
        //  4255: aload_0         /* builder */
        //  4256: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  4259: dup            
        //  4260: aload           schema110
        //  4262: ldc_w           "Added Strider"
        //  4265: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  4268: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  4271: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4274: aload_0         /* builder */
        //  4275: sipush          2522
        //  4278: invokedynamic   BootstrapMethod #52, apply:()Ljava/util/function/BiFunction;
        //  4283: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4286: astore          schema111
        //  4288: aload_0         /* builder */
        //  4289: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  4292: dup            
        //  4293: aload           schema111
        //  4295: ldc_w           "Added Zoglin"
        //  4298: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  4301: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  4304: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4307: aload_0         /* builder */
        //  4308: sipush          2523
        //  4311: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4314: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4317: astore          schema112
        //  4319: aload_0         /* builder */
        //  4320: new             Lnet/minecraft/util/datafix/fixes/AttributesRenameLegacy;
        //  4323: dup            
        //  4324: aload           schema112
        //  4326: ldc_w           "Attribute renames"
        //  4329: invokestatic    com/google/common/collect/ImmutableMap.builder:()Lcom/google/common/collect/ImmutableMap$Builder;
        //  4332: ldc_w           "generic.maxHealth"
        //  4335: ldc_w           "minecraft:generic.max_health"
        //  4338: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4341: ldc_w           "Max Health"
        //  4344: ldc_w           "minecraft:generic.max_health"
        //  4347: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4350: ldc_w           "zombie.spawnReinforcements"
        //  4353: ldc_w           "minecraft:zombie.spawn_reinforcements"
        //  4356: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4359: ldc_w           "Spawn Reinforcements Chance"
        //  4362: ldc_w           "minecraft:zombie.spawn_reinforcements"
        //  4365: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4368: ldc_w           "horse.jumpStrength"
        //  4371: ldc_w           "minecraft:horse.jump_strength"
        //  4374: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4377: ldc_w           "Jump Strength"
        //  4380: ldc_w           "minecraft:horse.jump_strength"
        //  4383: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4386: ldc_w           "generic.followRange"
        //  4389: ldc_w           "minecraft:generic.follow_range"
        //  4392: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4395: ldc_w           "Follow Range"
        //  4398: ldc_w           "minecraft:generic.follow_range"
        //  4401: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4404: ldc_w           "generic.knockbackResistance"
        //  4407: ldc_w           "minecraft:generic.knockback_resistance"
        //  4410: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4413: ldc_w           "Knockback Resistance"
        //  4416: ldc_w           "minecraft:generic.knockback_resistance"
        //  4419: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4422: ldc_w           "generic.movementSpeed"
        //  4425: ldc_w           "minecraft:generic.movement_speed"
        //  4428: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4431: ldc_w           "Movement Speed"
        //  4434: ldc_w           "minecraft:generic.movement_speed"
        //  4437: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4440: ldc_w           "generic.flyingSpeed"
        //  4443: ldc_w           "minecraft:generic.flying_speed"
        //  4446: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4449: ldc_w           "Flying Speed"
        //  4452: ldc_w           "minecraft:generic.flying_speed"
        //  4455: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4458: ldc_w           "generic.attackDamage"
        //  4461: ldc_w           "minecraft:generic.attack_damage"
        //  4464: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4467: ldc_w           "generic.attackKnockback"
        //  4470: ldc_w           "minecraft:generic.attack_knockback"
        //  4473: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4476: ldc_w           "generic.attackSpeed"
        //  4479: ldc_w           "minecraft:generic.attack_speed"
        //  4482: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4485: ldc_w           "generic.armorToughness"
        //  4488: ldc_w           "minecraft:generic.armor_toughness"
        //  4491: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  4494: invokevirtual   com/google/common/collect/ImmutableMap$Builder.build:()Lcom/google/common/collect/ImmutableMap;
        //  4497: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamerNoNamespace:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  4500: invokespecial   net/minecraft/util/datafix/fixes/AttributesRenameLegacy.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/UnaryOperator;)V
        //  4503: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4506: aload_0         /* builder */
        //  4507: sipush          2527
        //  4510: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4513: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4516: astore          schema113
        //  4518: aload_0         /* builder */
        //  4519: new             Lnet/minecraft/util/datafix/fixes/BitStorageAlignFix;
        //  4522: dup            
        //  4523: aload           schema113
        //  4525: invokespecial   net/minecraft/util/datafix/fixes/BitStorageAlignFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4528: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4531: aload_0         /* builder */
        //  4532: sipush          2528
        //  4535: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4538: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4541: astore          schema114
        //  4543: aload_0         /* builder */
        //  4544: aload           schema114
        //  4546: ldc_w           "Rename soul fire torch and soul fire lantern"
        //  4549: ldc_w           "minecraft:soul_fire_torch"
        //  4552: ldc_w           "minecraft:soul_torch"
        //  4555: ldc_w           "minecraft:soul_fire_lantern"
        //  4558: ldc_w           "minecraft:soul_lantern"
        //  4561: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  4564: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  4567: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  4570: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4573: aload_0         /* builder */
        //  4574: aload           schema114
        //  4576: ldc_w           "Rename soul fire torch and soul fire lantern"
        //  4579: ldc_w           "minecraft:soul_fire_torch"
        //  4582: ldc_w           "minecraft:soul_torch"
        //  4585: ldc_w           "minecraft:soul_fire_wall_torch"
        //  4588: ldc_w           "minecraft:soul_wall_torch"
        //  4591: ldc_w           "minecraft:soul_fire_lantern"
        //  4594: ldc_w           "minecraft:soul_lantern"
        //  4597: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  4600: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  4603: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  4606: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4609: aload_0         /* builder */
        //  4610: sipush          2529
        //  4613: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4616: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4619: astore          schema115
        //  4621: aload_0         /* builder */
        //  4622: new             Lnet/minecraft/util/datafix/fixes/StriderGravityFix;
        //  4625: dup            
        //  4626: aload           schema115
        //  4628: iconst_0       
        //  4629: invokespecial   net/minecraft/util/datafix/fixes/StriderGravityFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  4632: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4635: aload_0         /* builder */
        //  4636: sipush          2531
        //  4639: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4642: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4645: astore          schema116
        //  4647: aload_0         /* builder */
        //  4648: new             Lnet/minecraft/util/datafix/fixes/RedstoneWireConnectionsFix;
        //  4651: dup            
        //  4652: aload           schema116
        //  4654: invokespecial   net/minecraft/util/datafix/fixes/RedstoneWireConnectionsFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4657: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4660: aload_0         /* builder */
        //  4661: sipush          2533
        //  4664: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4667: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4670: astore          schema117
        //  4672: aload_0         /* builder */
        //  4673: new             Lnet/minecraft/util/datafix/fixes/VillagerFollowRangeFix;
        //  4676: dup            
        //  4677: aload           schema117
        //  4679: invokespecial   net/minecraft/util/datafix/fixes/VillagerFollowRangeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4682: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4685: aload_0         /* builder */
        //  4686: sipush          2535
        //  4689: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4692: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4695: astore          schema118
        //  4697: aload_0         /* builder */
        //  4698: new             Lnet/minecraft/util/datafix/fixes/EntityShulkerRotationFix;
        //  4701: dup            
        //  4702: aload           schema118
        //  4704: invokespecial   net/minecraft/util/datafix/fixes/EntityShulkerRotationFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4707: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4710: aload_0         /* builder */
        //  4711: sipush          2537
        //  4714: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4717: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4720: astore          schema119
        //  4722: aload_0         /* builder */
        //  4723: new             Lnet/minecraft/util/datafix/fixes/LegacyDimensionIdFix;
        //  4726: dup            
        //  4727: aload           schema119
        //  4729: invokespecial   net/minecraft/util/datafix/fixes/LegacyDimensionIdFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4732: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4735: aload_0         /* builder */
        //  4736: sipush          2538
        //  4739: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4742: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4745: astore          schema120
        //  4747: aload_0         /* builder */
        //  4748: new             Lnet/minecraft/util/datafix/fixes/LevelLegacyWorldGenSettingsFix;
        //  4751: dup            
        //  4752: aload           schema120
        //  4754: invokespecial   net/minecraft/util/datafix/fixes/LevelLegacyWorldGenSettingsFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4757: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4760: aload_0         /* builder */
        //  4761: sipush          2550
        //  4764: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4767: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4770: astore          schema121
        //  4772: aload_0         /* builder */
        //  4773: new             Lnet/minecraft/util/datafix/fixes/WorldGenSettingsFix;
        //  4776: dup            
        //  4777: aload           schema121
        //  4779: invokespecial   net/minecraft/util/datafix/fixes/WorldGenSettingsFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4782: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4785: aload_0         /* builder */
        //  4786: sipush          2551
        //  4789: invokedynamic   BootstrapMethod #53, apply:()Ljava/util/function/BiFunction;
        //  4794: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4797: astore          schema122
        //  4799: aload_0         /* builder */
        //  4800: new             Lnet/minecraft/util/datafix/fixes/WriteAndReadFix;
        //  4803: dup            
        //  4804: aload           schema122
        //  4806: ldc_w           "add types to WorldGenData"
        //  4809: getstatic       net/minecraft/util/datafix/fixes/References.WORLD_GEN_SETTINGS:Lcom/mojang/datafixers/DSL$TypeReference;
        //  4812: invokespecial   net/minecraft/util/datafix/fixes/WriteAndReadFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  4815: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4818: aload_0         /* builder */
        //  4819: sipush          2552
        //  4822: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4825: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4828: astore          schema123
        //  4830: aload_0         /* builder */
        //  4831: new             Lnet/minecraft/util/datafix/fixes/NamespacedTypeRenameFix;
        //  4834: dup            
        //  4835: aload           schema123
        //  4837: ldc_w           "Nether biome rename"
        //  4840: getstatic       net/minecraft/util/datafix/fixes/References.BIOME:Lcom/mojang/datafixers/DSL$TypeReference;
        //  4843: ldc_w           "minecraft:nether"
        //  4846: ldc_w           "minecraft:nether_wastes"
        //  4849: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        //  4852: invokespecial   net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        //  4855: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4858: aload_0         /* builder */
        //  4859: sipush          2553
        //  4862: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4865: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4868: astore          schema124
        //  4870: aload_0         /* builder */
        //  4871: new             Lnet/minecraft/util/datafix/fixes/NamespacedTypeRenameFix;
        //  4874: dup            
        //  4875: aload           schema124
        //  4877: ldc_w           "Biomes fix"
        //  4880: getstatic       net/minecraft/util/datafix/fixes/References.BIOME:Lcom/mojang/datafixers/DSL$TypeReference;
        //  4883: getstatic       net/minecraft/util/datafix/fixes/BiomeFix.BIOMES:Ljava/util/Map;
        //  4886: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  4889: invokespecial   net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        //  4892: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4895: aload_0         /* builder */
        //  4896: sipush          2556
        //  4899: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4902: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4905: astore          schema125
        //  4907: aload_0         /* builder */
        //  4908: new             Lnet/minecraft/util/datafix/fixes/OptionsFancyGraphicsToGraphicsModeFix;
        //  4911: dup            
        //  4912: aload           schema125
        //  4914: invokespecial   net/minecraft/util/datafix/fixes/OptionsFancyGraphicsToGraphicsModeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  4917: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4920: aload_0         /* builder */
        //  4921: sipush          2558
        //  4924: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  4927: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4930: astore          schema126
        //  4932: aload_0         /* builder */
        //  4933: new             Lnet/minecraft/util/datafix/fixes/MissingDimensionFix;
        //  4936: dup            
        //  4937: aload           schema126
        //  4939: iconst_0       
        //  4940: invokespecial   net/minecraft/util/datafix/fixes/MissingDimensionFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  4943: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4946: aload_0         /* builder */
        //  4947: new             Lnet/minecraft/util/datafix/fixes/OptionsRenameFieldFix;
        //  4950: dup            
        //  4951: aload           schema126
        //  4953: iconst_0       
        //  4954: ldc_w           "Rename swapHands setting"
        //  4957: ldc_w           "key_key.swapHands"
        //  4960: ldc_w           "key_key.swapOffhand"
        //  4963: invokespecial   net/minecraft/util/datafix/fixes/OptionsRenameFieldFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
        //  4966: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  4969: aload_0         /* builder */
        //  4970: sipush          2568
        //  4973: invokedynamic   BootstrapMethod #54, apply:()Ljava/util/function/BiFunction;
        //  4978: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  4981: astore          schema127
        //  4983: aload_0         /* builder */
        //  4984: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  4987: dup            
        //  4988: aload           schema127
        //  4990: ldc_w           "Added Piglin Brute"
        //  4993: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  4996: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  4999: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5002: aload_0         /* builder */
        //  5003: sipush          2571
        //  5006: invokedynamic   BootstrapMethod #55, apply:()Ljava/util/function/BiFunction;
        //  5011: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5014: astore          schema128
        //  5016: aload_0         /* builder */
        //  5017: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  5020: dup            
        //  5021: aload           schema128
        //  5023: ldc_w           "Added Goat"
        //  5026: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  5029: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  5032: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5035: aload_0         /* builder */
        //  5036: sipush          2679
        //  5039: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  5042: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5045: astore          schema129
        //  5047: aload_0         /* builder */
        //  5048: new             Lnet/minecraft/util/datafix/fixes/CauldronRenameFix;
        //  5051: dup            
        //  5052: aload           schema129
        //  5054: iconst_0       
        //  5055: invokespecial   net/minecraft/util/datafix/fixes/CauldronRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        //  5058: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5061: aload_0         /* builder */
        //  5062: sipush          2680
        //  5065: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  5068: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5071: astore          schema130
        //  5073: aload_0         /* builder */
        //  5074: aload           schema130
        //  5076: ldc_w           "Renamed grass path item to dirt path"
        //  5079: ldc_w           "minecraft:grass_path"
        //  5082: ldc_w           "minecraft:dirt_path"
        //  5085: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        //  5088: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  5091: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5094: aload_0         /* builder */
        //  5095: aload           schema130
        //  5097: ldc_w           "Renamed grass path block to dirt path"
        //  5100: ldc_w           "minecraft:grass_path"
        //  5103: ldc_w           "minecraft:dirt_path"
        //  5106: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        //  5109: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  5112: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5115: aload_0         /* builder */
        //  5116: sipush          2684
        //  5119: invokedynamic   BootstrapMethod #56, apply:()Ljava/util/function/BiFunction;
        //  5124: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5127: astore          schema131
        //  5129: aload_0         /* builder */
        //  5130: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  5133: dup            
        //  5134: aload           schema131
        //  5136: ldc_w           "Added Sculk Sensor"
        //  5139: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  5142: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  5145: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5148: aload_0         /* builder */
        //  5149: sipush          2686
        //  5152: invokedynamic   BootstrapMethod #57, apply:()Ljava/util/function/BiFunction;
        //  5157: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5160: astore          schema132
        //  5162: aload_0         /* builder */
        //  5163: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  5166: dup            
        //  5167: aload           schema132
        //  5169: ldc_w           "Added Axolotl"
        //  5172: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  5175: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  5178: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5181: aload_0         /* builder */
        //  5182: sipush          2688
        //  5185: invokedynamic   BootstrapMethod #58, apply:()Ljava/util/function/BiFunction;
        //  5190: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5193: astore          schema133
        //  5195: aload_0         /* builder */
        //  5196: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  5199: dup            
        //  5200: aload           schema133
        //  5202: ldc_w           "Added Glow Squid"
        //  5205: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  5208: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  5211: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5214: aload_0         /* builder */
        //  5215: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  5218: dup            
        //  5219: aload           schema133
        //  5221: ldc_w           "Added Glow Item Frame"
        //  5224: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  5227: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  5230: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5233: aload_0         /* builder */
        //  5234: sipush          2690
        //  5237: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  5240: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5243: astore          schema134
        //  5245: invokestatic    com/google/common/collect/ImmutableMap.builder:()Lcom/google/common/collect/ImmutableMap$Builder;
        //  5248: ldc_w           "minecraft:weathered_copper_block"
        //  5251: ldc_w           "minecraft:oxidized_copper_block"
        //  5254: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5257: ldc_w           "minecraft:semi_weathered_copper_block"
        //  5260: ldc_w           "minecraft:weathered_copper_block"
        //  5263: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5266: ldc_w           "minecraft:lightly_weathered_copper_block"
        //  5269: ldc_w           "minecraft:exposed_copper_block"
        //  5272: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5275: ldc_w           "minecraft:weathered_cut_copper"
        //  5278: ldc_w           "minecraft:oxidized_cut_copper"
        //  5281: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5284: ldc_w           "minecraft:semi_weathered_cut_copper"
        //  5287: ldc_w           "minecraft:weathered_cut_copper"
        //  5290: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5293: ldc_w           "minecraft:lightly_weathered_cut_copper"
        //  5296: ldc_w           "minecraft:exposed_cut_copper"
        //  5299: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5302: ldc_w           "minecraft:weathered_cut_copper_stairs"
        //  5305: ldc_w           "minecraft:oxidized_cut_copper_stairs"
        //  5308: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5311: ldc_w           "minecraft:semi_weathered_cut_copper_stairs"
        //  5314: ldc_w           "minecraft:weathered_cut_copper_stairs"
        //  5317: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5320: ldc_w           "minecraft:lightly_weathered_cut_copper_stairs"
        //  5323: ldc_w           "minecraft:exposed_cut_copper_stairs"
        //  5326: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5329: ldc_w           "minecraft:weathered_cut_copper_slab"
        //  5332: ldc_w           "minecraft:oxidized_cut_copper_slab"
        //  5335: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5338: ldc_w           "minecraft:semi_weathered_cut_copper_slab"
        //  5341: ldc_w           "minecraft:weathered_cut_copper_slab"
        //  5344: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5347: ldc_w           "minecraft:lightly_weathered_cut_copper_slab"
        //  5350: ldc_w           "minecraft:exposed_cut_copper_slab"
        //  5353: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5356: ldc_w           "minecraft:waxed_semi_weathered_copper"
        //  5359: ldc_w           "minecraft:waxed_weathered_copper"
        //  5362: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5365: ldc_w           "minecraft:waxed_lightly_weathered_copper"
        //  5368: ldc_w           "minecraft:waxed_exposed_copper"
        //  5371: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5374: ldc_w           "minecraft:waxed_semi_weathered_cut_copper"
        //  5377: ldc_w           "minecraft:waxed_weathered_cut_copper"
        //  5380: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5383: ldc_w           "minecraft:waxed_lightly_weathered_cut_copper"
        //  5386: ldc_w           "minecraft:waxed_exposed_cut_copper"
        //  5389: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5392: ldc_w           "minecraft:waxed_semi_weathered_cut_copper_stairs"
        //  5395: ldc_w           "minecraft:waxed_weathered_cut_copper_stairs"
        //  5398: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5401: ldc_w           "minecraft:waxed_lightly_weathered_cut_copper_stairs"
        //  5404: ldc_w           "minecraft:waxed_exposed_cut_copper_stairs"
        //  5407: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5410: ldc_w           "minecraft:waxed_semi_weathered_cut_copper_slab"
        //  5413: ldc_w           "minecraft:waxed_weathered_cut_copper_slab"
        //  5416: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5419: ldc_w           "minecraft:waxed_lightly_weathered_cut_copper_slab"
        //  5422: ldc_w           "minecraft:waxed_exposed_cut_copper_slab"
        //  5425: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5428: invokevirtual   com/google/common/collect/ImmutableMap$Builder.build:()Lcom/google/common/collect/ImmutableMap;
        //  5431: astore          map
        //  5433: aload_0         /* builder */
        //  5434: aload           schema134
        //  5436: ldc_w           "Renamed copper block items to new oxidized terms"
        //  5439: aload           map
        //  5441: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  5444: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  5447: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5450: aload_0         /* builder */
        //  5451: aload           schema134
        //  5453: ldc_w           "Renamed copper blocks to new oxidized terms"
        //  5456: aload           map
        //  5458: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  5461: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  5464: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5467: aload_0         /* builder */
        //  5468: sipush          2691
        //  5471: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  5474: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5477: astore          schema135
        //  5479: invokestatic    com/google/common/collect/ImmutableMap.builder:()Lcom/google/common/collect/ImmutableMap$Builder;
        //  5482: ldc_w           "minecraft:waxed_copper"
        //  5485: ldc_w           "minecraft:waxed_copper_block"
        //  5488: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5491: ldc_w           "minecraft:oxidized_copper_block"
        //  5494: ldc_w           "minecraft:oxidized_copper"
        //  5497: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5500: ldc_w           "minecraft:weathered_copper_block"
        //  5503: ldc_w           "minecraft:weathered_copper"
        //  5506: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5509: ldc_w           "minecraft:exposed_copper_block"
        //  5512: ldc_w           "minecraft:exposed_copper"
        //  5515: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5518: invokevirtual   com/google/common/collect/ImmutableMap$Builder.build:()Lcom/google/common/collect/ImmutableMap;
        //  5521: astore          map1
        //  5523: aload_0         /* builder */
        //  5524: aload           schema135
        //  5526: ldc_w           "Rename copper item suffixes"
        //  5529: aload           map1
        //  5531: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  5534: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  5537: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5540: aload_0         /* builder */
        //  5541: aload           schema135
        //  5543: ldc_w           "Rename copper blocks suffixes"
        //  5546: aload           map1
        //  5548: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  5551: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  5554: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5557: aload_0         /* builder */
        //  5558: sipush          2693
        //  5561: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  5564: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5567: astore          schema136
        //  5569: aload_0         /* builder */
        //  5570: new             Lnet/minecraft/util/datafix/fixes/AddFlagIfNotPresentFix;
        //  5573: dup            
        //  5574: aload           schema136
        //  5576: getstatic       net/minecraft/util/datafix/fixes/References.WORLD_GEN_SETTINGS:Lcom/mojang/datafixers/DSL$TypeReference;
        //  5579: ldc_w           "has_increased_height_already"
        //  5582: iconst_0       
        //  5583: invokespecial   net/minecraft/util/datafix/fixes/AddFlagIfNotPresentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Z)V
        //  5586: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5589: aload_0         /* builder */
        //  5590: sipush          2696
        //  5593: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  5596: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5599: astore          schema137
        //  5601: invokestatic    com/google/common/collect/ImmutableMap.builder:()Lcom/google/common/collect/ImmutableMap$Builder;
        //  5604: ldc_w           "minecraft:grimstone"
        //  5607: ldc_w           "minecraft:deepslate"
        //  5610: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5613: ldc_w           "minecraft:grimstone_slab"
        //  5616: ldc_w           "minecraft:cobbled_deepslate_slab"
        //  5619: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5622: ldc_w           "minecraft:grimstone_stairs"
        //  5625: ldc_w           "minecraft:cobbled_deepslate_stairs"
        //  5628: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5631: ldc_w           "minecraft:grimstone_wall"
        //  5634: ldc_w           "minecraft:cobbled_deepslate_wall"
        //  5637: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5640: ldc_w           "minecraft:polished_grimstone"
        //  5643: ldc_w           "minecraft:polished_deepslate"
        //  5646: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5649: ldc_w           "minecraft:polished_grimstone_slab"
        //  5652: ldc_w           "minecraft:polished_deepslate_slab"
        //  5655: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5658: ldc_w           "minecraft:polished_grimstone_stairs"
        //  5661: ldc_w           "minecraft:polished_deepslate_stairs"
        //  5664: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5667: ldc_w           "minecraft:polished_grimstone_wall"
        //  5670: ldc_w           "minecraft:polished_deepslate_wall"
        //  5673: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5676: ldc_w           "minecraft:grimstone_tiles"
        //  5679: ldc_w           "minecraft:deepslate_tiles"
        //  5682: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5685: ldc_w           "minecraft:grimstone_tile_slab"
        //  5688: ldc_w           "minecraft:deepslate_tile_slab"
        //  5691: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5694: ldc_w           "minecraft:grimstone_tile_stairs"
        //  5697: ldc_w           "minecraft:deepslate_tile_stairs"
        //  5700: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5703: ldc_w           "minecraft:grimstone_tile_wall"
        //  5706: ldc_w           "minecraft:deepslate_tile_wall"
        //  5709: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5712: ldc_w           "minecraft:grimstone_bricks"
        //  5715: ldc_w           "minecraft:deepslate_bricks"
        //  5718: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5721: ldc_w           "minecraft:grimstone_brick_slab"
        //  5724: ldc_w           "minecraft:deepslate_brick_slab"
        //  5727: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5730: ldc_w           "minecraft:grimstone_brick_stairs"
        //  5733: ldc_w           "minecraft:deepslate_brick_stairs"
        //  5736: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5739: ldc_w           "minecraft:grimstone_brick_wall"
        //  5742: ldc_w           "minecraft:deepslate_brick_wall"
        //  5745: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5748: ldc_w           "minecraft:chiseled_grimstone"
        //  5751: ldc_w           "minecraft:chiseled_deepslate"
        //  5754: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  5757: invokevirtual   com/google/common/collect/ImmutableMap$Builder.build:()Lcom/google/common/collect/ImmutableMap;
        //  5760: astore          map2
        //  5762: aload_0         /* builder */
        //  5763: aload           schema137
        //  5765: ldc_w           "Renamed grimstone block items to deepslate"
        //  5768: aload           map2
        //  5770: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  5773: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  5776: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5779: aload_0         /* builder */
        //  5780: aload           schema137
        //  5782: ldc_w           "Renamed grimstone blocks to deepslate"
        //  5785: aload           map2
        //  5787: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  5790: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  5793: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5796: aload_0         /* builder */
        //  5797: sipush          2700
        //  5800: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  5803: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5806: astore          schema138
        //  5808: aload_0         /* builder */
        //  5809: aload           schema138
        //  5811: ldc_w           "Renamed cave vines blocks"
        //  5814: ldc_w           "minecraft:cave_vines_head"
        //  5817: ldc_w           "minecraft:cave_vines"
        //  5820: ldc_w           "minecraft:cave_vines_body"
        //  5823: ldc_w           "minecraft:cave_vines_plant"
        //  5826: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  5829: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  5832: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  5835: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5838: aload_0         /* builder */
        //  5839: sipush          2701
        //  5842: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  5845: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5848: astore          schema139
        //  5850: aload_0         /* builder */
        //  5851: new             Lnet/minecraft/util/datafix/fixes/SavedDataFeaturePoolElementFix;
        //  5854: dup            
        //  5855: aload           schema139
        //  5857: invokespecial   net/minecraft/util/datafix/fixes/SavedDataFeaturePoolElementFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  5860: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5863: aload_0         /* builder */
        //  5864: sipush          2702
        //  5867: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  5870: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5873: astore          schema140
        //  5875: aload_0         /* builder */
        //  5876: new             Lnet/minecraft/util/datafix/fixes/AbstractArrowPickupFix;
        //  5879: dup            
        //  5880: aload           schema140
        //  5882: invokespecial   net/minecraft/util/datafix/fixes/AbstractArrowPickupFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  5885: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5888: aload_0         /* builder */
        //  5889: sipush          2704
        //  5892: invokedynamic   BootstrapMethod #59, apply:()Ljava/util/function/BiFunction;
        //  5897: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5900: astore          schema141
        //  5902: aload_0         /* builder */
        //  5903: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  5906: dup            
        //  5907: aload           schema141
        //  5909: ldc_w           "Added Goat"
        //  5912: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  5915: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  5918: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5921: aload_0         /* builder */
        //  5922: sipush          2707
        //  5925: invokedynamic   BootstrapMethod #60, apply:()Ljava/util/function/BiFunction;
        //  5930: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5933: astore          schema142
        //  5935: aload_0         /* builder */
        //  5936: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  5939: dup            
        //  5940: aload           schema142
        //  5942: ldc_w           "Added Marker"
        //  5945: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  5948: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  5951: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5954: aload_0         /* builder */
        //  5955: new             Lnet/minecraft/util/datafix/fixes/AddFlagIfNotPresentFix;
        //  5958: dup            
        //  5959: aload           schema142
        //  5961: getstatic       net/minecraft/util/datafix/fixes/References.WORLD_GEN_SETTINGS:Lcom/mojang/datafixers/DSL$TypeReference;
        //  5964: ldc_w           "has_increased_height_already"
        //  5967: iconst_1       
        //  5968: invokespecial   net/minecraft/util/datafix/fixes/AddFlagIfNotPresentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Z)V
        //  5971: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  5974: aload_0         /* builder */
        //  5975: sipush          2710
        //  5978: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  5981: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  5984: astore          schema143
        //  5986: aload_0         /* builder */
        //  5987: new             Lnet/minecraft/util/datafix/fixes/StatsRenameFix;
        //  5990: dup            
        //  5991: aload           schema143
        //  5993: ldc_w           "Renamed play_one_minute stat to play_time"
        //  5996: ldc_w           "minecraft:play_one_minute"
        //  5999: ldc_w           "minecraft:play_time"
        //  6002: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  6005: invokespecial   net/minecraft/util/datafix/fixes/StatsRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Map;)V
        //  6008: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6011: aload_0         /* builder */
        //  6012: sipush          2717
        //  6015: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  6018: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6021: astore          schema144
        //  6023: aload_0         /* builder */
        //  6024: aload           schema144
        //  6026: ldc_w           "Rename azalea_leaves_flowers"
        //  6029: ldc_w           "minecraft:azalea_leaves_flowers"
        //  6032: ldc_w           "minecraft:flowering_azalea_leaves"
        //  6035: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  6038: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  6041: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  6044: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6047: aload_0         /* builder */
        //  6048: aload           schema144
        //  6050: ldc_w           "Rename azalea_leaves_flowers items"
        //  6053: ldc_w           "minecraft:azalea_leaves_flowers"
        //  6056: ldc_w           "minecraft:flowering_azalea_leaves"
        //  6059: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  6062: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  6065: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  6068: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6071: aload_0         /* builder */
        //  6072: sipush          2825
        //  6075: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  6078: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6081: astore          schema145
        //  6083: aload_0         /* builder */
        //  6084: new             Lnet/minecraft/util/datafix/fixes/AddFlagIfNotPresentFix;
        //  6087: dup            
        //  6088: aload           schema145
        //  6090: getstatic       net/minecraft/util/datafix/fixes/References.WORLD_GEN_SETTINGS:Lcom/mojang/datafixers/DSL$TypeReference;
        //  6093: ldc_w           "has_increased_height_already"
        //  6096: iconst_0       
        //  6097: invokespecial   net/minecraft/util/datafix/fixes/AddFlagIfNotPresentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Z)V
        //  6100: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6103: aload_0         /* builder */
        //  6104: sipush          2831
        //  6107: invokedynamic   BootstrapMethod #61, apply:()Ljava/util/function/BiFunction;
        //  6112: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6115: astore          schema146
        //  6117: aload_0         /* builder */
        //  6118: new             Lnet/minecraft/util/datafix/fixes/SpawnerDataFix;
        //  6121: dup            
        //  6122: aload           schema146
        //  6124: invokespecial   net/minecraft/util/datafix/fixes/SpawnerDataFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  6127: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6130: aload_0         /* builder */
        //  6131: sipush          2832
        //  6134: invokedynamic   BootstrapMethod #62, apply:()Ljava/util/function/BiFunction;
        //  6139: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6142: astore          schema147
        //  6144: aload_0         /* builder */
        //  6145: new             Lnet/minecraft/util/datafix/fixes/WorldGenSettingsHeightAndBiomeFix;
        //  6148: dup            
        //  6149: aload           schema147
        //  6151: invokespecial   net/minecraft/util/datafix/fixes/WorldGenSettingsHeightAndBiomeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  6154: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6157: aload_0         /* builder */
        //  6158: new             Lnet/minecraft/util/datafix/fixes/ChunkHeightAndBiomeFix;
        //  6161: dup            
        //  6162: aload           schema147
        //  6164: invokespecial   net/minecraft/util/datafix/fixes/ChunkHeightAndBiomeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  6167: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6170: aload_0         /* builder */
        //  6171: sipush          2833
        //  6174: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  6177: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6180: astore          schema148
        //  6182: aload_0         /* builder */
        //  6183: new             Lnet/minecraft/util/datafix/fixes/WorldGenSettingsDisallowOldCustomWorldsFix;
        //  6186: dup            
        //  6187: aload           schema148
        //  6189: invokespecial   net/minecraft/util/datafix/fixes/WorldGenSettingsDisallowOldCustomWorldsFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  6192: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6195: aload_0         /* builder */
        //  6196: sipush          2838
        //  6199: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  6202: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6205: astore          schema149
        //  6207: aload_0         /* builder */
        //  6208: new             Lnet/minecraft/util/datafix/fixes/NamespacedTypeRenameFix;
        //  6211: dup            
        //  6212: aload           schema149
        //  6214: ldc_w           "Caves and Cliffs biome renames"
        //  6217: getstatic       net/minecraft/util/datafix/fixes/References.BIOME:Lcom/mojang/datafixers/DSL$TypeReference;
        //  6220: getstatic       net/minecraft/util/datafix/fixes/CavesAndCliffsRenames.RENAMES:Lcom/google/common/collect/ImmutableMap;
        //  6223: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  6226: invokespecial   net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        //  6229: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6232: aload_0         /* builder */
        //  6233: sipush          2841
        //  6236: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  6239: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6242: astore          schema150
        //  6244: aload_0         /* builder */
        //  6245: new             Lnet/minecraft/util/datafix/fixes/ChunkProtoTickListFix;
        //  6248: dup            
        //  6249: aload           schema150
        //  6251: invokespecial   net/minecraft/util/datafix/fixes/ChunkProtoTickListFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  6254: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6257: aload_0         /* builder */
        //  6258: sipush          2842
        //  6261: invokedynamic   BootstrapMethod #63, apply:()Ljava/util/function/BiFunction;
        //  6266: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6269: astore          schema151
        //  6271: aload_0         /* builder */
        //  6272: new             Lnet/minecraft/util/datafix/fixes/ChunkRenamesFix;
        //  6275: dup            
        //  6276: aload           schema151
        //  6278: invokespecial   net/minecraft/util/datafix/fixes/ChunkRenamesFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  6281: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6284: aload_0         /* builder */
        //  6285: sipush          2843
        //  6288: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  6291: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6294: astore          schema152
        //  6296: aload_0         /* builder */
        //  6297: new             Lnet/minecraft/util/datafix/fixes/OverreachingTickFix;
        //  6300: dup            
        //  6301: aload           schema152
        //  6303: invokespecial   net/minecraft/util/datafix/fixes/OverreachingTickFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  6306: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6309: aload_0         /* builder */
        //  6310: new             Lnet/minecraft/util/datafix/fixes/NamespacedTypeRenameFix;
        //  6313: dup            
        //  6314: aload           schema152
        //  6316: ldc_w           "Remove Deep Warm Ocean"
        //  6319: getstatic       net/minecraft/util/datafix/fixes/References.BIOME:Lcom/mojang/datafixers/DSL$TypeReference;
        //  6322: ldc_w           "minecraft:deep_warm_ocean"
        //  6325: ldc_w           "minecraft:warm_ocean"
        //  6328: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        //  6331: invokespecial   net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        //  6334: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6337: aload_0         /* builder */
        //  6338: sipush          2846
        //  6341: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  6344: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6347: astore          schema153
        //  6349: aload_0         /* builder */
        //  6350: new             Lnet/minecraft/util/datafix/fixes/AdvancementsRenameFix;
        //  6353: dup            
        //  6354: aload           schema153
        //  6356: iconst_0       
        //  6357: ldc_w           "Rename some C&C part 2 advancements"
        //  6360: ldc_w           "minecraft:husbandry/play_jukebox_in_meadows"
        //  6363: ldc_w           "minecraft:adventure/play_jukebox_in_meadows"
        //  6366: ldc_w           "minecraft:adventure/caves_and_cliff"
        //  6369: ldc_w           "minecraft:adventure/fall_from_world_height"
        //  6372: ldc_w           "minecraft:adventure/ride_strider_in_overworld_lava"
        //  6375: ldc_w           "minecraft:nether/ride_strider_in_overworld_lava"
        //  6378: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  6381: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  6384: invokespecial   net/minecraft/util/datafix/fixes/AdvancementsRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;Ljava/util/function/Function;)V
        //  6387: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6390: aload_0         /* builder */
        //  6391: sipush          2852
        //  6394: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  6397: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6400: astore          schema154
        //  6402: aload_0         /* builder */
        //  6403: new             Lnet/minecraft/util/datafix/fixes/WorldGenSettingsDisallowOldCustomWorldsFix;
        //  6406: dup            
        //  6407: aload           schema154
        //  6409: invokespecial   net/minecraft/util/datafix/fixes/WorldGenSettingsDisallowOldCustomWorldsFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  6412: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6415: aload_0         /* builder */
        //  6416: sipush          2967
        //  6419: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  6422: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6425: astore          schema155
        //  6427: aload_0         /* builder */
        //  6428: new             Lnet/minecraft/util/datafix/fixes/StructureSettingsFlattenFix;
        //  6431: dup            
        //  6432: aload           schema155
        //  6434: invokespecial   net/minecraft/util/datafix/fixes/StructureSettingsFlattenFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  6437: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6440: aload_0         /* builder */
        //  6441: sipush          2970
        //  6444: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  6447: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6450: astore          schema156
        //  6452: aload_0         /* builder */
        //  6453: new             Lnet/minecraft/util/datafix/fixes/StructuresBecomeConfiguredFix;
        //  6456: dup            
        //  6457: aload           schema156
        //  6459: invokespecial   net/minecraft/util/datafix/fixes/StructuresBecomeConfiguredFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  6462: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6465: aload_0         /* builder */
        //  6466: sipush          3076
        //  6469: invokedynamic   BootstrapMethod #64, apply:()Ljava/util/function/BiFunction;
        //  6474: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6477: astore          schema157
        //  6479: aload_0         /* builder */
        //  6480: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  6483: dup            
        //  6484: aload           schema157
        //  6486: ldc_w           "Added Sculk Catalyst"
        //  6489: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  6492: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  6495: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6498: aload_0         /* builder */
        //  6499: sipush          3077
        //  6502: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  6505: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6508: astore          schema158
        //  6510: aload_0         /* builder */
        //  6511: new             Lnet/minecraft/util/datafix/fixes/ChunkDeleteIgnoredLightDataFix;
        //  6514: dup            
        //  6515: aload           schema158
        //  6517: invokespecial   net/minecraft/util/datafix/fixes/ChunkDeleteIgnoredLightDataFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  6520: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6523: aload_0         /* builder */
        //  6524: sipush          3078
        //  6527: invokedynamic   BootstrapMethod #65, apply:()Ljava/util/function/BiFunction;
        //  6532: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6535: astore          schema159
        //  6537: aload_0         /* builder */
        //  6538: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  6541: dup            
        //  6542: aload           schema159
        //  6544: ldc_w           "Added Frog"
        //  6547: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  6550: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  6553: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6556: aload_0         /* builder */
        //  6557: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  6560: dup            
        //  6561: aload           schema159
        //  6563: ldc_w           "Added Tadpole"
        //  6566: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  6569: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  6572: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6575: aload_0         /* builder */
        //  6576: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  6579: dup            
        //  6580: aload           schema159
        //  6582: ldc_w           "Added Sculk Shrieker"
        //  6585: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  6588: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  6591: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6594: aload_0         /* builder */
        //  6595: sipush          3081
        //  6598: invokedynamic   BootstrapMethod #66, apply:()Ljava/util/function/BiFunction;
        //  6603: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6606: astore          schema160
        //  6608: aload_0         /* builder */
        //  6609: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  6612: dup            
        //  6613: aload           schema160
        //  6615: ldc_w           "Added Warden"
        //  6618: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  6621: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  6624: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6627: aload_0         /* builder */
        //  6628: sipush          3082
        //  6631: invokedynamic   BootstrapMethod #67, apply:()Ljava/util/function/BiFunction;
        //  6636: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6639: astore          schema161
        //  6641: aload_0         /* builder */
        //  6642: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  6645: dup            
        //  6646: aload           schema161
        //  6648: ldc_w           "Added Chest Boat"
        //  6651: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  6654: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  6657: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6660: aload_0         /* builder */
        //  6661: sipush          3083
        //  6664: invokedynamic   BootstrapMethod #68, apply:()Ljava/util/function/BiFunction;
        //  6669: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6672: astore          schema162
        //  6674: aload_0         /* builder */
        //  6675: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  6678: dup            
        //  6679: aload           schema162
        //  6681: ldc_w           "Added Allay"
        //  6684: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  6687: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  6690: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6693: aload_0         /* builder */
        //  6694: sipush          3084
        //  6697: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  6700: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6703: astore          schema163
        //  6705: aload_0         /* builder */
        //  6706: new             Lnet/minecraft/util/datafix/fixes/NamespacedTypeRenameFix;
        //  6709: dup            
        //  6710: aload           schema163
        //  6712: ldc_w           "game_event_renames_3084"
        //  6715: getstatic       net/minecraft/util/datafix/fixes/References.GAME_EVENT_NAME:Lcom/mojang/datafixers/DSL$TypeReference;
        //  6718: invokestatic    com/google/common/collect/ImmutableMap.builder:()Lcom/google/common/collect/ImmutableMap$Builder;
        //  6721: ldc_w           "minecraft:block_press"
        //  6724: ldc_w           "minecraft:block_activate"
        //  6727: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6730: ldc_w           "minecraft:block_switch"
        //  6733: ldc_w           "minecraft:block_activate"
        //  6736: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6739: ldc_w           "minecraft:block_unpress"
        //  6742: ldc_w           "minecraft:block_deactivate"
        //  6745: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6748: ldc_w           "minecraft:block_unswitch"
        //  6751: ldc_w           "minecraft:block_deactivate"
        //  6754: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6757: ldc_w           "minecraft:drinking_finish"
        //  6760: ldc_w           "minecraft:drink"
        //  6763: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6766: ldc_w           "minecraft:elytra_free_fall"
        //  6769: ldc_w           "minecraft:elytra_glide"
        //  6772: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6775: ldc_w           "minecraft:entity_damaged"
        //  6778: ldc_w           "minecraft:entity_damage"
        //  6781: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6784: ldc_w           "minecraft:entity_dying"
        //  6787: ldc_w           "minecraft:entity_die"
        //  6790: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6793: ldc_w           "minecraft:entity_killed"
        //  6796: ldc_w           "minecraft:entity_die"
        //  6799: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6802: ldc_w           "minecraft:mob_interact"
        //  6805: ldc_w           "minecraft:entity_interact"
        //  6808: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6811: ldc_w           "minecraft:ravager_roar"
        //  6814: ldc_w           "minecraft:entity_roar"
        //  6817: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6820: ldc_w           "minecraft:ring_bell"
        //  6823: ldc_w           "minecraft:block_change"
        //  6826: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6829: ldc_w           "minecraft:shulker_close"
        //  6832: ldc_w           "minecraft:container_close"
        //  6835: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6838: ldc_w           "minecraft:shulker_open"
        //  6841: ldc_w           "minecraft:container_open"
        //  6844: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6847: ldc_w           "minecraft:wolf_shaking"
        //  6850: ldc_w           "minecraft:entity_shake"
        //  6853: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6856: invokevirtual   com/google/common/collect/ImmutableMap$Builder.build:()Lcom/google/common/collect/ImmutableMap;
        //  6859: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  6862: invokespecial   net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        //  6865: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6868: aload_0         /* builder */
        //  6869: sipush          3086
        //  6872: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  6875: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  6878: astore          schema164
        //  6880: aload_0         /* builder */
        //  6881: new             Lnet/minecraft/util/datafix/fixes/EntityVariantFix;
        //  6884: dup            
        //  6885: aload           schema164
        //  6887: ldc_w           "Change cat variant type"
        //  6890: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  6893: ldc_w           "minecraft:cat"
        //  6896: ldc_w           "CatType"
        //  6899: new             Lit/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap;
        //  6902: dup            
        //  6903: invokespecial   it/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap.<init>:()V
        //  6906: invokedynamic   BootstrapMethod #69, accept:()Ljava/util/function/Consumer;
        //  6911: invokestatic    net/minecraft/util/Util.make:(Ljava/lang/Object;Ljava/util/function/Consumer;)Ljava/lang/Object;
        //  6914: checkcast       Lit/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap;
        //  6917: dup            
        //  6918: invokestatic    java/util/Objects.requireNonNull:(Ljava/lang/Object;)Ljava/lang/Object;
        //  6921: pop            
        //  6922: invokedynamic   BootstrapMethod #70, apply:(Lit/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap;)Ljava/util/function/IntFunction;
        //  6927: invokespecial   net/minecraft/util/datafix/fixes/EntityVariantFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/IntFunction;)V
        //  6930: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  6933: invokestatic    com/google/common/collect/ImmutableMap.builder:()Lcom/google/common/collect/ImmutableMap$Builder;
        //  6936: ldc_w           "textures/entity/cat/tabby.png"
        //  6939: ldc_w           "minecraft:tabby"
        //  6942: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6945: ldc_w           "textures/entity/cat/black.png"
        //  6948: ldc_w           "minecraft:black"
        //  6951: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6954: ldc_w           "textures/entity/cat/red.png"
        //  6957: ldc_w           "minecraft:red"
        //  6960: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6963: ldc_w           "textures/entity/cat/siamese.png"
        //  6966: ldc_w           "minecraft:siamese"
        //  6969: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6972: ldc_w           "textures/entity/cat/british_shorthair.png"
        //  6975: ldc_w           "minecraft:british"
        //  6978: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6981: ldc_w           "textures/entity/cat/calico.png"
        //  6984: ldc_w           "minecraft:calico"
        //  6987: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6990: ldc_w           "textures/entity/cat/persian.png"
        //  6993: ldc_w           "minecraft:persian"
        //  6996: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  6999: ldc_w           "textures/entity/cat/ragdoll.png"
        //  7002: ldc_w           "minecraft:ragdoll"
        //  7005: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  7008: ldc_w           "textures/entity/cat/white.png"
        //  7011: ldc_w           "minecraft:white"
        //  7014: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  7017: ldc_w           "textures/entity/cat/jellie.png"
        //  7020: ldc_w           "minecraft:jellie"
        //  7023: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  7026: ldc_w           "textures/entity/cat/all_black.png"
        //  7029: ldc_w           "minecraft:all_black"
        //  7032: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //  7035: invokevirtual   com/google/common/collect/ImmutableMap$Builder.build:()Lcom/google/common/collect/ImmutableMap;
        //  7038: astore          map3
        //  7040: aload_0         /* builder */
        //  7041: new             Lnet/minecraft/util/datafix/fixes/CriteriaRenameFix;
        //  7044: dup            
        //  7045: aload           schema164
        //  7047: ldc_w           "Migrate cat variant advancement"
        //  7050: ldc_w           "minecraft:husbandry/complete_catalogue"
        //  7053: aload           map3
        //  7055: invokedynamic   BootstrapMethod #71, apply:(Lcom/google/common/collect/ImmutableMap;)Ljava/util/function/UnaryOperator;
        //  7060: invokespecial   net/minecraft/util/datafix/fixes/CriteriaRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/UnaryOperator;)V
        //  7063: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7066: aload_0         /* builder */
        //  7067: sipush          3087
        //  7070: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  7073: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7076: astore          schema165
        //  7078: aload_0         /* builder */
        //  7079: new             Lnet/minecraft/util/datafix/fixes/EntityVariantFix;
        //  7082: dup            
        //  7083: aload           schema165
        //  7085: ldc_w           "Change frog variant type"
        //  7088: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  7091: ldc_w           "minecraft:frog"
        //  7094: ldc_w           "Variant"
        //  7097: new             Lit/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap;
        //  7100: dup            
        //  7101: invokespecial   it/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap.<init>:()V
        //  7104: invokedynamic   BootstrapMethod #72, accept:()Ljava/util/function/Consumer;
        //  7109: invokestatic    net/minecraft/util/Util.make:(Ljava/lang/Object;Ljava/util/function/Consumer;)Ljava/lang/Object;
        //  7112: checkcast       Lit/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap;
        //  7115: dup            
        //  7116: invokestatic    java/util/Objects.requireNonNull:(Ljava/lang/Object;)Ljava/lang/Object;
        //  7119: pop            
        //  7120: invokedynamic   BootstrapMethod #70, apply:(Lit/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap;)Ljava/util/function/IntFunction;
        //  7125: invokespecial   net/minecraft/util/datafix/fixes/EntityVariantFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/IntFunction;)V
        //  7128: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7131: aload_0         /* builder */
        //  7132: sipush          3090
        //  7135: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  7138: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7141: astore          schema166
        //  7143: aload_0         /* builder */
        //  7144: new             Lnet/minecraft/util/datafix/fixes/EntityFieldsRenameFix;
        //  7147: dup            
        //  7148: aload           schema166
        //  7150: ldc_w           "EntityPaintingFieldsRenameFix"
        //  7153: ldc_w           "minecraft:painting"
        //  7156: ldc_w           "Motive"
        //  7159: ldc_w           "variant"
        //  7162: ldc_w           "Facing"
        //  7165: ldc_w           "facing"
        //  7168: invokestatic    java/util/Map.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        //  7171: invokespecial   net/minecraft/util/datafix/fixes/EntityFieldsRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;)V
        //  7174: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7177: aload_0         /* builder */
        //  7178: sipush          3093
        //  7181: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  7184: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7187: astore          schema167
        //  7189: aload_0         /* builder */
        //  7190: new             Lnet/minecraft/util/datafix/fixes/EntityGoatMissingStateFix;
        //  7193: dup            
        //  7194: aload           schema167
        //  7196: invokespecial   net/minecraft/util/datafix/fixes/EntityGoatMissingStateFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  7199: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7202: aload_0         /* builder */
        //  7203: sipush          3094
        //  7206: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  7209: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7212: astore          schema168
        //  7214: aload_0         /* builder */
        //  7215: new             Lnet/minecraft/util/datafix/fixes/GoatHornIdFix;
        //  7218: dup            
        //  7219: aload           schema168
        //  7221: invokespecial   net/minecraft/util/datafix/fixes/GoatHornIdFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  7224: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7227: aload_0         /* builder */
        //  7228: sipush          3097
        //  7231: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  7234: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7237: astore          schema169
        //  7239: aload_0         /* builder */
        //  7240: new             Lnet/minecraft/util/datafix/fixes/FilteredBooksFix;
        //  7243: dup            
        //  7244: aload           schema169
        //  7246: invokespecial   net/minecraft/util/datafix/fixes/FilteredBooksFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  7249: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7252: aload_0         /* builder */
        //  7253: new             Lnet/minecraft/util/datafix/fixes/FilteredSignsFix;
        //  7256: dup            
        //  7257: aload           schema169
        //  7259: invokespecial   net/minecraft/util/datafix/fixes/FilteredSignsFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  7262: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7265: ldc_w           "minecraft:british"
        //  7268: ldc_w           "minecraft:british_shorthair"
        //  7271: invokestatic    java/util/Map.of:(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        //  7274: astore          map4
        //  7276: aload_0         /* builder */
        //  7277: new             Lnet/minecraft/util/datafix/fixes/VariantRenameFix;
        //  7280: dup            
        //  7281: aload           schema169
        //  7283: ldc_w           "Rename british shorthair"
        //  7286: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  7289: ldc_w           "minecraft:cat"
        //  7292: aload           map4
        //  7294: invokespecial   net/minecraft/util/datafix/fixes/VariantRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Ljava/util/Map;)V
        //  7297: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7300: aload_0         /* builder */
        //  7301: new             Lnet/minecraft/util/datafix/fixes/CriteriaRenameFix;
        //  7304: dup            
        //  7305: aload           schema169
        //  7307: ldc_w           "Migrate cat variant advancement for british shorthair"
        //  7310: ldc_w           "minecraft:husbandry/complete_catalogue"
        //  7313: aload           map4
        //  7315: invokedynamic   BootstrapMethod #73, apply:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  7320: invokespecial   net/minecraft/util/datafix/fixes/CriteriaRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/UnaryOperator;)V
        //  7323: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7326: aload_0         /* builder */
        //  7327: new             Lnet/minecraft/util/datafix/fixes/PoiTypeRemoveFix;
        //  7330: dup            
        //  7331: aload           schema169
        //  7333: ldc_w           "Remove unpopulated villager PoI types"
        //  7336: ldc_w           "minecraft:unemployed"
        //  7339: ldc_w           "minecraft:nitwit"
        //  7342: invokestatic    java/util/Set.of:(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Set;
        //  7345: dup            
        //  7346: invokestatic    java/util/Objects.requireNonNull:(Ljava/lang/Object;)Ljava/lang/Object;
        //  7349: pop            
        //  7350: invokedynamic   BootstrapMethod #74, test:(Ljava/util/Set;)Ljava/util/function/Predicate;
        //  7355: invokespecial   net/minecraft/util/datafix/fixes/PoiTypeRemoveFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Predicate;)V
        //  7358: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7361: aload_0         /* builder */
        //  7362: sipush          3108
        //  7365: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  7368: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7371: astore          schema170
        //  7373: aload_0         /* builder */
        //  7374: new             Lnet/minecraft/util/datafix/fixes/BlendingDataRemoveFromNetherEndFix;
        //  7377: dup            
        //  7378: aload           schema170
        //  7380: invokespecial   net/minecraft/util/datafix/fixes/BlendingDataRemoveFromNetherEndFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  7383: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7386: aload_0         /* builder */
        //  7387: sipush          3201
        //  7390: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  7393: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7396: astore          schema171
        //  7398: aload_0         /* builder */
        //  7399: new             Lnet/minecraft/util/datafix/fixes/OptionsProgrammerArtFix;
        //  7402: dup            
        //  7403: aload           schema171
        //  7405: invokespecial   net/minecraft/util/datafix/fixes/OptionsProgrammerArtFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  7408: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7411: aload_0         /* builder */
        //  7412: sipush          3202
        //  7415: invokedynamic   BootstrapMethod #75, apply:()Ljava/util/function/BiFunction;
        //  7420: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7423: astore          schema172
        //  7425: aload_0         /* builder */
        //  7426: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  7429: dup            
        //  7430: aload           schema172
        //  7432: ldc_w           "Added Hanging Sign"
        //  7435: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  7438: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  7441: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7444: aload_0         /* builder */
        //  7445: sipush          3203
        //  7448: invokedynamic   BootstrapMethod #76, apply:()Ljava/util/function/BiFunction;
        //  7453: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7456: astore          schema173
        //  7458: aload_0         /* builder */
        //  7459: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  7462: dup            
        //  7463: aload           schema173
        //  7465: ldc_w           "Added Camel"
        //  7468: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  7471: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  7474: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7477: aload_0         /* builder */
        //  7478: sipush          3204
        //  7481: invokedynamic   BootstrapMethod #77, apply:()Ljava/util/function/BiFunction;
        //  7486: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7489: astore          schema174
        //  7491: aload_0         /* builder */
        //  7492: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  7495: dup            
        //  7496: aload           schema174
        //  7498: ldc_w           "Added Chiseled Bookshelf"
        //  7501: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  7504: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  7507: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7510: aload_0         /* builder */
        //  7511: sipush          3209
        //  7514: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  7517: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7520: astore          schema175
        //  7522: aload_0         /* builder */
        //  7523: new             Lnet/minecraft/util/datafix/fixes/ItemStackSpawnEggFix;
        //  7526: dup            
        //  7527: aload           schema175
        //  7529: iconst_0       
        //  7530: ldc_w           "minecraft:pig_spawn_egg"
        //  7533: invokespecial   net/minecraft/util/datafix/fixes/ItemStackSpawnEggFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;)V
        //  7536: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7539: aload_0         /* builder */
        //  7540: sipush          3214
        //  7543: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  7546: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7549: astore          schema176
        //  7551: aload_0         /* builder */
        //  7552: new             Lnet/minecraft/util/datafix/fixes/OptionsAmbientOcclusionFix;
        //  7555: dup            
        //  7556: aload           schema176
        //  7558: invokespecial   net/minecraft/util/datafix/fixes/OptionsAmbientOcclusionFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  7561: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7564: aload_0         /* builder */
        //  7565: sipush          3319
        //  7568: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  7571: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7574: astore          schema177
        //  7576: aload_0         /* builder */
        //  7577: new             Lnet/minecraft/util/datafix/fixes/OptionsAccessibilityOnboardFix;
        //  7580: dup            
        //  7581: aload           schema177
        //  7583: invokespecial   net/minecraft/util/datafix/fixes/OptionsAccessibilityOnboardFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  7586: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7589: aload_0         /* builder */
        //  7590: sipush          3322
        //  7593: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  7596: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7599: astore          schema178
        //  7601: aload_0         /* builder */
        //  7602: new             Lnet/minecraft/util/datafix/fixes/EffectDurationFix;
        //  7605: dup            
        //  7606: aload           schema178
        //  7608: invokespecial   net/minecraft/util/datafix/fixes/EffectDurationFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  7611: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7614: aload_0         /* builder */
        //  7615: sipush          3325
        //  7618: invokedynamic   BootstrapMethod #78, apply:()Ljava/util/function/BiFunction;
        //  7623: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7626: astore          schema179
        //  7628: aload_0         /* builder */
        //  7629: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  7632: dup            
        //  7633: aload           schema179
        //  7635: ldc_w           "Added displays"
        //  7638: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  7641: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  7644: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7647: aload_0         /* builder */
        //  7648: sipush          3326
        //  7651: invokedynamic   BootstrapMethod #79, apply:()Ljava/util/function/BiFunction;
        //  7656: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7659: astore          schema180
        //  7661: aload_0         /* builder */
        //  7662: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  7665: dup            
        //  7666: aload           schema180
        //  7668: ldc_w           "Added Sniffer"
        //  7671: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  7674: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  7677: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7680: aload_0         /* builder */
        //  7681: sipush          3327
        //  7684: invokedynamic   BootstrapMethod #80, apply:()Ljava/util/function/BiFunction;
        //  7689: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7692: astore          schema181
        //  7694: aload_0         /* builder */
        //  7695: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  7698: dup            
        //  7699: aload           schema181
        //  7701: ldc_w           "Archaeology"
        //  7704: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  7707: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  7710: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7713: aload_0         /* builder */
        //  7714: sipush          3328
        //  7717: invokedynamic   BootstrapMethod #81, apply:()Ljava/util/function/BiFunction;
        //  7722: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7725: astore          schema182
        //  7727: aload_0         /* builder */
        //  7728: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  7731: dup            
        //  7732: aload           schema182
        //  7734: ldc_w           "Added interaction"
        //  7737: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  7740: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  7743: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7746: aload_0         /* builder */
        //  7747: sipush          3438
        //  7750: invokedynamic   BootstrapMethod #82, apply:()Ljava/util/function/BiFunction;
        //  7755: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7758: astore          schema183
        //  7760: aload_0         /* builder */
        //  7761: aload           schema183
        //  7763: ldc_w           "Rename Suspicious Sand to Brushable Block"
        //  7766: ldc_w           "minecraft:suspicious_sand"
        //  7769: ldc_w           "minecraft:brushable_block"
        //  7772: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        //  7775: invokestatic    net/minecraft/util/datafix/fixes/BlockEntityRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/UnaryOperator;)Lcom/mojang/datafixers/DataFix;
        //  7778: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7781: aload_0         /* builder */
        //  7782: new             Lnet/minecraft/util/datafix/fixes/EntityBrushableBlockFieldsRenameFix;
        //  7785: dup            
        //  7786: aload           schema183
        //  7788: invokespecial   net/minecraft/util/datafix/fixes/EntityBrushableBlockFieldsRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  7791: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7794: aload_0         /* builder */
        //  7795: aload           schema183
        //  7797: ldc_w           "Pottery shard renaming"
        //  7800: ldc_w           "minecraft:pottery_shard_archer"
        //  7803: ldc_w           "minecraft:archer_pottery_shard"
        //  7806: ldc_w           "minecraft:pottery_shard_prize"
        //  7809: ldc_w           "minecraft:prize_pottery_shard"
        //  7812: ldc_w           "minecraft:pottery_shard_arms_up"
        //  7815: ldc_w           "minecraft:arms_up_pottery_shard"
        //  7818: ldc_w           "minecraft:pottery_shard_skull"
        //  7821: ldc_w           "minecraft:skull_pottery_shard"
        //  7824: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //  7827: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  7830: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  7833: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7836: aload_0         /* builder */
        //  7837: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  7840: dup            
        //  7841: aload           schema183
        //  7843: ldc_w           "Added calibrated sculk sensor"
        //  7846: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  7849: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  7852: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7855: aload_0         /* builder */
        //  7856: sipush          3439
        //  7859: invokedynamic   BootstrapMethod #83, apply:()Ljava/util/function/BiFunction;
        //  7864: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7867: astore          schema184
        //  7869: aload_0         /* builder */
        //  7870: new             Lnet/minecraft/util/datafix/fixes/BlockEntitySignDoubleSidedEditableTextFix;
        //  7873: dup            
        //  7874: aload           schema184
        //  7876: ldc_w           "Updated sign text format for Signs"
        //  7879: ldc_w           "minecraft:sign"
        //  7882: invokespecial   net/minecraft/util/datafix/fixes/BlockEntitySignDoubleSidedEditableTextFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;)V
        //  7885: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7888: aload_0         /* builder */
        //  7889: sipush          3439
        //  7892: iconst_1       
        //  7893: invokedynamic   BootstrapMethod #84, apply:()Ljava/util/function/BiFunction;
        //  7898: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7901: astore          schema185
        //  7903: aload_0         /* builder */
        //  7904: new             Lnet/minecraft/util/datafix/fixes/BlockEntitySignDoubleSidedEditableTextFix;
        //  7907: dup            
        //  7908: aload           schema185
        //  7910: ldc_w           "Updated sign text format for Hanging Signs"
        //  7913: ldc_w           "minecraft:hanging_sign"
        //  7916: invokespecial   net/minecraft/util/datafix/fixes/BlockEntitySignDoubleSidedEditableTextFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;)V
        //  7919: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7922: aload_0         /* builder */
        //  7923: sipush          3440
        //  7926: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  7929: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7932: astore          schema186
        //  7934: aload_0         /* builder */
        //  7935: new             Lnet/minecraft/util/datafix/fixes/NamespacedTypeRenameFix;
        //  7938: dup            
        //  7939: aload           schema186
        //  7941: ldc_w           "Replace experimental 1.20 overworld"
        //  7944: getstatic       net/minecraft/util/datafix/fixes/References.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST:Lcom/mojang/datafixers/DSL$TypeReference;
        //  7947: ldc_w           "minecraft:overworld_update_1_20"
        //  7950: ldc_w           "minecraft:overworld"
        //  7953: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        //  7956: invokespecial   net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        //  7959: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7962: aload_0         /* builder */
        //  7963: new             Lnet/minecraft/util/datafix/fixes/FeatureFlagRemoveFix;
        //  7966: dup            
        //  7967: aload           schema186
        //  7969: ldc_w           "Remove 1.20 feature toggle"
        //  7972: ldc_w           "minecraft:update_1_20"
        //  7975: invokestatic    java/util/Set.of:(Ljava/lang/Object;)Ljava/util/Set;
        //  7978: invokespecial   net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Set;)V
        //  7981: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  7984: aload_0         /* builder */
        //  7985: sipush          3447
        //  7988: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  7991: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  7994: astore          schema187
        //  7996: aload_0         /* builder */
        //  7997: aload           schema187
        //  7999: ldc_w           "Pottery shard item renaming to Pottery sherd"
        //  8002: bipush          20
        //  8004: anewarray       Ljava/lang/String;
        //  8007: dup            
        //  8008: iconst_0       
        //  8009: ldc_w           "minecraft:angler_pottery_shard"
        //  8012: aastore        
        //  8013: dup            
        //  8014: iconst_1       
        //  8015: ldc_w           "minecraft:archer_pottery_shard"
        //  8018: aastore        
        //  8019: dup            
        //  8020: iconst_2       
        //  8021: ldc_w           "minecraft:arms_up_pottery_shard"
        //  8024: aastore        
        //  8025: dup            
        //  8026: iconst_3       
        //  8027: ldc_w           "minecraft:blade_pottery_shard"
        //  8030: aastore        
        //  8031: dup            
        //  8032: iconst_4       
        //  8033: ldc_w           "minecraft:brewer_pottery_shard"
        //  8036: aastore        
        //  8037: dup            
        //  8038: iconst_5       
        //  8039: ldc_w           "minecraft:burn_pottery_shard"
        //  8042: aastore        
        //  8043: dup            
        //  8044: bipush          6
        //  8046: ldc_w           "minecraft:danger_pottery_shard"
        //  8049: aastore        
        //  8050: dup            
        //  8051: bipush          7
        //  8053: ldc_w           "minecraft:explorer_pottery_shard"
        //  8056: aastore        
        //  8057: dup            
        //  8058: bipush          8
        //  8060: ldc_w           "minecraft:friend_pottery_shard"
        //  8063: aastore        
        //  8064: dup            
        //  8065: bipush          9
        //  8067: ldc_w           "minecraft:heart_pottery_shard"
        //  8070: aastore        
        //  8071: dup            
        //  8072: bipush          10
        //  8074: ldc_w           "minecraft:heartbreak_pottery_shard"
        //  8077: aastore        
        //  8078: dup            
        //  8079: bipush          11
        //  8081: ldc_w           "minecraft:howl_pottery_shard"
        //  8084: aastore        
        //  8085: dup            
        //  8086: bipush          12
        //  8088: ldc_w           "minecraft:miner_pottery_shard"
        //  8091: aastore        
        //  8092: dup            
        //  8093: bipush          13
        //  8095: ldc_w           "minecraft:mourner_pottery_shard"
        //  8098: aastore        
        //  8099: dup            
        //  8100: bipush          14
        //  8102: ldc_w           "minecraft:plenty_pottery_shard"
        //  8105: aastore        
        //  8106: dup            
        //  8107: bipush          15
        //  8109: ldc_w           "minecraft:prize_pottery_shard"
        //  8112: aastore        
        //  8113: dup            
        //  8114: bipush          16
        //  8116: ldc_w           "minecraft:sheaf_pottery_shard"
        //  8119: aastore        
        //  8120: dup            
        //  8121: bipush          17
        //  8123: ldc_w           "minecraft:shelter_pottery_shard"
        //  8126: aastore        
        //  8127: dup            
        //  8128: bipush          18
        //  8130: ldc_w           "minecraft:skull_pottery_shard"
        //  8133: aastore        
        //  8134: dup            
        //  8135: bipush          19
        //  8137: ldc_w           "minecraft:snort_pottery_shard"
        //  8140: aastore        
        //  8141: invokestatic    java/util/stream/Stream.of:([Ljava/lang/Object;)Ljava/util/stream/Stream;
        //  8144: invokestatic    java/util/function/Function.identity:()Ljava/util/function/Function;
        //  8147: invokedynamic   BootstrapMethod #85, apply:()Ljava/util/function/Function;
        //  8152: invokestatic    java/util/stream/Collectors.toMap:(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/stream/Collector;
        //  8155: invokeinterface java/util/stream/Stream.collect:(Ljava/util/stream/Collector;)Ljava/lang/Object;
        //  8160: checkcast       Ljava/util/Map;
        //  8163: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  8166: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  8169: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8172: aload_0         /* builder */
        //  8173: sipush          3448
        //  8176: invokedynamic   BootstrapMethod #86, apply:()Ljava/util/function/BiFunction;
        //  8181: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8184: astore          schema188
        //  8186: aload_0         /* builder */
        //  8187: new             Lnet/minecraft/util/datafix/fixes/DecoratedPotFieldRenameFix;
        //  8190: dup            
        //  8191: aload           schema188
        //  8193: invokespecial   net/minecraft/util/datafix/fixes/DecoratedPotFieldRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  8196: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8199: aload_0         /* builder */
        //  8200: sipush          3450
        //  8203: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8206: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8209: astore          schema189
        //  8211: aload_0         /* builder */
        //  8212: new             Lnet/minecraft/util/datafix/fixes/RemapChunkStatusFix;
        //  8215: dup            
        //  8216: aload           schema189
        //  8218: ldc_w           "Remove liquid_carvers and heightmap chunk statuses"
        //  8221: ldc_w           "minecraft:liquid_carvers"
        //  8224: ldc_w           "minecraft:carvers"
        //  8227: ldc_w           "minecraft:heightmaps"
        //  8230: ldc_w           "minecraft:spawn"
        //  8233: invokestatic    java/util/Map.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        //  8236: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  8239: invokespecial   net/minecraft/util/datafix/fixes/RemapChunkStatusFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/UnaryOperator;)V
        //  8242: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8245: aload_0         /* builder */
        //  8246: sipush          3451
        //  8249: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8252: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8255: astore          schema190
        //  8257: aload_0         /* builder */
        //  8258: new             Lnet/minecraft/util/datafix/fixes/ChunkDeleteLightFix;
        //  8261: dup            
        //  8262: aload           schema190
        //  8264: invokespecial   net/minecraft/util/datafix/fixes/ChunkDeleteLightFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  8267: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8270: aload_0         /* builder */
        //  8271: sipush          3459
        //  8274: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8277: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8280: astore          schema191
        //  8282: aload_0         /* builder */
        //  8283: new             Lnet/minecraft/util/datafix/fixes/LegacyDragonFightFix;
        //  8286: dup            
        //  8287: aload           schema191
        //  8289: invokespecial   net/minecraft/util/datafix/fixes/LegacyDragonFightFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  8292: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8295: aload_0         /* builder */
        //  8296: sipush          3564
        //  8299: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8302: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8305: astore          schema192
        //  8307: aload_0         /* builder */
        //  8308: new             Lnet/minecraft/util/datafix/fixes/DropInvalidSignDataFix;
        //  8311: dup            
        //  8312: aload           schema192
        //  8314: ldc_w           "minecraft:sign"
        //  8317: invokespecial   net/minecraft/util/datafix/fixes/DropInvalidSignDataFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        //  8320: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8323: aload_0         /* builder */
        //  8324: sipush          3564
        //  8327: iconst_1       
        //  8328: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8331: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8334: astore          schema193
        //  8336: aload_0         /* builder */
        //  8337: new             Lnet/minecraft/util/datafix/fixes/DropInvalidSignDataFix;
        //  8340: dup            
        //  8341: aload           schema193
        //  8343: ldc_w           "minecraft:hanging_sign"
        //  8346: invokespecial   net/minecraft/util/datafix/fixes/DropInvalidSignDataFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        //  8349: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8352: aload_0         /* builder */
        //  8353: sipush          3565
        //  8356: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8359: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8362: astore          schema194
        //  8364: aload_0         /* builder */
        //  8365: new             Lnet/minecraft/util/datafix/fixes/RandomSequenceSettingsFix;
        //  8368: dup            
        //  8369: aload           schema194
        //  8371: invokespecial   net/minecraft/util/datafix/fixes/RandomSequenceSettingsFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  8374: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8377: aload_0         /* builder */
        //  8378: sipush          3566
        //  8381: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8384: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8387: astore          schema195
        //  8389: aload_0         /* builder */
        //  8390: new             Lnet/minecraft/util/datafix/fixes/ScoreboardDisplaySlotFix;
        //  8393: dup            
        //  8394: aload           schema195
        //  8396: invokespecial   net/minecraft/util/datafix/fixes/ScoreboardDisplaySlotFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  8399: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8402: aload_0         /* builder */
        //  8403: sipush          3568
        //  8406: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8409: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8412: astore          schema196
        //  8414: aload_0         /* builder */
        //  8415: new             Lnet/minecraft/util/datafix/fixes/MobEffectIdFix;
        //  8418: dup            
        //  8419: aload           schema196
        //  8421: invokespecial   net/minecraft/util/datafix/fixes/MobEffectIdFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  8424: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8427: aload_0         /* builder */
        //  8428: sipush          3682
        //  8431: invokedynamic   BootstrapMethod #87, apply:()Ljava/util/function/BiFunction;
        //  8436: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8439: astore          schema197
        //  8441: aload_0         /* builder */
        //  8442: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  8445: dup            
        //  8446: aload           schema197
        //  8448: ldc_w           "Added Crafter"
        //  8451: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  8454: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  8457: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8460: aload_0         /* builder */
        //  8461: sipush          3683
        //  8464: invokedynamic   BootstrapMethod #88, apply:()Ljava/util/function/BiFunction;
        //  8469: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8472: astore          schema198
        //  8474: aload_0         /* builder */
        //  8475: new             Lnet/minecraft/util/datafix/fixes/PrimedTntBlockStateFixer;
        //  8478: dup            
        //  8479: aload           schema198
        //  8481: invokespecial   net/minecraft/util/datafix/fixes/PrimedTntBlockStateFixer.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  8484: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8487: aload_0         /* builder */
        //  8488: sipush          3685
        //  8491: invokedynamic   BootstrapMethod #89, apply:()Ljava/util/function/BiFunction;
        //  8496: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8499: astore          schema199
        //  8501: aload_0         /* builder */
        //  8502: new             Lnet/minecraft/util/datafix/fixes/FixProjectileStoredItem;
        //  8505: dup            
        //  8506: aload           schema199
        //  8508: invokespecial   net/minecraft/util/datafix/fixes/FixProjectileStoredItem.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  8511: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8514: aload_0         /* builder */
        //  8515: sipush          3689
        //  8518: invokedynamic   BootstrapMethod #90, apply:()Ljava/util/function/BiFunction;
        //  8523: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8526: astore          schema200
        //  8528: aload_0         /* builder */
        //  8529: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  8532: dup            
        //  8533: aload           schema200
        //  8535: ldc_w           "Added Breeze"
        //  8538: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  8541: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  8544: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8547: aload_0         /* builder */
        //  8548: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  8551: dup            
        //  8552: aload           schema200
        //  8554: ldc_w           "Added Trial Spawner"
        //  8557: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  8560: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  8563: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8566: aload_0         /* builder */
        //  8567: sipush          3692
        //  8570: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8573: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8576: astore          schema201
        //  8578: ldc_w           "minecraft:grass"
        //  8581: ldc_w           "minecraft:short_grass"
        //  8584: invokestatic    java/util/Map.of:(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        //  8587: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  8590: astore          unaryOperator1
        //  8592: aload_0         /* builder */
        //  8593: aload           schema201
        //  8595: ldc_w           "Rename grass block to short_grass"
        //  8598: aload           unaryOperator1
        //  8600: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  8603: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8606: aload_0         /* builder */
        //  8607: aload           schema201
        //  8609: ldc_w           "Rename grass item to short_grass"
        //  8612: aload           unaryOperator1
        //  8614: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  8617: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8620: aload_0         /* builder */
        //  8621: sipush          3799
        //  8624: invokedynamic   BootstrapMethod #91, apply:()Ljava/util/function/BiFunction;
        //  8629: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8632: astore          schema202
        //  8634: aload_0         /* builder */
        //  8635: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  8638: dup            
        //  8639: aload           schema202
        //  8641: ldc_w           "Added Armadillo"
        //  8644: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  8647: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  8650: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8653: aload_0         /* builder */
        //  8654: sipush          3800
        //  8657: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8660: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8663: astore          schema203
        //  8665: ldc_w           "minecraft:scute"
        //  8668: ldc_w           "minecraft:turtle_scute"
        //  8671: invokestatic    java/util/Map.of:(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        //  8674: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        //  8677: astore          unaryOperator2
        //  8679: aload_0         /* builder */
        //  8680: aload           schema203
        //  8682: ldc_w           "Rename scute item to turtle_scute"
        //  8685: aload           unaryOperator2
        //  8687: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        //  8690: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8693: aload_0         /* builder */
        //  8694: sipush          3803
        //  8697: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8700: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8703: astore          schema204
        //  8705: aload_0         /* builder */
        //  8706: new             Lnet/minecraft/util/datafix/fixes/RenameEnchantmentsFix;
        //  8709: dup            
        //  8710: aload           schema204
        //  8712: ldc_w           "Rename sweeping enchant to sweeping_edge"
        //  8715: ldc_w           "minecraft:sweeping"
        //  8718: ldc_w           "minecraft:sweeping_edge"
        //  8721: invokestatic    java/util/Map.of:(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        //  8724: invokespecial   net/minecraft/util/datafix/fixes/RenameEnchantmentsFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Map;)V
        //  8727: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8730: aload_0         /* builder */
        //  8731: sipush          3807
        //  8734: invokedynamic   BootstrapMethod #92, apply:()Ljava/util/function/BiFunction;
        //  8739: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8742: astore          schema205
        //  8744: aload_0         /* builder */
        //  8745: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  8748: dup            
        //  8749: aload           schema205
        //  8751: ldc_w           "Added Vault"
        //  8754: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  8757: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  8760: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8763: aload_0         /* builder */
        //  8764: sipush          3807
        //  8767: iconst_1       
        //  8768: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8771: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8774: astore          schema206
        //  8776: aload_0         /* builder */
        //  8777: new             Lnet/minecraft/util/datafix/fixes/MapBannerBlockPosFormatFix;
        //  8780: dup            
        //  8781: aload           schema206
        //  8783: invokespecial   net/minecraft/util/datafix/fixes/MapBannerBlockPosFormatFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  8786: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8789: aload_0         /* builder */
        //  8790: sipush          3808
        //  8793: invokedynamic   BootstrapMethod #93, apply:()Ljava/util/function/BiFunction;
        //  8798: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8801: astore          schema207
        //  8803: aload_0         /* builder */
        //  8804: new             Lnet/minecraft/util/datafix/fixes/HorseBodyArmorItemFix;
        //  8807: dup            
        //  8808: aload           schema207
        //  8810: ldc_w           "minecraft:horse"
        //  8813: ldc_w           "ArmorItem"
        //  8816: iconst_1       
        //  8817: invokespecial   net/minecraft/util/datafix/fixes/HorseBodyArmorItemFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Z)V
        //  8820: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8823: aload_0         /* builder */
        //  8824: sipush          3808
        //  8827: iconst_1       
        //  8828: invokedynamic   BootstrapMethod #94, apply:()Ljava/util/function/BiFunction;
        //  8833: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8836: astore          schema208
        //  8838: aload_0         /* builder */
        //  8839: new             Lnet/minecraft/util/datafix/fixes/HorseBodyArmorItemFix;
        //  8842: dup            
        //  8843: aload           schema208
        //  8845: ldc_w           "minecraft:llama"
        //  8848: ldc_w           "DecorItem"
        //  8851: iconst_0       
        //  8852: invokespecial   net/minecraft/util/datafix/fixes/HorseBodyArmorItemFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Z)V
        //  8855: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8858: aload_0         /* builder */
        //  8859: sipush          3808
        //  8862: iconst_2       
        //  8863: invokedynamic   BootstrapMethod #95, apply:()Ljava/util/function/BiFunction;
        //  8868: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8871: astore          schema209
        //  8873: aload_0         /* builder */
        //  8874: new             Lnet/minecraft/util/datafix/fixes/HorseBodyArmorItemFix;
        //  8877: dup            
        //  8878: aload           schema209
        //  8880: ldc_w           "minecraft:trader_llama"
        //  8883: ldc_w           "DecorItem"
        //  8886: iconst_0       
        //  8887: invokespecial   net/minecraft/util/datafix/fixes/HorseBodyArmorItemFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Z)V
        //  8890: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8893: aload_0         /* builder */
        //  8894: sipush          3809
        //  8897: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8900: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8903: astore          schema210
        //  8905: aload_0         /* builder */
        //  8906: new             Lnet/minecraft/util/datafix/fixes/ChestedHorsesInventoryZeroIndexingFix;
        //  8909: dup            
        //  8910: aload           schema210
        //  8912: invokespecial   net/minecraft/util/datafix/fixes/ChestedHorsesInventoryZeroIndexingFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  8915: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8918: aload_0         /* builder */
        //  8919: sipush          3812
        //  8922: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8925: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8928: astore          schema211
        //  8930: aload_0         /* builder */
        //  8931: new             Lnet/minecraft/util/datafix/fixes/FixWolfHealth;
        //  8934: dup            
        //  8935: aload           schema211
        //  8937: invokespecial   net/minecraft/util/datafix/fixes/FixWolfHealth.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  8940: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8943: aload_0         /* builder */
        //  8944: sipush          3813
        //  8947: invokedynamic   BootstrapMethod #96, apply:()Ljava/util/function/BiFunction;
        //  8952: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8955: astore          schema212
        //  8957: aload_0         /* builder */
        //  8958: new             Lnet/minecraft/util/datafix/fixes/BlockPosFormatAndRenamesFix;
        //  8961: dup            
        //  8962: aload           schema212
        //  8964: invokespecial   net/minecraft/util/datafix/fixes/BlockPosFormatAndRenamesFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  8967: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  8970: aload_0         /* builder */
        //  8971: sipush          3814
        //  8974: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  8977: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  8980: astore          schema213
        //  8982: aload_0         /* builder */
        //  8983: new             Lnet/minecraft/util/datafix/fixes/AttributesRenameLegacy;
        //  8986: dup            
        //  8987: aload           schema213
        //  8989: ldc_w           "Rename jump strength attribute"
        //  8992: ldc_w           "minecraft:horse.jump_strength"
        //  8995: ldc_w           "minecraft:generic.jump_strength"
        //  8998: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        //  9001: invokespecial   net/minecraft/util/datafix/fixes/AttributesRenameLegacy.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/UnaryOperator;)V
        //  9004: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9007: aload_0         /* builder */
        //  9008: sipush          3816
        //  9011: invokedynamic   BootstrapMethod #97, apply:()Ljava/util/function/BiFunction;
        //  9016: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9019: astore          schema214
        //  9021: aload_0         /* builder */
        //  9022: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  9025: dup            
        //  9026: aload           schema214
        //  9028: ldc_w           "Added Bogged"
        //  9031: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  9034: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  9037: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9040: aload_0         /* builder */
        //  9041: sipush          3818
        //  9044: invokedynamic   BootstrapMethod #98, apply:()Ljava/util/function/BiFunction;
        //  9049: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9052: astore          schema215
        //  9054: aload_0         /* builder */
        //  9055: new             Lnet/minecraft/util/datafix/fixes/BeehiveFieldRenameFix;
        //  9058: dup            
        //  9059: aload           schema215
        //  9061: invokespecial   net/minecraft/util/datafix/fixes/BeehiveFieldRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9064: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9067: aload_0         /* builder */
        //  9068: new             Lnet/minecraft/util/datafix/fixes/EmptyItemInHotbarFix;
        //  9071: dup            
        //  9072: aload           schema215
        //  9074: invokespecial   net/minecraft/util/datafix/fixes/EmptyItemInHotbarFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9077: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9080: aload_0         /* builder */
        //  9081: sipush          3818
        //  9084: iconst_1       
        //  9085: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9088: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9091: astore          schema216
        //  9093: aload_0         /* builder */
        //  9094: new             Lnet/minecraft/util/datafix/fixes/BannerPatternFormatFix;
        //  9097: dup            
        //  9098: aload           schema216
        //  9100: invokespecial   net/minecraft/util/datafix/fixes/BannerPatternFormatFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9103: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9106: aload_0         /* builder */
        //  9107: sipush          3818
        //  9110: iconst_2       
        //  9111: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9114: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9117: astore          schema217
        //  9119: aload_0         /* builder */
        //  9120: new             Lnet/minecraft/util/datafix/fixes/TippedArrowPotionToItemFix;
        //  9123: dup            
        //  9124: aload           schema217
        //  9126: invokespecial   net/minecraft/util/datafix/fixes/TippedArrowPotionToItemFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9129: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9132: aload_0         /* builder */
        //  9133: sipush          3818
        //  9136: iconst_3       
        //  9137: invokedynamic   BootstrapMethod #99, apply:()Ljava/util/function/BiFunction;
        //  9142: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9145: astore          schema218
        //  9147: aload_0         /* builder */
        //  9148: new             Lnet/minecraft/util/datafix/fixes/WriteAndReadFix;
        //  9151: dup            
        //  9152: aload           schema218
        //  9154: ldc_w           "Inject data component types"
        //  9157: getstatic       net/minecraft/util/datafix/fixes/References.DATA_COMPONENTS:Lcom/mojang/datafixers/DSL$TypeReference;
        //  9160: invokespecial   net/minecraft/util/datafix/fixes/WriteAndReadFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  9163: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9166: aload_0         /* builder */
        //  9167: sipush          3818
        //  9170: iconst_4       
        //  9171: invokedynamic   BootstrapMethod #100, apply:()Ljava/util/function/BiFunction;
        //  9176: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9179: astore          schema219
        //  9181: aload_0         /* builder */
        //  9182: new             Lnet/minecraft/util/datafix/fixes/ParticleUnflatteningFix;
        //  9185: dup            
        //  9186: aload           schema219
        //  9188: invokespecial   net/minecraft/util/datafix/fixes/ParticleUnflatteningFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9191: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9194: aload_0         /* builder */
        //  9195: sipush          3818
        //  9198: iconst_5       
        //  9199: invokedynamic   BootstrapMethod #101, apply:()Ljava/util/function/BiFunction;
        //  9204: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9207: astore          schema220
        //  9209: aload_0         /* builder */
        //  9210: new             Lnet/minecraft/util/datafix/fixes/ItemStackComponentizationFix;
        //  9213: dup            
        //  9214: aload           schema220
        //  9216: invokespecial   net/minecraft/util/datafix/fixes/ItemStackComponentizationFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9219: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9222: aload_0         /* builder */
        //  9223: sipush          3818
        //  9226: bipush          6
        //  9228: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9231: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9234: astore          schema221
        //  9236: aload_0         /* builder */
        //  9237: new             Lnet/minecraft/util/datafix/fixes/AreaEffectCloudPotionFix;
        //  9240: dup            
        //  9241: aload           schema221
        //  9243: invokespecial   net/minecraft/util/datafix/fixes/AreaEffectCloudPotionFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9246: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9249: aload_0         /* builder */
        //  9250: sipush          3820
        //  9253: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9256: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9259: astore          schema222
        //  9261: aload_0         /* builder */
        //  9262: new             Lnet/minecraft/util/datafix/fixes/PlayerHeadBlockProfileFix;
        //  9265: dup            
        //  9266: aload           schema222
        //  9268: invokespecial   net/minecraft/util/datafix/fixes/PlayerHeadBlockProfileFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9271: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9274: aload_0         /* builder */
        //  9275: new             Lnet/minecraft/util/datafix/fixes/LodestoneCompassComponentFix;
        //  9278: dup            
        //  9279: aload           schema222
        //  9281: invokespecial   net/minecraft/util/datafix/fixes/LodestoneCompassComponentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9284: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9287: aload_0         /* builder */
        //  9288: sipush          3825
        //  9291: invokedynamic   BootstrapMethod #102, apply:()Ljava/util/function/BiFunction;
        //  9296: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9299: astore          schema223
        //  9301: aload_0         /* builder */
        //  9302: new             Lnet/minecraft/util/datafix/fixes/ItemStackCustomNameToOverrideComponentFix;
        //  9305: dup            
        //  9306: aload           schema223
        //  9308: invokespecial   net/minecraft/util/datafix/fixes/ItemStackCustomNameToOverrideComponentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9311: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9314: aload_0         /* builder */
        //  9315: new             Lnet/minecraft/util/datafix/fixes/BannerEntityCustomNameToOverrideComponentFix;
        //  9318: dup            
        //  9319: aload           schema223
        //  9321: invokespecial   net/minecraft/util/datafix/fixes/BannerEntityCustomNameToOverrideComponentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9324: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9327: aload_0         /* builder */
        //  9328: new             Lnet/minecraft/util/datafix/fixes/TrialSpawnerConfigFix;
        //  9331: dup            
        //  9332: aload           schema223
        //  9334: invokespecial   net/minecraft/util/datafix/fixes/TrialSpawnerConfigFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9337: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9340: aload_0         /* builder */
        //  9341: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  9344: dup            
        //  9345: aload           schema223
        //  9347: ldc_w           "Added Ominous Item Spawner"
        //  9350: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  9353: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  9356: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9359: aload_0         /* builder */
        //  9360: sipush          3828
        //  9363: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9366: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9369: astore          schema224
        //  9371: aload_0         /* builder */
        //  9372: new             Lnet/minecraft/util/datafix/fixes/EmptyItemInVillagerTradeFix;
        //  9375: dup            
        //  9376: aload           schema224
        //  9378: invokespecial   net/minecraft/util/datafix/fixes/EmptyItemInVillagerTradeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9381: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9384: aload_0         /* builder */
        //  9385: sipush          3833
        //  9388: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9391: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9394: astore          schema225
        //  9396: aload_0         /* builder */
        //  9397: new             Lnet/minecraft/util/datafix/fixes/RemoveEmptyItemInBrushableBlockFix;
        //  9400: dup            
        //  9401: aload           schema225
        //  9403: invokespecial   net/minecraft/util/datafix/fixes/RemoveEmptyItemInBrushableBlockFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9406: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9409: aload_0         /* builder */
        //  9410: sipush          3938
        //  9413: invokedynamic   BootstrapMethod #103, apply:()Ljava/util/function/BiFunction;
        //  9418: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9421: astore          schema226
        //  9423: aload_0         /* builder */
        //  9424: new             Lnet/minecraft/util/datafix/fixes/ProjectileStoredWeaponFix;
        //  9427: dup            
        //  9428: aload           schema226
        //  9430: invokespecial   net/minecraft/util/datafix/fixes/ProjectileStoredWeaponFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9433: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9436: aload_0         /* builder */
        //  9437: sipush          3939
        //  9440: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9443: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9446: astore          schema227
        //  9448: aload_0         /* builder */
        //  9449: new             Lnet/minecraft/util/datafix/fixes/FeatureFlagRemoveFix;
        //  9452: dup            
        //  9453: aload           schema227
        //  9455: ldc_w           "Remove 1.21 feature toggle"
        //  9458: ldc_w           "minecraft:update_1_21"
        //  9461: invokestatic    java/util/Set.of:(Ljava/lang/Object;)Ljava/util/Set;
        //  9464: invokespecial   net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Set;)V
        //  9467: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9470: aload_0         /* builder */
        //  9471: sipush          3943
        //  9474: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9477: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9480: astore          schema228
        //  9482: aload_0         /* builder */
        //  9483: new             Lnet/minecraft/util/datafix/fixes/OptionsMenuBlurrinessFix;
        //  9486: dup            
        //  9487: aload           schema228
        //  9489: invokespecial   net/minecraft/util/datafix/fixes/OptionsMenuBlurrinessFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9492: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9495: aload_0         /* builder */
        //  9496: sipush          3945
        //  9499: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9502: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9505: astore          schema229
        //  9507: aload_0         /* builder */
        //  9508: new             Lnet/minecraft/util/datafix/fixes/AttributeModifierIdFix;
        //  9511: dup            
        //  9512: aload           schema229
        //  9514: invokespecial   net/minecraft/util/datafix/fixes/AttributeModifierIdFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9517: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9520: aload_0         /* builder */
        //  9521: new             Lnet/minecraft/util/datafix/fixes/JukeboxTicksSinceSongStartedFix;
        //  9524: dup            
        //  9525: aload           schema229
        //  9527: invokespecial   net/minecraft/util/datafix/fixes/JukeboxTicksSinceSongStartedFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9530: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9533: aload_0         /* builder */
        //  9534: sipush          4054
        //  9537: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9540: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9543: astore          schema230
        //  9545: aload_0         /* builder */
        //  9546: new             Lnet/minecraft/util/datafix/fixes/OminousBannerRarityFix;
        //  9549: dup            
        //  9550: aload           schema230
        //  9552: invokespecial   net/minecraft/util/datafix/fixes/OminousBannerRarityFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9555: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9558: aload_0         /* builder */
        //  9559: sipush          4055
        //  9562: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9565: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9568: astore          schema231
        //  9570: aload_0         /* builder */
        //  9571: new             Lnet/minecraft/util/datafix/fixes/AttributeIdPrefixFix;
        //  9574: dup            
        //  9575: aload           schema231
        //  9577: invokespecial   net/minecraft/util/datafix/fixes/AttributeIdPrefixFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9580: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9583: aload_0         /* builder */
        //  9584: sipush          4057
        //  9587: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9590: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9593: astore          schema232
        //  9595: aload_0         /* builder */
        //  9596: new             Lnet/minecraft/util/datafix/fixes/CarvingStepRemoveFix;
        //  9599: dup            
        //  9600: aload           schema232
        //  9602: invokespecial   net/minecraft/util/datafix/fixes/CarvingStepRemoveFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9605: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9608: aload_0         /* builder */
        //  9609: sipush          4059
        //  9612: invokedynamic   BootstrapMethod #104, apply:()Ljava/util/function/BiFunction;
        //  9617: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9620: astore          schema233
        //  9622: aload_0         /* builder */
        //  9623: new             Lnet/minecraft/util/datafix/fixes/FoodToConsumableFix;
        //  9626: dup            
        //  9627: aload           schema233
        //  9629: invokespecial   net/minecraft/util/datafix/fixes/FoodToConsumableFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9632: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9635: aload_0         /* builder */
        //  9636: sipush          4061
        //  9639: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9642: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9645: astore          schema234
        //  9647: aload_0         /* builder */
        //  9648: new             Lnet/minecraft/util/datafix/fixes/TrialSpawnerConfigInRegistryFix;
        //  9651: dup            
        //  9652: aload           schema234
        //  9654: invokespecial   net/minecraft/util/datafix/fixes/TrialSpawnerConfigInRegistryFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9657: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9660: aload_0         /* builder */
        //  9661: sipush          4064
        //  9664: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9667: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9670: astore          schema235
        //  9672: aload_0         /* builder */
        //  9673: new             Lnet/minecraft/util/datafix/fixes/FireResistantToDamageResistantComponentFix;
        //  9676: dup            
        //  9677: aload           schema235
        //  9679: invokespecial   net/minecraft/util/datafix/fixes/FireResistantToDamageResistantComponentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9682: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9685: aload_0         /* builder */
        //  9686: sipush          4067
        //  9689: invokedynamic   BootstrapMethod #105, apply:()Ljava/util/function/BiFunction;
        //  9694: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9697: astore          schema236
        //  9699: aload_0         /* builder */
        //  9700: new             Lnet/minecraft/util/datafix/fixes/BoatSplitFix;
        //  9703: dup            
        //  9704: aload           schema236
        //  9706: invokespecial   net/minecraft/util/datafix/fixes/BoatSplitFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9709: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9712: aload_0         /* builder */
        //  9713: new             Lnet/minecraft/util/datafix/fixes/FeatureFlagRemoveFix;
        //  9716: dup            
        //  9717: aload           schema236
        //  9719: ldc_w           "Remove Bundle experimental feature flag"
        //  9722: ldc_w           "minecraft:bundle"
        //  9725: invokestatic    java/util/Set.of:(Ljava/lang/Object;)Ljava/util/Set;
        //  9728: invokespecial   net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Set;)V
        //  9731: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9734: aload_0         /* builder */
        //  9735: sipush          4068
        //  9738: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9741: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9744: astore          schema237
        //  9746: aload_0         /* builder */
        //  9747: new             Lnet/minecraft/util/datafix/fixes/LockComponentPredicateFix;
        //  9750: dup            
        //  9751: aload           schema237
        //  9753: invokespecial   net/minecraft/util/datafix/fixes/LockComponentPredicateFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9756: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9759: aload_0         /* builder */
        //  9760: new             Lnet/minecraft/util/datafix/fixes/ContainerBlockEntityLockPredicateFix;
        //  9763: dup            
        //  9764: aload           schema237
        //  9766: invokespecial   net/minecraft/util/datafix/fixes/ContainerBlockEntityLockPredicateFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9769: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9772: aload_0         /* builder */
        //  9773: sipush          4070
        //  9776: invokedynamic   BootstrapMethod #106, apply:()Ljava/util/function/BiFunction;
        //  9781: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9784: astore          schema238
        //  9786: aload_0         /* builder */
        //  9787: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  9790: dup            
        //  9791: aload           schema238
        //  9793: ldc_w           "Added Pale Oak Boat and Pale Oak Chest Boat"
        //  9796: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  9799: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  9802: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9805: aload_0         /* builder */
        //  9806: sipush          4071
        //  9809: invokedynamic   BootstrapMethod #107, apply:()Ljava/util/function/BiFunction;
        //  9814: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9817: astore          schema239
        //  9819: aload_0         /* builder */
        //  9820: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  9823: dup            
        //  9824: aload           schema239
        //  9826: ldc_w           "Added Creaking"
        //  9829: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  9832: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  9835: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9838: aload_0         /* builder */
        //  9839: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        //  9842: dup            
        //  9843: aload           schema239
        //  9845: ldc_w           "Added Creaking Heart"
        //  9848: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        //  9851: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        //  9854: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9857: aload_0         /* builder */
        //  9858: sipush          4081
        //  9861: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9864: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9867: astore          schema240
        //  9869: aload_0         /* builder */
        //  9870: new             Lnet/minecraft/util/datafix/fixes/EntitySalmonSizeFix;
        //  9873: dup            
        //  9874: aload           schema240
        //  9876: invokespecial   net/minecraft/util/datafix/fixes/EntitySalmonSizeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9879: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9882: aload_0         /* builder */
        //  9883: sipush          4173
        //  9886: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9889: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9892: astore          schema241
        //  9894: aload_0         /* builder */
        //  9895: new             Lnet/minecraft/util/datafix/fixes/EntityFieldsRenameFix;
        //  9898: dup            
        //  9899: aload           schema241
        //  9901: ldc_w           "Rename TNT Minecart fuse"
        //  9904: ldc_w           "minecraft:tnt_minecart"
        //  9907: ldc_w           "TNTFuse"
        //  9910: ldc_w           "fuse"
        //  9913: invokestatic    java/util/Map.of:(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        //  9916: invokespecial   net/minecraft/util/datafix/fixes/EntityFieldsRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;)V
        //  9919: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9922: aload_0         /* builder */
        //  9923: sipush          4175
        //  9926: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9929: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9932: astore          schema242
        //  9934: aload_0         /* builder */
        //  9935: new             Lnet/minecraft/util/datafix/fixes/EquippableAssetRenameFix;
        //  9938: dup            
        //  9939: aload           schema242
        //  9941: invokespecial   net/minecraft/util/datafix/fixes/EquippableAssetRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9944: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9947: aload_0         /* builder */
        //  9948: new             Lnet/minecraft/util/datafix/fixes/CustomModelDataExpandFix;
        //  9951: dup            
        //  9952: aload           schema242
        //  9954: invokespecial   net/minecraft/util/datafix/fixes/CustomModelDataExpandFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9957: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9960: aload_0         /* builder */
        //  9961: sipush          4176
        //  9964: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        //  9967: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        //  9970: astore          schema243
        //  9972: aload_0         /* builder */
        //  9973: new             Lnet/minecraft/util/datafix/fixes/InvalidBlockEntityLockFix;
        //  9976: dup            
        //  9977: aload           schema243
        //  9979: invokespecial   net/minecraft/util/datafix/fixes/InvalidBlockEntityLockFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9982: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9985: aload_0         /* builder */
        //  9986: new             Lnet/minecraft/util/datafix/fixes/InvalidLockComponentFix;
        //  9989: dup            
        //  9990: aload           schema243
        //  9992: invokespecial   net/minecraft/util/datafix/fixes/InvalidLockComponentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        //  9995: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        //  9998: aload_0         /* builder */
        //  9999: sipush          4180
        // 10002: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10005: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10008: astore          schema244
        // 10010: aload_0         /* builder */
        // 10011: new             Lnet/minecraft/util/datafix/fixes/FeatureFlagRemoveFix;
        // 10014: dup            
        // 10015: aload           schema244
        // 10017: ldc_w           "Remove Winter Drop toggle"
        // 10020: ldc_w           "minecraft:winter_drop"
        // 10023: invokestatic    java/util/Set.of:(Ljava/lang/Object;)Ljava/util/Set;
        // 10026: invokespecial   net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Set;)V
        // 10029: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10032: aload_0         /* builder */
        // 10033: sipush          4181
        // 10036: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10039: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10042: astore          schema245
        // 10044: aload_0         /* builder */
        // 10045: new             Lnet/minecraft/util/datafix/fixes/BlockEntityFurnaceBurnTimeFix;
        // 10048: dup            
        // 10049: aload           schema245
        // 10051: ldc_w           "minecraft:furnace"
        // 10054: invokespecial   net/minecraft/util/datafix/fixes/BlockEntityFurnaceBurnTimeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        // 10057: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10060: aload_0         /* builder */
        // 10061: new             Lnet/minecraft/util/datafix/fixes/BlockEntityFurnaceBurnTimeFix;
        // 10064: dup            
        // 10065: aload           schema245
        // 10067: ldc_w           "minecraft:smoker"
        // 10070: invokespecial   net/minecraft/util/datafix/fixes/BlockEntityFurnaceBurnTimeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        // 10073: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10076: aload_0         /* builder */
        // 10077: new             Lnet/minecraft/util/datafix/fixes/BlockEntityFurnaceBurnTimeFix;
        // 10080: dup            
        // 10081: aload           schema245
        // 10083: ldc_w           "minecraft:blast_furnace"
        // 10086: invokespecial   net/minecraft/util/datafix/fixes/BlockEntityFurnaceBurnTimeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        // 10089: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10092: aload_0         /* builder */
        // 10093: sipush          4187
        // 10096: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10099: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10102: astore          schema246
        // 10104: aload_0         /* builder */
        // 10105: new             Lnet/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix;
        // 10108: dup            
        // 10109: aload           schema246
        // 10111: ldc_w           "Villager follow range fix undo"
        // 10114: ldc_w           "minecraft:villager"
        // 10117: ldc_w           "minecraft:follow_range"
        // 10120: invokedynamic   BootstrapMethod #108, applyAsDouble:()Ljava/util/function/DoubleUnaryOperator;
        // 10125: invokespecial   net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/DoubleUnaryOperator;)V
        // 10128: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10131: aload_0         /* builder */
        // 10132: new             Lnet/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix;
        // 10135: dup            
        // 10136: aload           schema246
        // 10138: ldc_w           "Bee follow range fix"
        // 10141: ldc_w           "minecraft:bee"
        // 10144: ldc_w           "minecraft:follow_range"
        // 10147: invokedynamic   BootstrapMethod #109, applyAsDouble:()Ljava/util/function/DoubleUnaryOperator;
        // 10152: invokespecial   net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/DoubleUnaryOperator;)V
        // 10155: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10158: aload_0         /* builder */
        // 10159: new             Lnet/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix;
        // 10162: dup            
        // 10163: aload           schema246
        // 10165: ldc_w           "Allay follow range fix"
        // 10168: ldc_w           "minecraft:allay"
        // 10171: ldc_w           "minecraft:follow_range"
        // 10174: invokedynamic   BootstrapMethod #110, applyAsDouble:()Ljava/util/function/DoubleUnaryOperator;
        // 10179: invokespecial   net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/DoubleUnaryOperator;)V
        // 10182: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10185: aload_0         /* builder */
        // 10186: new             Lnet/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix;
        // 10189: dup            
        // 10190: aload           schema246
        // 10192: ldc_w           "Llama follow range fix"
        // 10195: ldc_w           "minecraft:llama"
        // 10198: ldc_w           "minecraft:follow_range"
        // 10201: invokedynamic   BootstrapMethod #111, applyAsDouble:()Ljava/util/function/DoubleUnaryOperator;
        // 10206: invokespecial   net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/DoubleUnaryOperator;)V
        // 10209: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10212: aload_0         /* builder */
        // 10213: new             Lnet/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix;
        // 10216: dup            
        // 10217: aload           schema246
        // 10219: ldc_w           "Piglin Brute follow range fix"
        // 10222: ldc_w           "minecraft:piglin_brute"
        // 10225: ldc_w           "minecraft:follow_range"
        // 10228: invokedynamic   BootstrapMethod #112, applyAsDouble:()Ljava/util/function/DoubleUnaryOperator;
        // 10233: invokespecial   net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/DoubleUnaryOperator;)V
        // 10236: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10239: aload_0         /* builder */
        // 10240: new             Lnet/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix;
        // 10243: dup            
        // 10244: aload           schema246
        // 10246: ldc_w           "Warden follow range fix"
        // 10249: ldc_w           "minecraft:warden"
        // 10252: ldc_w           "minecraft:follow_range"
        // 10255: invokedynamic   BootstrapMethod #113, applyAsDouble:()Ljava/util/function/DoubleUnaryOperator;
        // 10260: invokespecial   net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/DoubleUnaryOperator;)V
        // 10263: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10266: aload_0         /* builder */
        // 10267: sipush          4290
        // 10270: invokedynamic   BootstrapMethod #114, apply:()Ljava/util/function/BiFunction;
        // 10275: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10278: astore_w        256
        // 10282: aload_0         /* builder */
        // 10283: new             Lnet/minecraft/util/datafix/fixes/UnflattenTextComponentFix;
        // 10286: dup            
        // 10287: aload_w         schema247
        // 10291: invokespecial   net/minecraft/util/datafix/fixes/UnflattenTextComponentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10294: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10297: aload_0         /* builder */
        // 10298: sipush          4291
        // 10301: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10304: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10307: astore_w        257
        // 10311: aload_0         /* builder */
        // 10312: new             Lnet/minecraft/util/datafix/fixes/LegacyHoverEventFix;
        // 10315: dup            
        // 10316: aload_w         schema248
        // 10320: invokespecial   net/minecraft/util/datafix/fixes/LegacyHoverEventFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10323: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10326: aload_0         /* builder */
        // 10327: new             Lnet/minecraft/util/datafix/fixes/TextComponentStringifiedFlagsFix;
        // 10330: dup            
        // 10331: aload_w         schema248
        // 10335: invokespecial   net/minecraft/util/datafix/fixes/TextComponentStringifiedFlagsFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10338: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10341: aload_0         /* builder */
        // 10342: sipush          4292
        // 10345: invokedynamic   BootstrapMethod #115, apply:()Ljava/util/function/BiFunction;
        // 10350: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10353: astore_w        258
        // 10357: aload_0         /* builder */
        // 10358: new             Lnet/minecraft/util/datafix/fixes/TextComponentHoverAndClickEventFix;
        // 10361: dup            
        // 10362: aload_w         schema249
        // 10366: invokespecial   net/minecraft/util/datafix/fixes/TextComponentHoverAndClickEventFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10369: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10372: aload_0         /* builder */
        // 10373: sipush          4293
        // 10376: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10379: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10382: astore_w        259
        // 10386: aload_0         /* builder */
        // 10387: new             Lnet/minecraft/util/datafix/fixes/DropChancesFormatFix;
        // 10390: dup            
        // 10391: aload_w         schema250
        // 10395: invokespecial   net/minecraft/util/datafix/fixes/DropChancesFormatFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10398: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10401: aload_0         /* builder */
        // 10402: sipush          4294
        // 10405: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10408: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10411: astore_w        260
        // 10415: aload_0         /* builder */
        // 10416: new             Lnet/minecraft/util/datafix/fixes/BlockPropertyRenameAndFix;
        // 10419: dup            
        // 10420: aload_w         schema251
        // 10424: ldc_w           "CreakingHeartBlockStateFix"
        // 10427: ldc_w           "minecraft:creaking_heart"
        // 10430: ldc_w           "active"
        // 10433: ldc_w           "creaking_heart_state"
        // 10436: invokedynamic   BootstrapMethod #116, apply:()Ljava/util/function/UnaryOperator;
        // 10441: invokespecial   net/minecraft/util/datafix/fixes/BlockPropertyRenameAndFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/UnaryOperator;)V
        // 10444: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10447: aload_0         /* builder */
        // 10448: sipush          4295
        // 10451: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10454: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10457: astore_w        261
        // 10461: aload_0         /* builder */
        // 10462: new             Lnet/minecraft/util/datafix/fixes/BlendingDataFix;
        // 10465: dup            
        // 10466: aload_w         schema252
        // 10470: invokespecial   net/minecraft/util/datafix/fixes/BlendingDataFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10473: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10476: aload_0         /* builder */
        // 10477: sipush          4296
        // 10480: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10483: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10486: astore_w        262
        // 10490: aload_0         /* builder */
        // 10491: new             Lnet/minecraft/util/datafix/fixes/AreaEffectCloudDurationScaleFix;
        // 10494: dup            
        // 10495: aload_w         schema253
        // 10499: invokespecial   net/minecraft/util/datafix/fixes/AreaEffectCloudDurationScaleFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10502: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10505: aload_0         /* builder */
        // 10506: sipush          4297
        // 10509: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10512: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10515: astore_w        263
        // 10519: aload_0         /* builder */
        // 10520: new             Lnet/minecraft/util/datafix/fixes/ForcedChunkToTicketFix;
        // 10523: dup            
        // 10524: aload_w         schema254
        // 10528: invokespecial   net/minecraft/util/datafix/fixes/ForcedChunkToTicketFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10531: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10534: aload_0         /* builder */
        // 10535: sipush          4299
        // 10538: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10541: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10544: astore_w        264
        // 10548: aload_0         /* builder */
        // 10549: new             Lnet/minecraft/util/datafix/fixes/EntitySpawnerItemVariantComponentFix;
        // 10552: dup            
        // 10553: aload_w         schema255
        // 10557: invokespecial   net/minecraft/util/datafix/fixes/EntitySpawnerItemVariantComponentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10560: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10563: aload_0         /* builder */
        // 10564: sipush          4300
        // 10567: invokedynamic   BootstrapMethod #117, apply:()Ljava/util/function/BiFunction;
        // 10572: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10575: astore_w        265
        // 10579: aload_0         /* builder */
        // 10580: new             Lnet/minecraft/util/datafix/fixes/SaddleEquipmentSlotFix;
        // 10583: dup            
        // 10584: aload_w         schema256
        // 10588: invokespecial   net/minecraft/util/datafix/fixes/SaddleEquipmentSlotFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10591: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10594: aload_0         /* builder */
        // 10595: sipush          4301
        // 10598: invokedynamic   BootstrapMethod #118, apply:()Ljava/util/function/BiFunction;
        // 10603: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10606: astore_w        266
        // 10610: aload_0         /* builder */
        // 10611: new             Lnet/minecraft/util/datafix/fixes/EquipmentFormatFix;
        // 10614: dup            
        // 10615: aload_w         schema257
        // 10619: invokespecial   net/minecraft/util/datafix/fixes/EquipmentFormatFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10622: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10625: aload_0         /* builder */
        // 10626: sipush          4302
        // 10629: invokedynamic   BootstrapMethod #119, apply:()Ljava/util/function/BiFunction;
        // 10634: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10637: astore_w        267
        // 10641: aload_0         /* builder */
        // 10642: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        // 10645: dup            
        // 10646: aload_w         schema258
        // 10650: ldc_w           "Added Test and Test Instance Block Entities"
        // 10653: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        // 10656: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 10659: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10662: aload_0         /* builder */
        // 10663: sipush          4303
        // 10666: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10669: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10672: astore_w        268
        // 10676: aload_0         /* builder */
        // 10677: new             Lnet/minecraft/util/datafix/fixes/EntityFallDistanceFloatToDoubleFix;
        // 10680: dup            
        // 10681: aload_w         schema259
        // 10685: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        // 10688: invokespecial   net/minecraft/util/datafix/fixes/EntityFallDistanceFloatToDoubleFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 10691: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10694: aload_0         /* builder */
        // 10695: new             Lnet/minecraft/util/datafix/fixes/EntityFallDistanceFloatToDoubleFix;
        // 10698: dup            
        // 10699: aload_w         schema259
        // 10703: getstatic       net/minecraft/util/datafix/fixes/References.PLAYER:Lcom/mojang/datafixers/DSL$TypeReference;
        // 10706: invokespecial   net/minecraft/util/datafix/fixes/EntityFallDistanceFloatToDoubleFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 10709: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10712: aload_0         /* builder */
        // 10713: sipush          4305
        // 10716: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10719: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10722: astore_w        269
        // 10726: aload_0         /* builder */
        // 10727: new             Lnet/minecraft/util/datafix/fixes/BlockPropertyRenameAndFix;
        // 10730: dup            
        // 10731: aload_w         schema260
        // 10735: ldc_w           "rename test block mode"
        // 10738: ldc_w           "minecraft:test_block"
        // 10741: ldc_w           "test_block_mode"
        // 10744: ldc_w           "mode"
        // 10747: invokedynamic   BootstrapMethod #120, apply:()Ljava/util/function/UnaryOperator;
        // 10752: invokespecial   net/minecraft/util/datafix/fixes/BlockPropertyRenameAndFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/UnaryOperator;)V
        // 10755: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10758: aload_0         /* builder */
        // 10759: sipush          4306
        // 10762: invokedynamic   BootstrapMethod #121, apply:()Ljava/util/function/BiFunction;
        // 10767: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10770: astore_w        270
        // 10774: aload_0         /* builder */
        // 10775: new             Lnet/minecraft/util/datafix/fixes/ThrownPotionSplitFix;
        // 10778: dup            
        // 10779: aload_w         schema261
        // 10783: invokespecial   net/minecraft/util/datafix/fixes/ThrownPotionSplitFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10786: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10789: aload_0         /* builder */
        // 10790: sipush          4307
        // 10793: invokedynamic   BootstrapMethod #122, apply:()Ljava/util/function/BiFunction;
        // 10798: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10801: astore_w        271
        // 10805: aload_0         /* builder */
        // 10806: new             Lnet/minecraft/util/datafix/fixes/TooltipDisplayComponentFix;
        // 10809: dup            
        // 10810: aload_w         schema262
        // 10814: invokespecial   net/minecraft/util/datafix/fixes/TooltipDisplayComponentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10817: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10820: aload_0         /* builder */
        // 10821: sipush          4309
        // 10824: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10827: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10830: astore_w        272
        // 10834: aload_0         /* builder */
        // 10835: new             Lnet/minecraft/util/datafix/fixes/RaidRenamesDataFix;
        // 10838: dup            
        // 10839: aload_w         schema263
        // 10843: invokespecial   net/minecraft/util/datafix/fixes/RaidRenamesDataFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10846: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10849: aload_0         /* builder */
        // 10850: new             Lnet/minecraft/util/datafix/fixes/ChunkTicketUnpackPosFix;
        // 10853: dup            
        // 10854: aload_w         schema263
        // 10858: invokespecial   net/minecraft/util/datafix/fixes/ChunkTicketUnpackPosFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10861: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10864: aload_0         /* builder */
        // 10865: sipush          4311
        // 10868: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10871: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10874: astore_w        273
        // 10878: aload_0         /* builder */
        // 10879: new             Lnet/minecraft/util/datafix/fixes/AdvancementsRenameFix;
        // 10882: dup            
        // 10883: aload_w         schema264
        // 10887: iconst_0       
        // 10888: ldc_w           "Use lodestone category change"
        // 10891: ldc_w           "minecraft:nether/use_lodestone"
        // 10894: ldc_w           "minecraft:adventure/use_lodestone"
        // 10897: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 10900: invokespecial   net/minecraft/util/datafix/fixes/AdvancementsRenameFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;Ljava/util/function/Function;)V
        // 10903: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10906: aload_0         /* builder */
        // 10907: sipush          4312
        // 10910: invokedynamic   BootstrapMethod #123, apply:()Ljava/util/function/BiFunction;
        // 10915: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10918: astore_w        274
        // 10922: aload_0         /* builder */
        // 10923: new             Lnet/minecraft/util/datafix/fixes/PlayerEquipmentFix;
        // 10926: dup            
        // 10927: aload_w         schema265
        // 10931: invokespecial   net/minecraft/util/datafix/fixes/PlayerEquipmentFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10934: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10937: aload_0         /* builder */
        // 10938: sipush          4314
        // 10941: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 10944: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10947: astore_w        275
        // 10951: aload_0         /* builder */
        // 10952: new             Lnet/minecraft/util/datafix/fixes/InlineBlockPosFormatFix;
        // 10955: dup            
        // 10956: aload_w         schema266
        // 10960: invokespecial   net/minecraft/util/datafix/fixes/InlineBlockPosFormatFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 10963: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 10966: aload_0         /* builder */
        // 10967: sipush          4420
        // 10970: invokedynamic   BootstrapMethod #124, apply:()Ljava/util/function/BiFunction;
        // 10975: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10978: astore_w        276
        // 10982: aload_0         /* builder */
        // 10983: new             Lnet/minecraft/util/datafix/fixes/NamedEntityConvertUncheckedFix;
        // 10986: dup            
        // 10987: aload_w         schema267
        // 10991: ldc_w           "AreaEffectCloudCustomParticleFix"
        // 10994: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        // 10997: ldc_w           "minecraft:area_effect_cloud"
        // 11000: invokespecial   net/minecraft/util/datafix/fixes/NamedEntityConvertUncheckedFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;)V
        // 11003: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11006: aload_0         /* builder */
        // 11007: sipush          4421
        // 11010: invokedynamic   BootstrapMethod #125, apply:()Ljava/util/function/BiFunction;
        // 11015: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11018: astore_w        277
        // 11022: aload_0         /* builder */
        // 11023: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        // 11026: dup            
        // 11027: aload_w         schema268
        // 11031: ldc_w           "Added Happy Ghast"
        // 11034: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        // 11037: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 11040: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11043: aload_0         /* builder */
        // 11044: sipush          4424
        // 11047: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 11050: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11053: astore_w        278
        // 11057: aload_0         /* builder */
        // 11058: new             Lnet/minecraft/util/datafix/fixes/FeatureFlagRemoveFix;
        // 11061: dup            
        // 11062: aload_w         schema269
        // 11066: ldc_w           "Remove Locator Bar experimental feature flag"
        // 11069: ldc_w           "minecraft:locator_bar"
        // 11072: invokestatic    java/util/Set.of:(Ljava/lang/Object;)Ljava/util/Set;
        // 11075: invokespecial   net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Set;)V
        // 11078: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11081: aload_0         /* builder */
        // 11082: new             Lnet/minecraft/util/datafix/fixes/AddFieldFix;
        // 11085: dup            
        // 11086: aload_w         schema269
        // 11090: getstatic       net/minecraft/util/datafix/fixes/References.PLAYER:Lcom/mojang/datafixers/DSL$TypeReference;
        // 11093: ldc_w           "style"
        // 11096: invokedynamic   BootstrapMethod #126, apply:()Ljava/util/function/Function;
        // 11101: iconst_1       
        // 11102: anewarray       Ljava/lang/String;
        // 11105: dup            
        // 11106: iconst_0       
        // 11107: ldc_w           "locator_bar_icon"
        // 11110: aastore        
        // 11111: invokespecial   net/minecraft/util/datafix/fixes/AddFieldFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Ljava/util/function/Function;[Ljava/lang/String;)V
        // 11114: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11117: aload_0         /* builder */
        // 11118: new             Lnet/minecraft/util/datafix/fixes/AddFieldFix;
        // 11121: dup            
        // 11122: aload_w         schema269
        // 11126: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        // 11129: ldc_w           "style"
        // 11132: invokedynamic   BootstrapMethod #127, apply:()Ljava/util/function/Function;
        // 11137: iconst_1       
        // 11138: anewarray       Ljava/lang/String;
        // 11141: dup            
        // 11142: iconst_0       
        // 11143: ldc_w           "locator_bar_icon"
        // 11146: aastore        
        // 11147: invokespecial   net/minecraft/util/datafix/fixes/AddFieldFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Ljava/util/function/Function;[Ljava/lang/String;)V
        // 11150: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11153: aload_0         /* builder */
        // 11154: sipush          4531
        // 11157: invokedynamic   BootstrapMethod #128, apply:()Ljava/util/function/BiFunction;
        // 11162: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11165: astore_w        279
        // 11169: aload_0         /* builder */
        // 11170: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        // 11173: dup            
        // 11174: aload_w         schema270
        // 11178: ldc_w           "Added Copper Golem"
        // 11181: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        // 11184: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 11187: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11190: aload_0         /* builder */
        // 11191: sipush          4532
        // 11194: invokedynamic   BootstrapMethod #129, apply:()Ljava/util/function/BiFunction;
        // 11199: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11202: astore_w        280
        // 11206: aload_0         /* builder */
        // 11207: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        // 11210: dup            
        // 11211: aload_w         schema271
        // 11215: ldc_w           "Added Copper Golem Statue Block Entity"
        // 11218: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        // 11221: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 11224: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11227: aload_0         /* builder */
        // 11228: sipush          4533
        // 11231: invokedynamic   BootstrapMethod #130, apply:()Ljava/util/function/BiFunction;
        // 11236: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11239: astore_w        281
        // 11243: aload_0         /* builder */
        // 11244: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        // 11247: dup            
        // 11248: aload_w         schema272
        // 11252: ldc_w           "Added Shelf"
        // 11255: getstatic       net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        // 11258: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 11261: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11264: aload_0         /* builder */
        // 11265: sipush          4535
        // 11268: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 11271: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11274: astore_w        282
        // 11278: aload_0         /* builder */
        // 11279: new             Lnet/minecraft/util/datafix/fixes/CopperGolemWeatherStateFix;
        // 11282: dup            
        // 11283: aload_w         schema273
        // 11287: invokespecial   net/minecraft/util/datafix/fixes/CopperGolemWeatherStateFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 11290: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11293: aload_0         /* builder */
        // 11294: sipush          4537
        // 11297: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 11300: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11303: astore_w        283
        // 11307: aload_0         /* builder */
        // 11308: new             Lnet/minecraft/util/datafix/fixes/ChunkDeleteLightFix;
        // 11311: dup            
        // 11312: aload_w         schema274
        // 11316: invokespecial   net/minecraft/util/datafix/fixes/ChunkDeleteLightFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 11319: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11322: aload_0         /* builder */
        // 11323: sipush          4541
        // 11326: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 11329: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11332: astore_w        284
        // 11336: aload_0         /* builder */
        // 11337: aload_w         schema275
        // 11341: ldc_w           "Rename chain to iron_chain"
        // 11344: ldc_w           "minecraft:chain"
        // 11347: ldc_w           "minecraft:iron_chain"
        // 11350: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 11353: invokestatic    net/minecraft/util/datafix/fixes/BlockRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 11356: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11359: aload_0         /* builder */
        // 11360: aload_w         schema275
        // 11364: ldc_w           "Rename chain to iron_chain"
        // 11367: ldc_w           "minecraft:chain"
        // 11370: ldc_w           "minecraft:iron_chain"
        // 11373: invokestatic    net/minecraft/util/datafix/DataFixers.createRenamer:(Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 11376: invokestatic    net/minecraft/util/datafix/fixes/ItemRenameFix.create:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 11379: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11382: aload_0         /* builder */
        // 11383: sipush          4543
        // 11386: invokedynamic   BootstrapMethod #131, apply:()Ljava/util/function/BiFunction;
        // 11391: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11394: astore_w        285
        // 11398: aload_0         /* builder */
        // 11399: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        // 11402: dup            
        // 11403: aload_w         schema276
        // 11407: ldc_w           "Added Mannequin"
        // 11410: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        // 11413: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 11416: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11419: aload_0         /* builder */
        // 11420: sipush          4544
        // 11423: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 11426: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11429: astore_w        286
        // 11433: aload_0         /* builder */
        // 11434: new             Lnet/minecraft/util/datafix/fixes/LegacyWorldBorderFix;
        // 11437: dup            
        // 11438: aload_w         schema277
        // 11442: invokespecial   net/minecraft/util/datafix/fixes/LegacyWorldBorderFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 11445: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11448: aload_0         /* builder */
        // 11449: sipush          4548
        // 11452: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 11455: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11458: astore_w        287
        // 11462: aload_0         /* builder */
        // 11463: new             Lnet/minecraft/util/datafix/fixes/WorldSpawnDataFix;
        // 11466: dup            
        // 11467: aload_w         schema278
        // 11471: invokespecial   net/minecraft/util/datafix/fixes/WorldSpawnDataFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 11474: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11477: aload_0         /* builder */
        // 11478: new             Lnet/minecraft/util/datafix/fixes/PlayerRespawnDataFix;
        // 11481: dup            
        // 11482: aload_w         schema278
        // 11486: invokespecial   net/minecraft/util/datafix/fixes/PlayerRespawnDataFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 11489: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11492: aload_0         /* builder */
        // 11493: sipush          4648
        // 11496: invokedynamic   BootstrapMethod #132, apply:()Ljava/util/function/BiFunction;
        // 11501: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11504: astore_w        288
        // 11508: aload_0         /* builder */
        // 11509: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        // 11512: dup            
        // 11513: aload_w         schema279
        // 11517: ldc_w           "Added Nautilus and Zombie Nautilus"
        // 11520: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        // 11523: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 11526: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11529: aload_0         /* builder */
        // 11530: sipush          4649
        // 11533: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 11536: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11539: astore_w        289
        // 11543: aload_0         /* builder */
        // 11544: new             Lnet/minecraft/util/datafix/fixes/TridentAnimationFix;
        // 11547: dup            
        // 11548: aload_w         schema280
        // 11552: invokespecial   net/minecraft/util/datafix/fixes/TridentAnimationFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 11555: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11558: aload_0         /* builder */
        // 11559: sipush          4650
        // 11562: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 11565: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11568: astore_w        290
        // 11572: aload_0         /* builder */
        // 11573: new             Lnet/minecraft/util/datafix/fixes/DebugProfileOverlayReferenceFix;
        // 11576: dup            
        // 11577: aload_w         schema281
        // 11581: invokespecial   net/minecraft/util/datafix/fixes/DebugProfileOverlayReferenceFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 11584: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11587: aload_0         /* builder */
        // 11588: sipush          4651
        // 11591: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 11594: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11597: astore_w        291
        // 11601: aload_0         /* builder */
        // 11602: new             Lnet/minecraft/util/datafix/fixes/OptionsGraphicsModeSplitFix;
        // 11605: dup            
        // 11606: aload_w         schema282
        // 11610: ldc_w           "cutoutLeaves"
        // 11613: ldc_w           "false"
        // 11616: ldc_w           "true"
        // 11619: ldc_w           "true"
        // 11622: invokespecial   net/minecraft/util/datafix/fixes/OptionsGraphicsModeSplitFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
        // 11625: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11628: aload_0         /* builder */
        // 11629: new             Lnet/minecraft/util/datafix/fixes/OptionsGraphicsModeSplitFix;
        // 11632: dup            
        // 11633: aload_w         schema282
        // 11637: ldc_w           "weatherRadius"
        // 11640: ldc_w           "5"
        // 11643: ldc_w           "10"
        // 11646: ldc_w           "10"
        // 11649: invokespecial   net/minecraft/util/datafix/fixes/OptionsGraphicsModeSplitFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
        // 11652: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11655: aload_0         /* builder */
        // 11656: new             Lnet/minecraft/util/datafix/fixes/OptionsGraphicsModeSplitFix;
        // 11659: dup            
        // 11660: aload_w         schema282
        // 11664: ldc_w           "vignette"
        // 11667: ldc_w           "false"
        // 11670: ldc_w           "true"
        // 11673: ldc_w           "true"
        // 11676: invokespecial   net/minecraft/util/datafix/fixes/OptionsGraphicsModeSplitFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
        // 11679: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11682: aload_0         /* builder */
        // 11683: new             Lnet/minecraft/util/datafix/fixes/OptionsGraphicsModeSplitFix;
        // 11686: dup            
        // 11687: aload_w         schema282
        // 11691: ldc_w           "improvedTransparency"
        // 11694: ldc_w           "false"
        // 11697: ldc_w           "false"
        // 11700: ldc_w           "true"
        // 11703: invokespecial   net/minecraft/util/datafix/fixes/OptionsGraphicsModeSplitFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
        // 11706: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11709: aload_0         /* builder */
        // 11710: new             Lnet/minecraft/util/datafix/fixes/OptionsSetGraphicsPresetToCustomFix;
        // 11713: dup            
        // 11714: aload_w         schema282
        // 11718: invokespecial   net/minecraft/util/datafix/fixes/OptionsSetGraphicsPresetToCustomFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 11721: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11724: aload_0         /* builder */
        // 11725: sipush          4656
        // 11728: invokedynamic   BootstrapMethod #133, apply:()Ljava/util/function/BiFunction;
        // 11733: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11736: astore_w        292
        // 11740: aload_0         /* builder */
        // 11741: new             Lnet/minecraft/util/datafix/fixes/AddNewChoices;
        // 11744: dup            
        // 11745: aload_w         schema283
        // 11749: ldc_w           "Added Parched and Camel Husk"
        // 11752: getstatic       net/minecraft/util/datafix/fixes/References.ENTITY:Lcom/mojang/datafixers/DSL$TypeReference;
        // 11755: invokespecial   net/minecraft/util/datafix/fixes/AddNewChoices.<init>:(Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 11758: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11761: aload_0         /* builder */
        // 11762: sipush          4657
        // 11765: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 11768: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11771: astore_w        293
        // 11775: aload_0         /* builder */
        // 11776: new             Lnet/minecraft/util/datafix/fixes/WorldBorderWarningTimeFix;
        // 11779: dup            
        // 11780: aload_w         schema284
        // 11784: invokespecial   net/minecraft/util/datafix/fixes/WorldBorderWarningTimeFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 11787: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11790: aload_0         /* builder */
        // 11791: sipush          4658
        // 11794: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 11797: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11800: astore_w        294
        // 11804: aload_0         /* builder */
        // 11805: new             Lnet/minecraft/util/datafix/fixes/GameRuleRegistryFix;
        // 11808: dup            
        // 11809: aload_w         schema285
        // 11813: invokespecial   net/minecraft/util/datafix/fixes/GameRuleRegistryFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;)V
        // 11816: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11819: aload_0         /* builder */
        // 11820: sipush          4661
        // 11823: getstatic       net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED:Ljava/util/function/BiFunction;
        // 11826: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addSchema:(ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11829: astore_w        295
        // 11833: aload_0         /* builder */
        // 11834: new             Lnet/minecraft/util/datafix/fixes/OptionsMusicToastFix;
        // 11837: dup            
        // 11838: aload_w         schema286
        // 11842: iconst_0       
        // 11843: invokespecial   net/minecraft/util/datafix/fixes/OptionsMusicToastFix.<init>:(Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 11846: invokevirtual   com/mojang/datafixers/DataFixerBuilder.addFixer:(Lcom/mojang/datafixers/DataFix;)V
        // 11849: return         
        // 
        // The error that occurred was:
        // 
        // java.lang.NullPointerException: Cannot read field "references" because "newVariable" is null
        //     at com.strobel.decompiler.ast.AstBuilder.convertLocalVariables(AstBuilder.java:2945)
        //     at com.strobel.decompiler.ast.AstBuilder.performStackAnalysis(AstBuilder.java:2501)
        //     at com.strobel.decompiler.ast.AstBuilder.build(AstBuilder.java:108)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:203)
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
    
    private static UnaryOperator<String> createRenamerNoNamespace(final Map<String, String> renameMap) {
        return (UnaryOperator<String>)(string -> renameMap.getOrDefault(string, string));
    }
    
    private static UnaryOperator<String> createRenamer(final Map<String, String> renameMap) {
        return (UnaryOperator<String>)(string -> renameMap.getOrDefault(NamespacedSchema.ensureNamespaced(string), string));
    }
    
    private static UnaryOperator<String> createRenamer(final String oldName, final String newName) {
        return (UnaryOperator<String>)(string -> Objects.equals(NamespacedSchema.ensureNamespaced(string), oldName) ? newName : string);
    }
    
    static {
        SAME = Schema::new;
        SAME_NAMESPACED = NamespacedSchema::new;
        DATA_FIXER = createFixerUpper();
    }
}
