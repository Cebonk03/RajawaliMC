package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import org.slf4j.Logger;

public final class V1624 {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int VERSION = 1624;

   public static void register() {
      MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(1624) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            MapType level = data.getMap("Level");
            if (level == null) {
               return null;
            }

            ListType sections = level.getList("Sections", ObjectType.MAP);
            if (sections == null) {
               return null;
            }

            IntOpenHashSet positionsToLook = new IntOpenHashSet();
            int i = 0;

            for (int len = sections.size(); i < len; i++) {
               V1624.TrappedChestSection section = new V1624.TrappedChestSection(sections.getMap(i));
               if (!section.isSkippable()) {
                  for (int index = 0; index < 4096; index++) {
                     if (section.isTrappedChest(section.getBlock(index))) {
                        positionsToLook.add(section.getSectionY() << 12 | index);
                     }
                  }
               }
            }

            i = level.getInt("xPos");
            int chunkZ = level.getInt("zPos");
            ListType tileEntities = level.getList("TileEntities", ObjectType.MAP);
            if (tileEntities != null) {
               int ix = 0;

               for (int len = tileEntities.size(); ix < len; ix++) {
                  MapType tile = tileEntities.getMap(ix);
                  int x = tile.getInt("x");
                  int y = tile.getInt("y");
                  int z = tile.getInt("z");
                  int index = V1496.getIndex(x - (i << 4), y, z - (chunkZ << 4));
                  if (positionsToLook.contains(index)) {
                     String id = tile.getString("id");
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

   public static final class TrappedChestSection extends V1496.Section {
      private IntOpenHashSet chestIds;

      public TrappedChestSection(MapType section) {
         super(section);
      }

      @Override
      protected boolean initSkippable() {
         this.chestIds = new IntOpenHashSet();

         for (int i = 0; i < super.palette.size(); i++) {
            MapType blockState = super.palette.getMap(i);
            String name = blockState.getString("Name");
            if ("minecraft:trapped_chest".equals(name)) {
               this.chestIds.add(i);
            }
         }

         return this.chestIds.isEmpty();
      }

      public boolean isTrappedChest(int id) {
         return this.chestIds.contains(id);
      }
   }
}
