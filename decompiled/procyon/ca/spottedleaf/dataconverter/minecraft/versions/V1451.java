// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import net.minecraft.resources.Identifier;

public final class V1451
{
    private static final int VERSION = 1451;
    
    public static String packWithDot(final String string) {
        final Identifier resourceLocation = Identifier.tryParse(string);
        return (resourceLocation != null) ? (resourceLocation.getNamespace() + "." + resourceLocation.getPath()) : string;
    }
    
    public static void register() {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     3: sipush          1451
        //     6: iconst_0       
        //     7: ldc             "minecraft:trapped_chest"
        //     9: new             Lca/spottedleaf/dataconverter/minecraft/walkers/itemstack/DataWalkerItemLists;
        //    12: dup            
        //    13: iconst_1       
        //    14: anewarray       Ljava/lang/String;
        //    17: dup            
        //    18: iconst_0       
        //    19: ldc             "Items"
        //    21: aastore        
        //    22: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/itemstack/DataWalkerItemLists.<init>:([Ljava/lang/String;)V
        //    25: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //    28: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.CHUNK:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //    31: new             Lca/spottedleaf/dataconverter/minecraft/converters/chunk/ConverterFlattenChunk;
        //    34: dup            
        //    35: invokespecial   ca/spottedleaf/dataconverter/minecraft/converters/chunk/ConverterFlattenChunk.<init>:()V
        //    38: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType.addStructureConverter:(Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //    41: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.CHUNK:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //    44: sipush          1451
        //    47: iconst_1       
        //    48: invokedynamic   BootstrapMethod #1, walk:()Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;
        //    53: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType.addStructureWalker:(IILca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //    56: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.TILE_ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //    59: ldc             "minecraft:piston"
        //    61: new             Lca/spottedleaf/dataconverter/minecraft/versions/V1451$1;
        //    64: dup            
        //    65: sipush          1451
        //    68: iconst_2       
        //    69: invokespecial   ca/spottedleaf/dataconverter/minecraft/versions/V1451$1.<init>:(II)V
        //    72: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addConverterForId:(Ljava/lang/String;Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //    75: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.TILE_ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //    78: sipush          1451
        //    81: iconst_2       
        //    82: ldc             "minecraft:piston"
        //    84: new             Lca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths;
        //    87: dup            
        //    88: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.BLOCK_STATE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //    91: iconst_1       
        //    92: anewarray       Ljava/lang/String;
        //    95: dup            
        //    96: iconst_0       
        //    97: ldc             "blockState"
        //    99: aastore        
        //   100: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths.<init>:(Lca/spottedleaf/dataconverter/converters/datatypes/DataType;[Ljava/lang/String;)V
        //   103: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   106: invokestatic    ca/spottedleaf/dataconverter/minecraft/converters/entity/ConverterFlattenEntity.register:()V
        //   109: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ITEM_STACK:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   112: ldc             "minecraft:filled_map"
        //   114: new             Lca/spottedleaf/dataconverter/minecraft/versions/V1451$2;
        //   117: dup            
        //   118: sipush          1451
        //   121: iconst_3       
        //   122: invokespecial   ca/spottedleaf/dataconverter/minecraft/versions/V1451$2.<init>:(II)V
        //   125: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addConverterForId:(Ljava/lang/String;Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //   128: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   131: sipush          1451
        //   134: iconst_3       
        //   135: ldc             "minecraft:potion"
        //   137: new             Lca/spottedleaf/dataconverter/minecraft/walkers/itemstack/DataWalkerItems;
        //   140: dup            
        //   141: iconst_1       
        //   142: anewarray       Ljava/lang/String;
        //   145: dup            
        //   146: iconst_0       
        //   147: ldc             "Potion"
        //   149: aastore        
        //   150: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/itemstack/DataWalkerItems.<init>:([Ljava/lang/String;)V
        //   153: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   156: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   159: sipush          1451
        //   162: iconst_3       
        //   163: ldc             "minecraft:arrow"
        //   165: new             Lca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths;
        //   168: dup            
        //   169: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.BLOCK_STATE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   172: iconst_1       
        //   173: anewarray       Ljava/lang/String;
        //   176: dup            
        //   177: iconst_0       
        //   178: ldc             "inBlockState"
        //   180: aastore        
        //   181: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths.<init>:(Lca/spottedleaf/dataconverter/converters/datatypes/DataType;[Ljava/lang/String;)V
        //   184: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   187: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   190: sipush          1451
        //   193: iconst_3       
        //   194: ldc             "minecraft:enderman"
        //   196: new             Lca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths;
        //   199: dup            
        //   200: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.BLOCK_STATE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   203: iconst_1       
        //   204: anewarray       Ljava/lang/String;
        //   207: dup            
        //   208: iconst_0       
        //   209: ldc             "carriedBlockState"
        //   211: aastore        
        //   212: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths.<init>:(Lca/spottedleaf/dataconverter/converters/datatypes/DataType;[Ljava/lang/String;)V
        //   215: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   218: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   221: sipush          1451
        //   224: iconst_3       
        //   225: ldc             "minecraft:falling_block"
        //   227: new             Lca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths;
        //   230: dup            
        //   231: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.BLOCK_STATE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   234: iconst_1       
        //   235: anewarray       Ljava/lang/String;
        //   238: dup            
        //   239: iconst_0       
        //   240: ldc             "BlockState"
        //   242: aastore        
        //   243: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths.<init>:(Lca/spottedleaf/dataconverter/converters/datatypes/DataType;[Ljava/lang/String;)V
        //   246: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   249: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   252: sipush          1451
        //   255: iconst_3       
        //   256: ldc             "minecraft:falling_block"
        //   258: new             Lca/spottedleaf/dataconverter/minecraft/walkers/tile_entity/DataWalkerTileEntities;
        //   261: dup            
        //   262: iconst_1       
        //   263: anewarray       Ljava/lang/String;
        //   266: dup            
        //   267: iconst_0       
        //   268: ldc             "TileEntityData"
        //   270: aastore        
        //   271: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/tile_entity/DataWalkerTileEntities.<init>:([Ljava/lang/String;)V
        //   274: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   277: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   280: sipush          1451
        //   283: iconst_3       
        //   284: ldc             "minecraft:spectral_arrow"
        //   286: new             Lca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths;
        //   289: dup            
        //   290: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.BLOCK_STATE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   293: iconst_1       
        //   294: anewarray       Ljava/lang/String;
        //   297: dup            
        //   298: iconst_0       
        //   299: ldc             "inBlockState"
        //   301: aastore        
        //   302: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths.<init>:(Lca/spottedleaf/dataconverter/converters/datatypes/DataType;[Ljava/lang/String;)V
        //   305: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   308: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   311: sipush          1451
        //   314: iconst_3       
        //   315: ldc             "minecraft:chest_minecart"
        //   317: new             Lca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths;
        //   320: dup            
        //   321: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.BLOCK_STATE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   324: iconst_1       
        //   325: anewarray       Ljava/lang/String;
        //   328: dup            
        //   329: iconst_0       
        //   330: ldc             "DisplayState"
        //   332: aastore        
        //   333: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths.<init>:(Lca/spottedleaf/dataconverter/converters/datatypes/DataType;[Ljava/lang/String;)V
        //   336: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   339: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   342: sipush          1451
        //   345: iconst_3       
        //   346: ldc             "minecraft:chest_minecart"
        //   348: new             Lca/spottedleaf/dataconverter/minecraft/walkers/itemstack/DataWalkerItemLists;
        //   351: dup            
        //   352: iconst_1       
        //   353: anewarray       Ljava/lang/String;
        //   356: dup            
        //   357: iconst_0       
        //   358: ldc             "Items"
        //   360: aastore        
        //   361: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/itemstack/DataWalkerItemLists.<init>:([Ljava/lang/String;)V
        //   364: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   367: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   370: sipush          1451
        //   373: iconst_3       
        //   374: ldc             "minecraft:commandblock_minecart"
        //   376: new             Lca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths;
        //   379: dup            
        //   380: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.BLOCK_STATE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   383: iconst_1       
        //   384: anewarray       Ljava/lang/String;
        //   387: dup            
        //   388: iconst_0       
        //   389: ldc             "DisplayState"
        //   391: aastore        
        //   392: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths.<init>:(Lca/spottedleaf/dataconverter/converters/datatypes/DataType;[Ljava/lang/String;)V
        //   395: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   398: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   401: sipush          1451
        //   404: iconst_3       
        //   405: ldc             "minecraft:commandblock_minecart"
        //   407: new             Lca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths;
        //   410: dup            
        //   411: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.TEXT_COMPONENT:Lca/spottedleaf/dataconverter/minecraft/datatypes/DynamicDataType;
        //   414: iconst_1       
        //   415: anewarray       Ljava/lang/String;
        //   418: dup            
        //   419: iconst_0       
        //   420: ldc             "LastOutput"
        //   422: aastore        
        //   423: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths.<init>:(Lca/spottedleaf/dataconverter/converters/datatypes/DataType;[Ljava/lang/String;)V
        //   426: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   429: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   432: sipush          1451
        //   435: iconst_3       
        //   436: ldc             "minecraft:furnace_minecart"
        //   438: new             Lca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths;
        //   441: dup            
        //   442: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.BLOCK_STATE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   445: iconst_1       
        //   446: anewarray       Ljava/lang/String;
        //   449: dup            
        //   450: iconst_0       
        //   451: ldc             "DisplayState"
        //   453: aastore        
        //   454: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths.<init>:(Lca/spottedleaf/dataconverter/converters/datatypes/DataType;[Ljava/lang/String;)V
        //   457: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   460: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   463: sipush          1451
        //   466: iconst_3       
        //   467: ldc             "minecraft:hopper_minecart"
        //   469: new             Lca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths;
        //   472: dup            
        //   473: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.BLOCK_STATE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   476: iconst_1       
        //   477: anewarray       Ljava/lang/String;
        //   480: dup            
        //   481: iconst_0       
        //   482: ldc             "DisplayState"
        //   484: aastore        
        //   485: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths.<init>:(Lca/spottedleaf/dataconverter/converters/datatypes/DataType;[Ljava/lang/String;)V
        //   488: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   491: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   494: sipush          1451
        //   497: iconst_3       
        //   498: ldc             "minecraft:hopper_minecart"
        //   500: new             Lca/spottedleaf/dataconverter/minecraft/walkers/itemstack/DataWalkerItemLists;
        //   503: dup            
        //   504: iconst_1       
        //   505: anewarray       Ljava/lang/String;
        //   508: dup            
        //   509: iconst_0       
        //   510: ldc             "Items"
        //   512: aastore        
        //   513: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/itemstack/DataWalkerItemLists.<init>:([Ljava/lang/String;)V
        //   516: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   519: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   522: sipush          1451
        //   525: iconst_3       
        //   526: ldc             "minecraft:minecart"
        //   528: new             Lca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths;
        //   531: dup            
        //   532: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.BLOCK_STATE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   535: iconst_1       
        //   536: anewarray       Ljava/lang/String;
        //   539: dup            
        //   540: iconst_0       
        //   541: ldc             "DisplayState"
        //   543: aastore        
        //   544: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths.<init>:(Lca/spottedleaf/dataconverter/converters/datatypes/DataType;[Ljava/lang/String;)V
        //   547: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   550: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   553: sipush          1451
        //   556: iconst_3       
        //   557: ldc             "minecraft:spawner_minecart"
        //   559: new             Lca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths;
        //   562: dup            
        //   563: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.BLOCK_STATE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   566: iconst_1       
        //   567: anewarray       Ljava/lang/String;
        //   570: dup            
        //   571: iconst_0       
        //   572: ldc             "DisplayState"
        //   574: aastore        
        //   575: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths.<init>:(Lca/spottedleaf/dataconverter/converters/datatypes/DataType;[Ljava/lang/String;)V
        //   578: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   581: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   584: sipush          1451
        //   587: iconst_3       
        //   588: ldc             "minecraft:spawner_minecart"
        //   590: invokedynamic   BootstrapMethod #2, walk:()Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;
        //   595: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   598: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   601: sipush          1451
        //   604: iconst_3       
        //   605: ldc             "minecraft:tnt_minecart"
        //   607: new             Lca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths;
        //   610: dup            
        //   611: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.BLOCK_STATE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   614: iconst_1       
        //   615: anewarray       Ljava/lang/String;
        //   618: dup            
        //   619: iconst_0       
        //   620: ldc             "DisplayState"
        //   622: aastore        
        //   623: invokespecial   ca/spottedleaf/dataconverter/minecraft/walkers/generic/DataWalkerTypePaths.<init>:(Lca/spottedleaf/dataconverter/converters/datatypes/DataType;[Ljava/lang/String;)V
        //   626: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addWalker:(IILjava/lang/String;Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   629: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.BLOCK_NAME:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCValueType;
        //   632: new             Lca/spottedleaf/dataconverter/minecraft/versions/V1451$3;
        //   635: dup            
        //   636: sipush          1451
        //   639: iconst_4       
        //   640: invokespecial   ca/spottedleaf/dataconverter/minecraft/versions/V1451$3.<init>:(II)V
        //   643: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCValueType.addConverter:(Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //   646: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ITEM_STACK:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   649: new             Lca/spottedleaf/dataconverter/minecraft/converters/itemstack/ConverterFlattenItemStack;
        //   652: dup            
        //   653: invokespecial   ca/spottedleaf/dataconverter/minecraft/converters/itemstack/ConverterFlattenItemStack.<init>:()V
        //   656: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addStructureConverter:(Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //   659: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ITEM_STACK:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   662: ldc             "minecraft:spawn_egg"
        //   664: new             Lca/spottedleaf/dataconverter/minecraft/converters/itemstack/ConverterFlattenSpawnEgg;
        //   667: dup            
        //   668: sipush          1451
        //   671: iconst_5       
        //   672: invokespecial   ca/spottedleaf/dataconverter/minecraft/converters/itemstack/ConverterFlattenSpawnEgg.<init>:(II)V
        //   675: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addConverterForId:(Ljava/lang/String;Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //   678: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.TILE_ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   681: ldc             "minecraft:banner"
        //   683: new             Lca/spottedleaf/dataconverter/minecraft/versions/V1451$4;
        //   686: dup            
        //   687: sipush          1451
        //   690: iconst_5       
        //   691: invokespecial   ca/spottedleaf/dataconverter/minecraft/versions/V1451$4.<init>:(II)V
        //   694: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addConverterForId:(Ljava/lang/String;Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //   697: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.LEVEL:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   700: new             Lca/spottedleaf/dataconverter/minecraft/versions/V1451$5;
        //   703: dup            
        //   704: sipush          1451
        //   707: iconst_5       
        //   708: invokespecial   ca/spottedleaf/dataconverter/minecraft/versions/V1451$5.<init>:(II)V
        //   711: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType.addStructureConverter:(Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //   714: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.STATS:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   717: invokestatic    ca/spottedleaf/dataconverter/minecraft/converters/stats/ConverterFlattenStats.makeStatsConverter:()Lca/spottedleaf/dataconverter/converters/DataConverter;
        //   720: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType.addStructureConverter:(Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //   723: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.OBJECTIVE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   726: invokestatic    ca/spottedleaf/dataconverter/minecraft/converters/stats/ConverterFlattenStats.makeObjectiveConverter:()Lca/spottedleaf/dataconverter/converters/DataConverter;
        //   729: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType.addStructureConverter:(Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //   732: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.TILE_ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   735: ldc_w           "minecraft:jukebox"
        //   738: new             Lca/spottedleaf/dataconverter/minecraft/versions/V1451$6;
        //   741: dup            
        //   742: sipush          1451
        //   745: bipush          6
        //   747: invokespecial   ca/spottedleaf/dataconverter/minecraft/versions/V1451$6.<init>:(II)V
        //   750: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addConverterForId:(Ljava/lang/String;Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //   753: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.STATS:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   756: sipush          1451
        //   759: bipush          6
        //   761: invokedynamic   BootstrapMethod #3, walk:()Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;
        //   766: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType.addStructureWalker:(IILca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   769: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.OBJECTIVE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   772: sipush          1451
        //   775: bipush          6
        //   777: new             Lca/spottedleaf/dataconverter/minecraft/versions/V1451$7;
        //   780: dup            
        //   781: invokespecial   ca/spottedleaf/dataconverter/minecraft/versions/V1451$7.<init>:()V
        //   784: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType.addStructureHook:(IILca/spottedleaf/dataconverter/converters/datatypes/DataHook;)V
        //   787: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.OBJECTIVE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   790: sipush          1451
        //   793: bipush          6
        //   795: invokedynamic   BootstrapMethod #4, walk:()Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;
        //   800: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType.addStructureWalker:(IILca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   803: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.STRUCTURE_FEATURE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   806: new             Lca/spottedleaf/dataconverter/minecraft/versions/V1451$8;
        //   809: dup            
        //   810: sipush          1451
        //   813: bipush          7
        //   815: invokespecial   ca/spottedleaf/dataconverter/minecraft/versions/V1451$8.<init>:(II)V
        //   818: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType.addStructureConverter:(Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //   821: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.ENTITY:Lca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType;
        //   824: ldc_w           "minecraft:villager"
        //   827: new             Lca/spottedleaf/dataconverter/minecraft/versions/V1451$9;
        //   830: dup            
        //   831: sipush          1451
        //   834: bipush          7
        //   836: invokespecial   ca/spottedleaf/dataconverter/minecraft/versions/V1451$9.<init>:(II)V
        //   839: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/IDDataType.addConverterForId:(Ljava/lang/String;Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //   842: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.STRUCTURE_FEATURE:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //   845: sipush          1451
        //   848: bipush          7
        //   850: invokedynamic   BootstrapMethod #5, walk:()Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;
        //   855: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType.addStructureWalker:(IILca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //   858: return         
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
    
    private V1451() {
    }
}
