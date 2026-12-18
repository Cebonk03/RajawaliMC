package io.papermc.paper.configuration.transformation.world;

import io.papermc.paper.configuration.WorldConfiguration;
import io.papermc.paper.configuration.transformation.Transformations;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import org.bukkit.Material;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;
import org.spongepowered.configurate.transformation.TransformAction;
import org.spongepowered.configurate.transformation.ConfigurationTransformation.Builder;
import org.spongepowered.configurate.transformation.ConfigurationTransformation.Versioned;

public final class LegacyPaperWorldConfig {
   private LegacyPaperWorldConfig() {
   }

   public static ConfigurationTransformation transformation() {
      return ConfigurationTransformation.chain(versioned(), notVersioned());
   }

   private static Versioned versioned() {
      return ConfigurationTransformation.versionedBuilder()
         .versionKey("config-version")
         .addVersion(
            13,
            ConfigurationTransformation.builder()
               .addAction(NodePath.path("enable-old-tnt-cannon-behaviors"), TransformAction.rename("prevent-tnt-from-moving-in-water"))
               .build()
         )
         .addVersion(16, ConfigurationTransformation.builder().addAction(NodePath.path("use-chunk-inhabited-timer"), (path, value) -> {
            if (!value.getBoolean(true)) {
               value.raw(0);
            } else {
               value.raw(-1);
            }

            Object[] newPath = path.array();
            newPath[newPath.length - 1] = "fixed-chunk-inhabited-time";
            return newPath;
         }).build())
         .addVersion(18, ConfigurationTransformation.builder().addAction(NodePath.path("nether-ceiling-void-damage"), (path, value) -> {
            if (value.getBoolean(false)) {
               value.raw(128);
            } else {
               value.raw(0);
            }

            Object[] newPath = path.array();
            newPath[newPath.length - 1] = "nether-ceiling-void-damage-height";
            return newPath;
         }).build())
         .addVersion(19, ConfigurationTransformation.builder().addAction(NodePath.path("anti-xray", "hidden-blocks"), (path, value) -> {
            List<String> hiddenBlocks = value.getList(String.class);
            if (hiddenBlocks != null) {
               hiddenBlocks.remove("lit_redstone_ore");
            }

            return null;
         }).addAction(NodePath.path("anti-xray", "replacement-blocks"), (path, value) -> {
            List<String> replacementBlocks = value.getList(String.class);
            if (replacementBlocks != null) {
               int index = replacementBlocks.indexOf("planks");
               if (index != -1) {
                  replacementBlocks.set(index, "oak_planks");
               }
            }

            value.raw(replacementBlocks);
            return null;
         }).build())
         .addVersion(
            20,
            ConfigurationTransformation.builder()
               .addAction(NodePath.path("baby-zombie-movement-speed"), TransformAction.rename("baby-zombie-movement-modifier"))
               .build()
         )
         .addVersion(22, ConfigurationTransformation.builder().addAction(NodePath.path("per-player-mob-spawns"), (path, value) -> {
            value.raw(true);
            return null;
         }).build())
         .addVersion(
            24,
            ConfigurationTransformation.builder()
               .addAction(NodePath.path("spawn-limits", "monsters"), TransformAction.rename("monster"))
               .addAction(NodePath.path("spawn-limits", "animals"), TransformAction.rename("creature"))
               .addAction(NodePath.path("spawn-limits", "water-animals"), TransformAction.rename("water_creature"))
               .addAction(NodePath.path("spawn-limits", "water-ambient"), TransformAction.rename("water_ambient"))
               .build(),
            ConfigurationTransformation.builder().addAction(NodePath.path("despawn-ranges"), (path, value) -> {
               int softDistance = value.node("soft").getInt(32);
               int hardDistance = value.node("hard").getInt(128);
               value.node("soft").raw(null);
               value.node("hard").raw(null);

               for (MobCategory category : MobCategory.values()) {
                  if (softDistance != 32) {
                     value.node(category.getName(), "soft").raw(softDistance);
                  }

                  if (hardDistance != 128) {
                     value.node(category.getName(), "hard").raw(hardDistance);
                  }
               }

               return null;
            }).build()
         )
         .addVersion(
            26,
            ConfigurationTransformation.builder()
               .addAction(
                  NodePath.path("alt-item-despawn-rate", "items", ConfigurationTransformation.WILDCARD_OBJECT),
                  (path, value) -> {
                     String itemName = path.get(path.size() - 1).toString();
                     Optional<Holder.Reference<Item>> item = BuiltInRegistries.ITEM
                        .get(ResourceKey.create(Registries.ITEM, Identifier.parse(itemName.toLowerCase(Locale.ROOT))));
                     if (item.isEmpty()) {
                        itemName = Material.valueOf(itemName).getKey().getKey();
                     }

                     Object[] newPath = path.array();
                     newPath[newPath.length - 1] = itemName;
                     return newPath;
                  }
               )
               .build()
         )
         .addVersion(
            27,
            ConfigurationTransformation.builder()
               .addAction(
                  NodePath.path("use-faster-eigencraft-redstone"),
                  (path, value) -> {
                     WorldConfiguration.Misc.RedstoneImplementation redstoneImplementation = value.getBoolean(false)
                        ? WorldConfiguration.Misc.RedstoneImplementation.EIGENCRAFT
                        : WorldConfiguration.Misc.RedstoneImplementation.VANILLA;
                     value.set(redstoneImplementation);
                     Object[] newPath = path.array();
                     newPath[newPath.length - 1] = "redstone-implementation";
                     return newPath;
                  }
               )
               .build()
         )
         .build();
   }

   private static ConfigurationTransformation notVersioned() {
      return ConfigurationTransformation.builder()
         .addAction(NodePath.path("treasure-maps-return-already-discovered"), (path, value) -> {
            boolean prevValue = value.getBoolean(false);
            value.node("villager-trade").set(prevValue);
            value.node("loot-tables").set(prevValue);
            return path.with(path.size() - 1, "treasure-maps-find-already-discovered").array();
         })
         .addAction(
            NodePath.path("alt-item-despawn-rate", "items"),
            (path, value) -> {
               if (value.isMap()) {
                  Map<String, Integer> rebuild = new HashMap<>();
                  value.childrenMap()
                     .forEach(
                        (key, node) -> {
                           String itemName = key.toString();
                           Optional<Holder.Reference<Item>> itemHolder = BuiltInRegistries.ITEM
                              .get(ResourceKey.create(Registries.ITEM, Identifier.parse(itemName.toLowerCase(Locale.ROOT))));
                           String item;
                           if (itemHolder.isEmpty()) {
                              Material bukkitMat = Material.matchMaterial(itemName);
                              item = bukkitMat != null ? bukkitMat.getKey().getKey() : null;
                           } else {
                              item = itemHolder.get().unwrapKey().orElseThrow().identifier().getPath();
                           }

                           if (item != null) {
                              rebuild.put(item, node.getInt());
                           }
                        }
                     );
                  value.set(rebuild);
               }

               return null;
            }
         )
         .build();
   }

   public static ConfigurationTransformation toNewFormat() {
      return ConfigurationTransformation.chain(
         ConfigurationTransformation.versionedBuilder().versionKey("config-version").addVersion(28, newFormatTransformation()).build(),
         ConfigurationTransformation.builder().addAction(NodePath.path("config-version"), TransformAction.rename("_version")).build()
      );
   }

   private static ConfigurationTransformation newFormatTransformation() {
      Builder builder = ConfigurationTransformation.builder().addAction(NodePath.path("verbose"), TransformAction.remove());
      Transformations.moveFromRoot(builder, "anti-xray", "anticheat");
      Transformations.moveFromRootAndRename(builder, "armor-stands-do-collision-entity-lookups", "do-collision-entity-lookups", "entities", "armor-stands");
      Transformations.moveFromRootAndRename(builder, "armor-stands-tick", "tick", "entities", "armor-stands");
      Transformations.moveFromRoot(builder, "auto-save-interval", "chunks");
      Transformations.moveFromRoot(builder, "delay-chunk-unloads-by", "chunks");
      Transformations.moveFromRoot(builder, "entity-per-chunk-save-limit", "chunks");
      Transformations.moveFromRoot(builder, "fixed-chunk-inhabited-time", "chunks");
      Transformations.moveFromRoot(builder, "max-auto-save-chunks-per-tick", "chunks");
      Transformations.moveFromRoot(builder, "prevent-moving-into-unloaded-chunks", "chunks");
      Transformations.moveFromRoot(builder, "entities-target-with-follow-range", "entities");
      Transformations.moveFromRoot(builder, "mob-effects", "entities");
      Transformations.moveFromRoot(builder, "filter-nbt-data-from-spawn-eggs-and-related", "entities", "spawning");
      moveFromGameMechanics(builder, "disable-mob-spawner-spawn-egg-transformation", "entities", "spawning");
      Transformations.moveFromRoot(builder, "per-player-mob-spawns", "entities", "spawning");
      moveFromGameMechanics(builder, "scan-for-legacy-ender-dragon", "entities", "spawning");
      Transformations.moveFromRoot(builder, "spawn-limits", "entities", "spawning");
      Transformations.moveFromRoot(builder, "despawn-ranges", "entities", "spawning");
      Transformations.moveFromRoot(builder, "wateranimal-spawn-height", "entities", "spawning");
      builder.addAction(NodePath.path("slime-spawn-height", "swamp-biome"), TransformAction.rename("surface-biome"));
      Transformations.moveFromRoot(builder, "slime-spawn-height", "entities", "spawning");
      Transformations.moveFromRoot(builder, "wandering-trader", "entities", "spawning");
      Transformations.moveFromRoot(builder, "all-chunks-are-slime-chunks", "entities", "spawning");
      Transformations.moveFromRoot(builder, "skeleton-horse-thunder-spawn-chance", "entities", "spawning");
      Transformations.moveFromRoot(builder, "iron-golems-can-spawn-in-air", "entities", "spawning");
      Transformations.moveFromRoot(builder, "alt-item-despawn-rate", "entities", "spawning");
      Transformations.moveFromRoot(builder, "count-all-mobs-for-spawning", "entities", "spawning");
      Transformations.moveFromRoot(builder, "creative-arrow-despawn-rate", "entities", "spawning");
      Transformations.moveFromRoot(builder, "non-player-arrow-despawn-rate", "entities", "spawning");
      Transformations.moveFromRoot(builder, "monster-spawn-max-light-level", "entities", "spawning");
      Transformations.moveFromRootAndRename(
         builder, "duplicate-uuid-saferegen-delete-range", "safe-regen-delete-range", "entities", "spawning", "duplicate-uuid"
      );
      Transformations.moveFromRoot(builder, "baby-zombie-movement-modifier", "entities", "behavior");
      Transformations.moveFromRoot(builder, "disable-creeper-lingering-effect", "entities", "behavior");
      Transformations.moveFromRoot(builder, "door-breaking-difficulty", "entities", "behavior");
      moveFromGameMechanics(builder, "disable-chest-cat-detection", "entities", "behavior");
      moveFromGameMechanics(builder, "disable-player-crits", "entities", "behavior");
      Transformations.moveFromRoot(builder, "experience-merge-max-value", "entities", "behavior");
      Transformations.moveFromRoot(builder, "mobs-can-always-pick-up-loot", "entities", "behavior");
      moveFromGameMechanics(builder, "nerf-pigmen-from-nether-portals", "entities", "behavior");
      Transformations.moveFromRoot(builder, "parrots-are-unaffected-by-player-movement", "entities", "behavior");
      Transformations.moveFromRoot(builder, "phantoms-do-not-spawn-on-creative-players", "entities", "behavior");
      Transformations.moveFromRoot(builder, "phantoms-only-attack-insomniacs", "entities", "behavior");
      Transformations.moveFromRoot(builder, "piglins-guard-chests", "entities", "behavior");
      Transformations.moveFromRoot(builder, "spawner-nerfed-mobs-should-jump", "entities", "behavior");
      Transformations.moveFromRoot(builder, "zombie-villager-infection-chance", "entities", "behavior");
      Transformations.moveFromRoot(builder, "zombies-target-turtle-eggs", "entities", "behavior");
      Transformations.moveFromRoot(builder, "ender-dragons-death-always-places-dragon-egg", "entities", "behavior");
      moveFromGameMechanicsAndRename(builder, "disable-pillager-patrols", "disable", "game-mechanics", "pillager-patrols");
      moveFromGameMechanics(builder, "pillager-patrols", "entities", "behavior");
      Transformations.moveFromRoot(builder, "should-remove-dragon", "entities", "behavior");
      Transformations.moveFromRootAndRename(builder, "map-item-frame-cursor-limit", "item-frame-cursor-limit", "maps");
      Transformations.moveFromRootAndRename(builder, "map-item-frame-cursor-update-interval", "item-frame-cursor-update-interval", "maps");
      Transformations.moveFromRootAndRename(builder, "mob-spawner-tick-rate", "mob-spawner", "tick-rates");
      Transformations.moveFromRootAndRename(builder, "container-update-tick-rate", "container-update", "tick-rates");
      Transformations.moveFromRootAndRename(builder, "grass-spread-tick-rate", "grass-spread", "tick-rates");
      Transformations.moveFromRoot(builder, "allow-non-player-entities-on-scoreboards", "scoreboards");
      Transformations.moveFromRoot(builder, "use-vanilla-world-scoreboard-name-coloring", "scoreboards");
      Transformations.moveFromRoot(builder, "disable-thunder", "environment");
      Transformations.moveFromRoot(builder, "disable-ice-and-snow", "environment");
      Transformations.moveFromRoot(builder, "optimize-explosions", "environment");
      Transformations.moveFromRoot(builder, "disable-explosion-knockback", "environment");
      Transformations.moveFromRoot(builder, "frosted-ice", "environment");
      Transformations.moveFromRoot(builder, "disable-teleportation-suffocation-check", "environment");
      Transformations.moveFromRoot(builder, "portal-create-radius", "environment");
      Transformations.moveFromRoot(builder, "portal-search-radius", "environment");
      Transformations.moveFromRoot(builder, "portal-search-vanilla-dimension-scaling", "environment");
      Transformations.moveFromRootAndRename(builder, "enable-treasure-maps", "enabled", "environment", "treasure-maps");
      Transformations.moveFromRootAndRename(builder, "treasure-maps-find-already-discovered", "find-already-discovered", "environment", "treasure-maps");
      Transformations.moveFromRoot(builder, "water-over-lava-flow-speed", "environment");
      Transformations.moveFromRoot(builder, "nether-ceiling-void-damage-height", "environment");
      Transformations.moveFromRoot(builder, "keep-spawn-loaded", "spawn");
      Transformations.moveFromRoot(builder, "keep-spawn-loaded-range", "spawn");
      Transformations.moveFromRoot(builder, "allow-using-signs-inside-spawn-protection", "spawn");
      Transformations.moveFromRoot(builder, "max-entity-collisions", "collisions");
      Transformations.moveFromRoot(builder, "allow-vehicle-collisions", "collisions");
      Transformations.moveFromRoot(builder, "fix-climbing-bypassing-cramming-rule", "collisions");
      Transformations.moveFromRoot(builder, "only-players-collide", "collisions");
      Transformations.moveFromRoot(builder, "allow-player-cramming-damage", "collisions");
      Transformations.moveFromRoot(builder, "falling-block-height-nerf", "fixes");
      Transformations.moveFromRoot(builder, "fix-items-merging-through-walls", "fixes");
      Transformations.moveFromRoot(builder, "prevent-tnt-from-moving-in-water", "fixes");
      Transformations.moveFromRoot(builder, "remove-corrupt-tile-entities", "fixes");
      Transformations.moveFromRoot(builder, "split-overstacked-loot", "fixes");
      Transformations.moveFromRoot(builder, "tnt-entity-height-nerf", "fixes");
      Transformations.moveFromRoot(builder, "fix-wither-targeting-bug", "fixes");
      moveFromGameMechanics(builder, "disable-unloaded-chunk-enderpearl-exploit", "fixes");
      moveFromGameMechanics(builder, "fix-curing-zombie-villager-discount-exploit", "fixes");
      builder.addAction(NodePath.path("fishing-time-range", "MaximumTicks"), TransformAction.rename("maximum"));
      builder.addAction(NodePath.path("fishing-time-range", "MinimumTicks"), TransformAction.rename("minimum"));
      builder.addAction(NodePath.path("generator-settings", "flat-bedrock"), (path, value) -> new Object[]{"environment", "generate-flat-bedrock"});
      builder.addAction(NodePath.path("generator-settings"), TransformAction.remove());
      builder.addAction(NodePath.path("game-mechanics", ConfigurationTransformation.WILDCARD_OBJECT), (path, value) -> new Object[]{"misc", path.array()[1]});
      builder.addAction(NodePath.path("game-mechanics"), TransformAction.remove());
      builder.addAction(NodePath.path("feature-seeds", ConfigurationTransformation.WILDCARD_OBJECT), (path, value) -> {
         String key = path.array()[path.size() - 1].toString();
         return !"generate-random-seeds-for-all".equals(key) ? new Object[]{"feature-seeds", "features", key} : null;
      });
      builder.addAction(NodePath.path("duplicate-uuid-resolver"), (path, value) -> {
         WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode duplicateUUIDMode = switch ((String)value.require(String.class)) {
            case "regen", "regenerate", "saferegen", "saferegenerate" -> WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.SAFE_REGEN;
            case "remove", "delete" -> WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.DELETE;
            case "silent", "nothing" -> WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.NOTHING;
            default -> WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.WARN;
         };
         value.set(duplicateUUIDMode);
         return new Object[]{"entities", "spawning", "duplicate-uuid", "mode"};
      });
      builder.addAction(NodePath.path("redstone-implementation"), (path, value) -> {
         if ("alternate-current".equalsIgnoreCase(value.require(String.class))) {
            value.set("alternate_current");
         }

         return new Object[]{"misc", "redstone-implementation"};
      });
      moveToMisc(builder, "light-queue-size");
      moveToMisc(builder, "update-pathfinding-on-block-update");
      moveToMisc(builder, "show-sign-click-command-failure-msgs-to-player");
      moveToMisc(builder, "max-leash-distance");
      return builder.build();
   }

   private static void moveToMisc(Builder builder, String... key) {
      Transformations.moveFromRootAndRename(builder, NodePath.path(key), key[key.length - 1], "misc");
   }

   private static void moveFromGameMechanics(Builder builder, String key, String... parents) {
      moveFromGameMechanicsAndRename(builder, key, key, parents);
   }

   private static void moveFromGameMechanicsAndRename(Builder builder, String oldKey, String newKey, String... parents) {
      Transformations.moveFromRootAndRename(builder, NodePath.path("game-mechanics", oldKey), newKey, parents);
   }
}
