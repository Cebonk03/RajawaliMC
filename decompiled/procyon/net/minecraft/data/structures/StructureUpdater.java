// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.structures;

import net.minecraft.server.packs.PackType;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import ca.spottedleaf.dataconverter.minecraft.MCDataConverter;
import ca.spottedleaf.dataconverter.minecraft.util.Version;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.nbt.CompoundTag;
import org.slf4j.Logger;

public class StructureUpdater implements SnbtToNbt.Filter
{
    private static final Logger LOGGER;
    private static final String PREFIX;
    
    @Override
    public CompoundTag apply(final String structureLocationPath, final CompoundTag tag) {
        return structureLocationPath.startsWith(StructureUpdater.PREFIX) ? update(structureLocationPath, tag) : tag;
    }
    
    public static CompoundTag update(final String structureLocationPath, final CompoundTag tag) {
        final StructureTemplate structureTemplate = new StructureTemplate();
        final int dataVersion = NbtUtils.getDataVersion(tag, 500);
        final int i = 4650;
        if (dataVersion < 4650) {
            StructureUpdater.LOGGER.warn("SNBT Too old, do not forget to update: {} < {}: {}", dataVersion, 4650, structureLocationPath);
        }
        final CompoundTag compoundTag = MCDataConverter.convertTag(MCTypeRegistry.STRUCTURE, tag, dataVersion, Version.getCurrentVersion());
        structureTemplate.load(BuiltInRegistries.BLOCK, compoundTag);
        return structureTemplate.save(new CompoundTag());
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        PREFIX = PackType.SERVER_DATA.getDirectory() + "/minecraft/structure/";
    }
}
