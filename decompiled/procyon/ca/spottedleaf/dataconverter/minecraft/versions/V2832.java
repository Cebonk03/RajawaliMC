// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashSet;
import java.util.Arrays;
import com.mojang.logging.LogUtils;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap;
import org.apache.commons.lang3.mutable.MutableBoolean;
import java.util.Iterator;
import java.util.BitSet;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.types.Types;
import java.util.Collection;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import java.util.Set;
import org.slf4j.Logger;

public final class V2832
{
    private static final Logger LOGGER;
    private static final int VERSION = 2832;
    private static final String[] BIOMES_BY_ID;
    private static final String[] HEIGHTMAP_TYPES;
    private static final Set<String> STATUS_IS_OR_AFTER_SURFACE;
    private static final Set<String> STATUS_IS_OR_AFTER_NOISE;
    private static final Set<String> BLOCKS_BEFORE_FEATURE_STATUS;
    
    private static int getObjectsPerValue(final long[] val) {
        return (4096 + val.length - 1) / val.length;
    }
    
    private static long[] resize(final long[] val, final int oldBitsPerObject, final int newBitsPerObject) {
        final long oldMask = (1L << oldBitsPerObject) - 1L;
        final long newMask = (1L << newBitsPerObject) - 1L;
        final int oldObjectsPerValue = 64 / oldBitsPerObject;
        final int newObjectsPerValue = 64 / newBitsPerObject;
        if (newBitsPerObject == oldBitsPerObject) {
            return val;
        }
        final int items = 4096;
        final long[] ret = new long[(4096 + newObjectsPerValue - 1) / newObjectsPerValue];
        final int expectedSize = (4096 + oldObjectsPerValue - 1) / oldObjectsPerValue;
        if (val.length != expectedSize) {
            throw new IllegalStateException("Expected size: " + expectedSize + ", got: " + val.length);
        }
        int shift = 0;
        int idx = 0;
        long newCurr = 0L;
        int currItem = 0;
        for (int i = 0; i < val.length; ++i) {
            final long oldCurr = val[i];
            for (int objIdx = 0; currItem < 4096 && objIdx + oldBitsPerObject <= 64; objIdx += oldBitsPerObject, ++currItem) {
                final long value = oldCurr >> objIdx & oldMask;
                if ((value & newMask) != value) {
                    throw new IllegalStateException("Old data storage has values that cannot be moved into new palette (would erase data)!");
                }
                newCurr |= value << shift;
                shift += newBitsPerObject;
                if (shift + newBitsPerObject > 64) {
                    ret[idx++] = newCurr;
                    shift = 0;
                    newCurr = 0L;
                }
            }
        }
        if (shift != 0) {
            ret[idx] = newCurr;
        }
        return ret;
    }
    
    private static void fixLithiumChunks(final MapType data) {
        final MapType level = data.getMap("Level");
        if (level == null) {
            return;
        }
        final int chunkX = level.getInt("xPos");
        final int chunkZ = level.getInt("zPos");
        final ListType sections = level.getList("Sections", ObjectType.MAP);
        if (sections == null) {
            return;
        }
        for (int i = 0, len = sections.size(); i < len; ++i) {
            final MapType section = sections.getMap(i);
            final int sectionY = section.getInt("Y");
            final ListType palette = section.getList("Palette", ObjectType.MAP);
            final long[] blockStates = section.getLongs("BlockStates");
            if (palette != null) {
                if (blockStates != null) {
                    final int expectedBits = Math.max(4, ceilLog2(palette.size()));
                    final int gotObjectsPerValue = getObjectsPerValue(blockStates);
                    final int gotBits = 64 / gotObjectsPerValue;
                    if (expectedBits != gotBits) {
                        try {
                            section.setLongs("BlockStates", resize(blockStates, gotBits, expectedBits));
                        }
                        catch (final Exception ex) {
                            V2832.LOGGER.error("Failed to rewrite mismatched palette and data storage for section y: " + sectionY + " for chunk [" + chunkX + "," + chunkZ + "], palette entries: " + palette.size() + ", data storage size: " + blockStates.length, (Throwable)ex);
                        }
                    }
                }
            }
        }
    }
    
    public static void register() {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     3: new             Lca/spottedleaf/dataconverter/minecraft/versions/V2832$1;
        //     6: dup            
        //     7: sipush          2832
        //    10: invokespecial   ca/spottedleaf/dataconverter/minecraft/versions/V2832$1.<init>:(I)V
        //    13: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType.addStructureConverter:(Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //    16: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.CHUNK:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //    19: new             Lca/spottedleaf/dataconverter/minecraft/versions/V2832$2;
        //    22: dup            
        //    23: sipush          2832
        //    26: invokespecial   ca/spottedleaf/dataconverter/minecraft/versions/V2832$2.<init>:(I)V
        //    29: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType.addStructureConverter:(Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //    32: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.WORLD_GEN_SETTINGS:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //    35: sipush          2832
        //    38: invokedynamic   BootstrapMethod #2, walk:()Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;
        //    43: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType.addStructureWalker:(ILca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //    46: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.CHUNK:Lca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType;
        //    49: sipush          2832
        //    52: invokedynamic   BootstrapMethod #3, walk:()Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;
        //    57: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/MCDataType.addStructureWalker:(ILca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //    60: return         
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
    
    private static void predictChunkStatusBeforeSurface(final MapType level, final Set<String> chunkBlocks) {
        final String status = level.getString("Status", "empty");
        if (V2832.STATUS_IS_OR_AFTER_SURFACE.contains(status)) {
            return;
        }
        chunkBlocks.remove("minecraft:air");
        final boolean chunkNotEmpty = !chunkBlocks.isEmpty();
        chunkBlocks.removeAll(V2832.BLOCKS_BEFORE_FEATURE_STATUS);
        final boolean chunkFeatureStatus = !chunkBlocks.isEmpty();
        String update;
        if (chunkFeatureStatus) {
            update = "liquid_carvers";
        }
        else if (!"noise".equals(status) && !chunkNotEmpty) {
            update = ("biomes".equals(status) ? "structure_references" : status);
        }
        else {
            update = "noise";
        }
        level.setString("Status", update);
    }
    
    private static MapType getEmptyBlockPalette() {
        final MapType airBlockState = Types.NBT.createEmptyMap();
        airBlockState.setString("Name", "minecraft:air");
        final ListType emptyBlockPalette = Types.NBT.createEmptyList();
        emptyBlockPalette.addMap(airBlockState);
        return wrapPalette(emptyBlockPalette);
    }
    
    private static void shiftUpgradeData(final MapType upgradeData, final int shift) {
        if (upgradeData == null) {
            return;
        }
        final MapType indices = upgradeData.getMap("Indices");
        if (indices == null) {
            return;
        }
        RenameHelper.renameKeys(indices, input -> Integer.toString(Integer.parseInt(input) + shift));
    }
    
    private static void updateChunkData(final MapType level, final boolean wantExtendedHeight, final boolean isAlreadyExtended, final boolean onNoiseGenerator, final V2841.SimplePaletteReader bottomSection) {
        level.remove("Biomes");
        if (!wantExtendedHeight) {
            padCarvingMasks(level, 16, 0);
            return;
        }
        if (isAlreadyExtended) {
            padCarvingMasks(level, 24, 0);
            return;
        }
        offsetHeightmaps(level);
        addEmptyListPadding(level, "Lights");
        addEmptyListPadding(level, "LiquidsToBeTicked");
        addEmptyListPadding(level, "PostProcessing");
        addEmptyListPadding(level, "ToBeTicked");
        shiftUpgradeData(level.getMap("UpgradeData"), 4);
        padCarvingMasks(level, 24, 4);
        if (!onNoiseGenerator) {
            return;
        }
        final String status = level.getString("Status");
        if (status == null || "empty".equals(status)) {
            return;
        }
        final MapType blendingData = Types.NBT.createEmptyMap();
        level.setMap("blending_data", blendingData);
        blendingData.setBoolean("old_noise", V2832.STATUS_IS_OR_AFTER_NOISE.contains(status));
        if (bottomSection == null) {
            return;
        }
        final BitSet missingBedrock = new BitSet(256);
        boolean hasBedrock = status.equals("noise");
        for (int z = 0; z <= 15; ++z) {
            for (int x = 0; x <= 15; ++x) {
                final MapType state = bottomSection.getState(x, 0, z);
                final String blockId = V2841.getBlockId(state);
                final boolean isBedrock = state != null && "minecraft:bedrock".equals(blockId);
                final boolean isAir = state != null && "minecraft:air".equals(blockId);
                if (isAir) {
                    missingBedrock.set(z << 4 | x);
                }
                hasBedrock |= isBedrock;
            }
        }
        if (hasBedrock && missingBedrock.cardinality() != missingBedrock.size()) {
            final String targetStatus = "full".equals(status) ? "heightmaps" : status;
            final MapType belowZeroRetrogen = Types.NBT.createEmptyMap();
            level.setMap("below_zero_retrogen", belowZeroRetrogen);
            belowZeroRetrogen.setString("target_status", targetStatus);
            belowZeroRetrogen.setLongs("missing_bedrock", missingBedrock.toLongArray());
            level.setString("Status", "empty");
        }
        level.setBoolean("isLightOn", false);
    }
    
    private static void padCarvingMasks(final MapType level, final int newSize, final int offset) {
        final MapType carvingMasks = level.getMap("CarvingMasks");
        if (carvingMasks == null) {
            level.setMap("CarvingMasks", Types.NBT.createEmptyMap());
            return;
        }
        for (final String key : carvingMasks.keys()) {
            final long[] old = BitSet.valueOf(carvingMasks.getBytes(key)).toLongArray();
            final long[] newVal = new long[64 * newSize];
            System.arraycopy(old, 0, newVal, 64 * offset, old.length);
            carvingMasks.setLongs(key, newVal);
        }
    }
    
    private static void addEmptyListPadding(final MapType level, final String path) {
        final ListType list = level.getListUnchecked(path);
        if (list != null && list.size() == 24) {
            return;
        }
        if (list == null) {
            return;
        }
        for (int i = 0; i < 4; ++i) {
            list.addList(0, Types.NBT.createEmptyList());
            list.addList(Types.NBT.createEmptyList());
        }
    }
    
    private static void offsetHeightmaps(final MapType level) {
        final MapType heightmaps = level.getMap("Heightmaps");
        if (heightmaps == null) {
            return;
        }
        for (final String key : V2832.HEIGHTMAP_TYPES) {
            offsetHeightmap(heightmaps.getLongs(key));
        }
    }
    
    private static void offsetHeightmap(final long[] heightmap) {
        if (heightmap == null) {
            return;
        }
        for (int idx = 0, len = heightmap.length; idx < len; ++idx) {
            final long curr = heightmap[idx];
            long next = 0L;
            for (int objIdx = 0; objIdx + 9 <= 64; objIdx += 9) {
                final long value = curr >> objIdx & 0x1FFL;
                if (value != 0L) {
                    final long offset = Math.min(511L, value + 64L);
                    next |= offset << objIdx;
                }
            }
            heightmap[idx] = next;
        }
    }
    
    private static MapType[] createBiomeSections(final MapType level, final boolean wantExtendedHeight, final int minSection, final MutableBoolean isAlreadyExtended) {
        final MapType[] ret = new MapType[wantExtendedHeight ? 24 : 16];
        final int[] biomes = level.getInts("Biomes");
        if (biomes != null && biomes.length == 1536) {
            isAlreadyExtended.setValue(true);
            for (int sectionIndex = 0; sectionIndex < 24; ++sectionIndex) {
                ret[sectionIndex] = createBiomeSection(biomes, sectionIndex * 64, -1);
            }
        }
        else if (biomes != null && biomes.length == 1024) {
            for (int sectionY = 0; sectionY < 16; ++sectionY) {
                ret[sectionY - minSection] = createBiomeSection(biomes, sectionY * 64, -1);
            }
            if (wantExtendedHeight) {
                final MapType bottomCopy = createBiomeSection(biomes, 0, 15);
                final MapType topCopy = createBiomeSection(biomes, 1008, 15);
                for (int sectionIndex2 = 0; sectionIndex2 < 4; ++sectionIndex2) {
                    ret[sectionIndex2] = bottomCopy.copy();
                }
                for (int sectionIndex2 = 20; sectionIndex2 < 24; ++sectionIndex2) {
                    ret[sectionIndex2] = topCopy.copy();
                }
            }
        }
        else {
            final ListType palette = Types.NBT.createEmptyList();
            palette.addString("minecraft:plains");
            for (int i = 0; i < ret.length; ++i) {
                ret[i] = wrapPalette(palette.copy());
            }
        }
        return ret;
    }
    
    private static MapType createBiomeSection(final int[] biomes, final int offset, final int mask) {
        final Int2IntLinkedOpenHashMap paletteId = new Int2IntLinkedOpenHashMap();
        for (int idx = 0; idx < 64; ++idx) {
            final int biome = biomes[offset + (idx & mask)];
            paletteId.putIfAbsent(biome, paletteId.size());
        }
        final ListType paletteString = Types.NBT.createEmptyList();
        final IntIterator iterator = paletteId.keySet().iterator();
        while (iterator.hasNext()) {
            final int biomeId = iterator.nextInt();
            final String biome2 = (biomeId >= 0 && biomeId < V2832.BIOMES_BY_ID.length) ? V2832.BIOMES_BY_ID[biomeId] : null;
            paletteString.addString((biome2 == null) ? "minecraft:plains" : biome2);
        }
        final int bitsPerObject = ceilLog2(paletteString.size());
        if (bitsPerObject == 0) {
            return wrapPalette(paletteString);
        }
        final int objectsPerValue = 64 / bitsPerObject;
        final long[] packed = new long[(64 + objectsPerValue - 1) / objectsPerValue];
        int shift = 0;
        int idx2 = 0;
        long curr = 0L;
        for (int biome_idx = 0; biome_idx < 64; ++biome_idx) {
            final int biome3 = biomes[offset + (biome_idx & mask)];
            curr |= (long)paletteId.get(biome3) << shift;
            shift += bitsPerObject;
            if (shift + bitsPerObject > 64) {
                packed[idx2++] = curr;
                shift = 0;
                curr = 0L;
            }
        }
        if (shift != 0) {
            packed[idx2] = curr;
        }
        return wrapPalette(paletteString, packed);
    }
    
    private static MapType wrapPalette(final ListType palette) {
        return wrapPalette(palette, null);
    }
    
    private static MapType wrapPalette(final ListType palette, final long[] blockStates) {
        final MapType ret = Types.NBT.createEmptyMap();
        ret.setList("palette", palette);
        if (blockStates != null) {
            ret.setLongs("data", blockStates);
        }
        return ret;
    }
    
    private static MapType wrapPaletteOptimised(final ListType palette, final long[] blockStates) {
        if (palette.size() == 1) {
            return wrapPalette(palette);
        }
        return wrapPalette(palette, blockStates);
    }
    
    public static int ceilLog2(final int value) {
        return (value == 0) ? 0 : (32 - Integer.numberOfLeadingZeros(value - 1));
    }
    
    private static void updateLayers(final ListType layers) {
        if (layers == null) {
            return;
        }
        layers.addMap(0, createEmptyLayer());
    }
    
    private static MapType createEmptyLayer() {
        final MapType ret = Types.NBT.createEmptyMap();
        ret.setInt("height", 64);
        ret.setString("block", "minecraft:air");
        return ret;
    }
    
    private V2832() {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        (BIOMES_BY_ID = new String[256])[0] = "minecraft:ocean";
        V2832.BIOMES_BY_ID[1] = "minecraft:plains";
        V2832.BIOMES_BY_ID[2] = "minecraft:desert";
        V2832.BIOMES_BY_ID[3] = "minecraft:mountains";
        V2832.BIOMES_BY_ID[4] = "minecraft:forest";
        V2832.BIOMES_BY_ID[5] = "minecraft:taiga";
        V2832.BIOMES_BY_ID[6] = "minecraft:swamp";
        V2832.BIOMES_BY_ID[7] = "minecraft:river";
        V2832.BIOMES_BY_ID[8] = "minecraft:nether_wastes";
        V2832.BIOMES_BY_ID[9] = "minecraft:the_end";
        V2832.BIOMES_BY_ID[10] = "minecraft:frozen_ocean";
        V2832.BIOMES_BY_ID[11] = "minecraft:frozen_river";
        V2832.BIOMES_BY_ID[12] = "minecraft:snowy_tundra";
        V2832.BIOMES_BY_ID[13] = "minecraft:snowy_mountains";
        V2832.BIOMES_BY_ID[14] = "minecraft:mushroom_fields";
        V2832.BIOMES_BY_ID[15] = "minecraft:mushroom_field_shore";
        V2832.BIOMES_BY_ID[16] = "minecraft:beach";
        V2832.BIOMES_BY_ID[17] = "minecraft:desert_hills";
        V2832.BIOMES_BY_ID[18] = "minecraft:wooded_hills";
        V2832.BIOMES_BY_ID[19] = "minecraft:taiga_hills";
        V2832.BIOMES_BY_ID[20] = "minecraft:mountain_edge";
        V2832.BIOMES_BY_ID[21] = "minecraft:jungle";
        V2832.BIOMES_BY_ID[22] = "minecraft:jungle_hills";
        V2832.BIOMES_BY_ID[23] = "minecraft:jungle_edge";
        V2832.BIOMES_BY_ID[24] = "minecraft:deep_ocean";
        V2832.BIOMES_BY_ID[25] = "minecraft:stone_shore";
        V2832.BIOMES_BY_ID[26] = "minecraft:snowy_beach";
        V2832.BIOMES_BY_ID[27] = "minecraft:birch_forest";
        V2832.BIOMES_BY_ID[28] = "minecraft:birch_forest_hills";
        V2832.BIOMES_BY_ID[29] = "minecraft:dark_forest";
        V2832.BIOMES_BY_ID[30] = "minecraft:snowy_taiga";
        V2832.BIOMES_BY_ID[31] = "minecraft:snowy_taiga_hills";
        V2832.BIOMES_BY_ID[32] = "minecraft:giant_tree_taiga";
        V2832.BIOMES_BY_ID[33] = "minecraft:giant_tree_taiga_hills";
        V2832.BIOMES_BY_ID[34] = "minecraft:wooded_mountains";
        V2832.BIOMES_BY_ID[35] = "minecraft:savanna";
        V2832.BIOMES_BY_ID[36] = "minecraft:savanna_plateau";
        V2832.BIOMES_BY_ID[37] = "minecraft:badlands";
        V2832.BIOMES_BY_ID[38] = "minecraft:wooded_badlands_plateau";
        V2832.BIOMES_BY_ID[39] = "minecraft:badlands_plateau";
        V2832.BIOMES_BY_ID[40] = "minecraft:small_end_islands";
        V2832.BIOMES_BY_ID[41] = "minecraft:end_midlands";
        V2832.BIOMES_BY_ID[42] = "minecraft:end_highlands";
        V2832.BIOMES_BY_ID[43] = "minecraft:end_barrens";
        V2832.BIOMES_BY_ID[44] = "minecraft:warm_ocean";
        V2832.BIOMES_BY_ID[45] = "minecraft:lukewarm_ocean";
        V2832.BIOMES_BY_ID[46] = "minecraft:cold_ocean";
        V2832.BIOMES_BY_ID[47] = "minecraft:deep_warm_ocean";
        V2832.BIOMES_BY_ID[48] = "minecraft:deep_lukewarm_ocean";
        V2832.BIOMES_BY_ID[49] = "minecraft:deep_cold_ocean";
        V2832.BIOMES_BY_ID[50] = "minecraft:deep_frozen_ocean";
        V2832.BIOMES_BY_ID[127] = "minecraft:the_void";
        V2832.BIOMES_BY_ID[129] = "minecraft:sunflower_plains";
        V2832.BIOMES_BY_ID[130] = "minecraft:desert_lakes";
        V2832.BIOMES_BY_ID[131] = "minecraft:gravelly_mountains";
        V2832.BIOMES_BY_ID[132] = "minecraft:flower_forest";
        V2832.BIOMES_BY_ID[133] = "minecraft:taiga_mountains";
        V2832.BIOMES_BY_ID[134] = "minecraft:swamp_hills";
        V2832.BIOMES_BY_ID[140] = "minecraft:ice_spikes";
        V2832.BIOMES_BY_ID[149] = "minecraft:modified_jungle";
        V2832.BIOMES_BY_ID[151] = "minecraft:modified_jungle_edge";
        V2832.BIOMES_BY_ID[155] = "minecraft:tall_birch_forest";
        V2832.BIOMES_BY_ID[156] = "minecraft:tall_birch_hills";
        V2832.BIOMES_BY_ID[157] = "minecraft:dark_forest_hills";
        V2832.BIOMES_BY_ID[158] = "minecraft:snowy_taiga_mountains";
        V2832.BIOMES_BY_ID[160] = "minecraft:giant_spruce_taiga";
        V2832.BIOMES_BY_ID[161] = "minecraft:giant_spruce_taiga_hills";
        V2832.BIOMES_BY_ID[162] = "minecraft:modified_gravelly_mountains";
        V2832.BIOMES_BY_ID[163] = "minecraft:shattered_savanna";
        V2832.BIOMES_BY_ID[164] = "minecraft:shattered_savanna_plateau";
        V2832.BIOMES_BY_ID[165] = "minecraft:eroded_badlands";
        V2832.BIOMES_BY_ID[166] = "minecraft:modified_wooded_badlands_plateau";
        V2832.BIOMES_BY_ID[167] = "minecraft:modified_badlands_plateau";
        V2832.BIOMES_BY_ID[168] = "minecraft:bamboo_jungle";
        V2832.BIOMES_BY_ID[169] = "minecraft:bamboo_jungle_hills";
        V2832.BIOMES_BY_ID[170] = "minecraft:soul_sand_valley";
        V2832.BIOMES_BY_ID[171] = "minecraft:crimson_forest";
        V2832.BIOMES_BY_ID[172] = "minecraft:warped_forest";
        V2832.BIOMES_BY_ID[173] = "minecraft:basalt_deltas";
        V2832.BIOMES_BY_ID[174] = "minecraft:dripstone_caves";
        V2832.BIOMES_BY_ID[175] = "minecraft:lush_caves";
        V2832.BIOMES_BY_ID[177] = "minecraft:meadow";
        V2832.BIOMES_BY_ID[178] = "minecraft:grove";
        V2832.BIOMES_BY_ID[179] = "minecraft:snowy_slopes";
        V2832.BIOMES_BY_ID[180] = "minecraft:snowcapped_peaks";
        V2832.BIOMES_BY_ID[181] = "minecraft:lofty_peaks";
        V2832.BIOMES_BY_ID[182] = "minecraft:stony_peaks";
        HEIGHTMAP_TYPES = new String[] { "WORLD_SURFACE_WG", "WORLD_SURFACE", "WORLD_SURFACE_IGNORE_SNOW", "OCEAN_FLOOR_WG", "OCEAN_FLOOR", "MOTION_BLOCKING", "MOTION_BLOCKING_NO_LEAVES" };
        STATUS_IS_OR_AFTER_SURFACE = new HashSet<String>(Arrays.asList("surface", "carvers", "liquid_carvers", "features", "light", "spawn", "heightmaps", "full"));
        STATUS_IS_OR_AFTER_NOISE = new HashSet<String>(Arrays.asList("noise", "surface", "carvers", "liquid_carvers", "features", "light", "spawn", "heightmaps", "full"));
        BLOCKS_BEFORE_FEATURE_STATUS = new HashSet<String>(Arrays.asList("minecraft:air", "minecraft:basalt", "minecraft:bedrock", "minecraft:blackstone", "minecraft:calcite", "minecraft:cave_air", "minecraft:coarse_dirt", "minecraft:crimson_nylium", "minecraft:dirt", "minecraft:end_stone", "minecraft:grass_block", "minecraft:gravel", "minecraft:ice", "minecraft:lava", "minecraft:mycelium", "minecraft:nether_wart_block", "minecraft:netherrack", "minecraft:orange_terracotta", "minecraft:packed_ice", "minecraft:podzol", "minecraft:powder_snow", "minecraft:red_sand", "minecraft:red_sandstone", "minecraft:sand", "minecraft:sandstone", "minecraft:snow_block", "minecraft:soul_sand", "minecraft:soul_soil", "minecraft:stone", "minecraft:terracotta", "minecraft:warped_nylium", "minecraft:warped_wart_block", "minecraft:water", "minecraft:white_terracotta"));
    }
}
