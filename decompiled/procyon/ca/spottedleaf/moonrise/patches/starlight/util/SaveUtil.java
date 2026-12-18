// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.starlight.util;

import java.util.AbstractList;
import com.mojang.logging.LogUtils;
import ca.spottedleaf.moonrise.patches.starlight.light.StarLightEngine;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.nbt.ListTag;
import ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelHeightAccessor;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

public final class SaveUtil
{
    private static final Logger LOGGER;
    public static final int STARLIGHT_LIGHT_VERSION = 10;
    public static final String BLOCKLIGHT_STATE_TAG = "starlight.blocklight_state";
    public static final String SKYLIGHT_STATE_TAG = "starlight.skylight_state";
    public static final String STARLIGHT_VERSION_TAG = "starlight.light_version";
    
    public static int getLightVersion() {
        return 10;
    }
    
    public static void saveLightHook(final Level world, final ChunkAccess chunk, final CompoundTag nbt) {
        try {
            saveLightHookReal(world, chunk, nbt);
        }
        catch (final Throwable ex) {
            SaveUtil.LOGGER.warn("Failed to inject light data into save data for chunk " + String.valueOf(chunk.getPos()) + ", chunk light will be recalculated on its next load", ex);
        }
    }
    
    private static void saveLightHookReal(final Level world, final ChunkAccess chunk, final CompoundTag tag) {
        if (tag == null) {
            return;
        }
        final int minSection = WorldUtil.getMinLightSection(world);
        final int maxSection = WorldUtil.getMaxLightSection(world);
        final SWMRNibbleArray[] blockNibbles = chunk.starlight$getBlockNibbles();
        final SWMRNibbleArray[] skyNibbles = chunk.starlight$getSkyNibbles();
        final boolean lit = chunk.isLightCorrect() || !(world instanceof ServerLevel);
        if (lit) {
            tag.putBoolean("isLightOn", false);
        }
        final ChunkStatus status = tag.read("Status", ChunkStatus.CODEC).orElse(ChunkStatus.EMPTY);
        final CompoundTag[] sections = new CompoundTag[maxSection - minSection + 1];
        final ListTag sectionsStored = tag.getListOrEmpty("sections");
        for (int i = 0; i < sectionsStored.size(); ++i) {
            final CompoundTag sectionStored = sectionsStored.getCompound(i).orElse(null);
            if (sectionStored != null) {
                final int k = sectionStored.getByteOr("Y", (byte)0);
                sectionStored.remove("BlockLight");
                sectionStored.remove("SkyLight");
                if (!sectionStored.isEmpty()) {
                    sections[k - minSection] = sectionStored;
                }
            }
        }
        if (lit && status.isOrAfter(ChunkStatus.LIGHT)) {
            for (int i = minSection; i <= maxSection; ++i) {
                final SWMRNibbleArray.SaveState blockNibble = blockNibbles[i - minSection].getSaveState();
                final SWMRNibbleArray.SaveState skyNibble = skyNibbles[i - minSection].getSaveState();
                if (blockNibble != null || skyNibble != null) {
                    CompoundTag section = sections[i - minSection];
                    if (section == null) {
                        section = new CompoundTag();
                        section.putByte("Y", (byte)i);
                        sections[i - minSection] = section;
                    }
                    if (blockNibble != null) {
                        if (blockNibble.data != null) {
                            section.putByteArray("BlockLight", blockNibble.data);
                        }
                        section.putInt("starlight.blocklight_state", blockNibble.state);
                    }
                    if (skyNibble != null) {
                        if (skyNibble.data != null) {
                            section.putByteArray("SkyLight", skyNibble.data);
                        }
                        section.putInt("starlight.skylight_state", skyNibble.state);
                    }
                }
            }
        }
        sectionsStored.clear();
        final CompoundTag[] array = sections;
        for (int length = array.length, j = 0; j < length; ++j) {
            final CompoundTag section = array[j];
            if (section != null) {
                ((AbstractList<CompoundTag>)sectionsStored).add(section);
            }
        }
        tag.put("sections", sectionsStored);
        if (lit) {
            tag.putInt("starlight.light_version", 10);
        }
    }
    
    public static void loadLightHook(final Level world, final ChunkPos pos, final CompoundTag tag, final ChunkAccess into) {
        try {
            loadLightHookReal(world, pos, tag, into);
        }
        catch (final Throwable ex) {
            SaveUtil.LOGGER.warn("Failed to load light for chunk " + String.valueOf(pos) + ", light will be recalculated", ex);
        }
    }
    
    private static void loadLightHookReal(final Level world, final ChunkPos pos, final CompoundTag tag, final ChunkAccess into) {
        if (into == null) {
            return;
        }
        final int minSection = WorldUtil.getMinLightSection(world);
        final int maxSection = WorldUtil.getMaxLightSection(world);
        into.setLightCorrect(false);
        final SWMRNibbleArray[] blockNibbles = StarLightEngine.getFilledEmptyLight(world);
        final SWMRNibbleArray[] skyNibbles = StarLightEngine.getFilledEmptyLight(world);
        final boolean lit = tag.get("isLightOn") != null && tag.getIntOr("starlight.light_version", -1) == 10;
        final boolean canReadSky = world.dimensionType().hasSkyLight();
        final ChunkStatus status = tag.read("Status", ChunkStatus.CODEC).orElse(ChunkStatus.EMPTY);
        if (lit && status.isOrAfter(ChunkStatus.LIGHT)) {
            final ListTag sections = tag.getListOrEmpty("sections");
            for (int i = 0; i < sections.size(); ++i) {
                final CompoundTag sectionData = sections.getCompound(i).orElse(null);
                if (sectionData != null) {
                    final int y = sectionData.getByteOr("Y", (byte)0);
                    final byte[] blockLight = sectionData.getByteArray("BlockLight").orElse(null);
                    if (blockLight != null) {
                        blockNibbles[y - minSection] = new SWMRNibbleArray(blockLight.clone(), sectionData.getIntOr("starlight.blocklight_state", 0));
                    }
                    else {
                        blockNibbles[y - minSection] = new SWMRNibbleArray(null, sectionData.getIntOr("starlight.blocklight_state", 0));
                    }
                    if (canReadSky) {
                        final byte[] skyLight = sectionData.getByteArray("SkyLight").orElse(null);
                        if (skyLight != null) {
                            skyNibbles[y - minSection] = new SWMRNibbleArray(skyLight.clone(), sectionData.getIntOr("starlight.skylight_state", 0));
                        }
                        else {
                            skyNibbles[y - minSection] = new SWMRNibbleArray(null, sectionData.getIntOr("starlight.skylight_state", 0));
                        }
                    }
                }
            }
        }
        into.starlight$setBlockNibbles(blockNibbles);
        into.starlight$setSkyNibbles(skyNibbles);
        into.setLightCorrect(lit);
    }
    
    private SaveUtil() {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
