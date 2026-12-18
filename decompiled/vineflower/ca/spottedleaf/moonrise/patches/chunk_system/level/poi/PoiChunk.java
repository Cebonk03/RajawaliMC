package ca.spottedleaf.moonrise.patches.chunk_system.level.poi;

import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.moonrise.common.util.TickThread;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import com.mojang.serialization.DataResult;
import java.util.Optional;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiSection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PoiChunk {
   private static final Logger LOGGER = LoggerFactory.getLogger(PoiChunk.class);
   public final ServerLevel world;
   public final int chunkX;
   public final int chunkZ;
   public final int minSection;
   public final int maxSection;
   private final PoiSection[] sections;
   private boolean isDirty;
   private boolean loaded;

   public PoiChunk(ServerLevel world, int chunkX, int chunkZ, int minSection, int maxSection) {
      this(world, chunkX, chunkZ, minSection, maxSection, new PoiSection[maxSection - minSection + 1]);
   }

   public PoiChunk(ServerLevel world, int chunkX, int chunkZ, int minSection, int maxSection, PoiSection[] sections) {
      this.world = world;
      this.chunkX = chunkX;
      this.chunkZ = chunkZ;
      this.minSection = minSection;
      this.maxSection = maxSection;
      this.sections = sections;
      if (this.sections.length != maxSection - minSection + 1) {
         throw new IllegalStateException("Incorrect length used, expected " + (maxSection - minSection + 1) + ", got " + this.sections.length);
      }
   }

   public void load() {
      TickThread.ensureTickThread(this.world, this.chunkX, this.chunkZ, "Loading in poi chunk off-main");
      if (!this.loaded) {
         this.loaded = true;
         this.world.getChunkSource().getPoiManager().moonrise$loadInPoiChunk(this);
      }
   }

   public boolean isLoaded() {
      return this.loaded;
   }

   public boolean isEmpty() {
      for (PoiSection section : this.sections) {
         if (section != null && !section.moonrise$isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public PoiSection getOrCreateSection(int chunkY) {
      if (chunkY >= this.minSection && chunkY <= this.maxSection) {
         int idx = chunkY - this.minSection;
         PoiSection ret = this.sections[idx];
         if (ret != null) {
            return ret;
         }

         PoiManager poiManager = this.world.getPoiManager();
         long key = CoordinateUtils.getChunkSectionKey(this.chunkX, chunkY, this.chunkZ);
         return this.sections[idx] = new PoiSection(() -> poiManager.setDirty(key));
      } else {
         throw new IllegalArgumentException("chunkY is out of bounds, chunkY: " + chunkY + " outside [" + this.minSection + "," + this.maxSection + "]");
      }
   }

   public PoiSection getSection(int chunkY) {
      return chunkY >= this.minSection && chunkY <= this.maxSection ? this.sections[chunkY - this.minSection] : null;
   }

   public Optional<PoiSection> getSectionForVanilla(int chunkY) {
      if (chunkY >= this.minSection && chunkY <= this.maxSection) {
         PoiSection ret = this.sections[chunkY - this.minSection];
         return ret == null ? Optional.empty() : ret.moonrise$asOptional();
      } else {
         return Optional.empty();
      }
   }

   public boolean isDirty() {
      return this.isDirty;
   }

   public void setDirty(boolean dirty) {
      this.isDirty = dirty;
   }

   public CompoundTag save() {
      RegistryOps<Tag> registryOps = RegistryOps.create(NbtOps.INSTANCE, this.world.registryAccess());
      CompoundTag ret = new CompoundTag();
      CompoundTag sections = new CompoundTag();
      ret.put("Sections", sections);
      ret.putInt("DataVersion", SharedConstants.getCurrentVersion().dataVersion().version());
      ServerLevel world = this.world;
      int chunkX = this.chunkX;
      int chunkZ = this.chunkZ;

      for (int sectionY = this.minSection; sectionY <= this.maxSection; sectionY++) {
         PoiSection section = this.sections[sectionY - this.minSection];
         if (section != null && !section.moonrise$isEmpty()) {
            DataResult<Tag> serializedResult = PoiSection.Packed.CODEC.encodeStart(registryOps, section.pack());
            int finalSectionY = sectionY;
            Tag serialized = serializedResult.resultOrPartial(
                  description -> LOGGER.error(
                     "Failed to serialize poi chunk for world: "
                        + WorldUtil.getWorldName(world)
                        + ", chunk: ("
                        + chunkX
                        + ","
                        + finalSectionY
                        + ","
                        + chunkZ
                        + "); description: "
                        + description
                  )
               )
               .orElse(null);
            if (serialized != null) {
               sections.put(Integer.toString(sectionY), serialized);
            }
         }
      }

      return sections.isEmpty() ? null : ret;
   }

   public static PoiChunk empty(ServerLevel world, int chunkX, int chunkZ) {
      PoiChunk ret = new PoiChunk(world, chunkX, chunkZ, WorldUtil.getMinSection(world), WorldUtil.getMaxSection(world));
      ret.loaded = true;
      return ret;
   }

   public static PoiChunk parse(ServerLevel world, int chunkX, int chunkZ, CompoundTag data) {
      PoiChunk ret = empty(world, chunkX, chunkZ);
      RegistryOps<Tag> registryOps = RegistryOps.create(NbtOps.INSTANCE, world.registryAccess());
      CompoundTag sections = data.getCompoundOrEmpty("Sections");
      if (sections.isEmpty()) {
         return ret;
      }

      PoiManager poiManager = world.getPoiManager();
      boolean readAnything = false;

      for (int sectionY = ret.minSection; sectionY <= ret.maxSection; sectionY++) {
         String key = Integer.toString(sectionY);
         if (sections.contains(key)) {
            CompoundTag section = sections.getCompoundOrEmpty(key);
            DataResult<PoiSection.Packed> deserializeResult = PoiSection.Packed.CODEC.parse(registryOps, section);
            int finalSectionY = sectionY;
            PoiSection.Packed packed = deserializeResult.resultOrPartial(
                  description -> LOGGER.error(
                     "Failed to deserialize poi chunk for world: "
                        + WorldUtil.getWorldName(world)
                        + ", chunk: ("
                        + chunkX
                        + ","
                        + finalSectionY
                        + ","
                        + chunkZ
                        + "); description: "
                        + description
                  )
               )
               .orElse(null);
            long coordinateKey = CoordinateUtils.getChunkSectionKey(chunkX, sectionY, chunkZ);
            PoiSection deserialized = packed == null ? null : packed.unpack(() -> poiManager.setDirty(coordinateKey));
            if (deserialized != null && !deserialized.moonrise$isEmpty()) {
               readAnything = true;
               ret.sections[sectionY - ret.minSection] = deserialized;
            }
         }
      }

      ret.loaded = !readAnything;
      return ret;
   }
}
