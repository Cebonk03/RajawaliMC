// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import com.mojang.logging.LogUtils;
import ca.spottedleaf.dataconverter.types.ListType;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import org.slf4j.Logger;

public final class V1624
{
    private static final Logger LOGGER;
    private static final int VERSION = 1624;
    
    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(1624) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType level = data.getMap("Level");
                if (level == null) {
                    return null;
                }
                final ListType sections = level.getList("Sections", ObjectType.MAP);
                if (sections == null) {
                    return null;
                }
                final IntOpenHashSet positionsToLook = new IntOpenHashSet();
                for (int i = 0, len = sections.size(); i < len; ++i) {
                    final TrappedChestSection section = new TrappedChestSection(sections.getMap(i));
                    if (!section.isSkippable()) {
                        for (int index = 0; index < 4096; ++index) {
                            if (section.isTrappedChest(section.getBlock(index))) {
                                positionsToLook.add(section.getSectionY() << 12 | index);
                            }
                        }
                    }
                }
                final int chunkX = level.getInt("xPos");
                final int chunkZ = level.getInt("zPos");
                final ListType tileEntities = level.getList("TileEntities", ObjectType.MAP);
                if (tileEntities != null) {
                    for (int j = 0, len2 = tileEntities.size(); j < len2; ++j) {
                        final MapType tile = tileEntities.getMap(j);
                        final int x = tile.getInt("x");
                        final int y = tile.getInt("y");
                        final int z = tile.getInt("z");
                        final int index2 = V1496.getIndex(x - (chunkX << 4), y, z - (chunkZ << 4));
                        if (positionsToLook.contains(index2)) {
                            final String id = tile.getString("id");
                            if (!"minecraft:chest".equals(id)) {
                                V1624.LOGGER.warn("Block Entity ({},{},{}) was expected to be a chest (V1624)", x, y, z);
                            }
                            tile.setString("id", "minecraft:trapped_chest");
                        }
                    }
                }
                return null;
            }
        });
    }
    
    private V1624() {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public static final class TrappedChestSection extends V1496.Section
    {
        private IntOpenHashSet chestIds;
        
        public TrappedChestSection(final MapType section) {
            super(section);
        }
        
        @Override
        protected boolean initSkippable() {
            this.chestIds = new IntOpenHashSet();
            for (int i = 0; i < super.palette.size(); ++i) {
                final MapType blockState = super.palette.getMap(i);
                final String name = blockState.getString("Name");
                if ("minecraft:trapped_chest".equals(name)) {
                    this.chestIds.add(i);
                }
            }
            return this.chestIds.isEmpty();
        }
        
        public boolean isTrappedChest(final int id) {
            return this.chestIds.contains(id);
        }
    }
}
