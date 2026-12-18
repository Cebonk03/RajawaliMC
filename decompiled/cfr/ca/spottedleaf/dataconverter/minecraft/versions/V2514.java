/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.Types;
import com.google.common.collect.Sets;
import java.util.Set;
import java.util.UUID;

public final class V2514 {
    private static final int VERSION = 2514;
    private static final Set<String> ABSTRACT_HORSES = Sets.newHashSet();
    private static final Set<String> TAMEABLE_ANIMALS = Sets.newHashSet();
    private static final Set<String> ANIMALS = Sets.newHashSet();
    private static final Set<String> MOBS = Sets.newHashSet();
    private static final Set<String> LIVING_ENTITIES = Sets.newHashSet();
    private static final Set<String> PROJECTILES = Sets.newHashSet();
    private static transient /* synthetic */ String gIUEUKjdJB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    static int[] createUUIDArray(long most, long least) {
        return new int[]{(int)(most >>> 32), (int)most, (int)(least >>> 32), (int)least};
    }

    static int[] createUUIDFromString(MapType data, String path) {
        if (data == null) {
            return null;
        }
        String uuidString = data.getString(path);
        if (uuidString == null) {
            return null;
        }
        try {
            UUID uuid = UUID.fromString(uuidString);
            return V2514.createUUIDArray(uuid.getMostSignificantBits(), uuid.getLeastSignificantBits());
        }
        catch (IllegalArgumentException ignore) {
            return null;
        }
    }

    static int[] createUUIDFromLongs(MapType data, String most, String least) {
        if (data == null) {
            return null;
        }
        long mostBits = data.getLong(most);
        long leastBits = data.getLong(least);
        return (int[])(mostBits != 0L || leastBits != 0L ? V2514.createUUIDArray(mostBits, leastBits) : null);
    }

    static void replaceUUIDString(MapType data, String oldPath, String newPath) {
        int[] newUUID = V2514.createUUIDFromString(data, oldPath);
        if (newUUID != null) {
            data.remove(oldPath);
            data.setInts(newPath, newUUID);
        }
    }

    static void replaceUUIDMLTag(MapType data, String oldPath, String newPath) {
        int[] uuid = V2514.createUUIDFromLongs(data.getMap(oldPath), "M", "L");
        if (uuid != null) {
            data.remove(oldPath);
            data.setInts(newPath, uuid);
        }
    }

    static void replaceUUIDLeastMost(MapType data, String prefix, String newPath) {
        String leastPath;
        String mostPath = prefix.concat("Most");
        int[] uuid = V2514.createUUIDFromLongs(data, mostPath, leastPath = prefix.concat("Least"));
        if (uuid != null) {
            data.remove(mostPath);
            data.remove(leastPath);
            data.setInts(newPath, uuid);
        }
    }

    private static void updatePiglin(MapType data) {
        MapType brain = data.getMap("Brain");
        if (brain == null) {
            return;
        }
        MapType memories = brain.getMap("memories");
        if (memories == null) {
            return;
        }
        MapType angryAt = memories.getMap("minecraft:angry_at");
        V2514.replaceUUIDString(angryAt, "value", "value");
    }

    private static void updateEvokerFangs(MapType data) {
        V2514.replaceUUIDLeastMost(data, "OwnerUUID", "Owner");
    }

    private static void updateZombieVillager(MapType data) {
        V2514.replaceUUIDLeastMost(data, "ConversionPlayer", "ConversionPlayer");
    }

    private static void updateAreaEffectCloud(MapType data) {
        V2514.replaceUUIDLeastMost(data, "OwnerUUID", "Owner");
    }

    private static void updateShulkerBullet(MapType data) {
        V2514.replaceUUIDMLTag(data, "Owner", "Owner");
        V2514.replaceUUIDMLTag(data, "Target", "Target");
    }

    private static void updateItem(MapType data) {
        V2514.replaceUUIDMLTag(data, "Owner", "Owner");
        V2514.replaceUUIDMLTag(data, "Thrower", "Thrower");
    }

    private static void updateFox(MapType data) {
        ListType trustedUUIDS = data.getList("TrustedUUIDs", ObjectType.MAP);
        if (trustedUUIDS == null) {
            return;
        }
        ListType newUUIDs = Types.NBT.createEmptyList();
        data.remove("TrustedUUIDs");
        data.setList("Trusted", newUUIDs);
        int len = trustedUUIDS.size();
        for (int i = 0; i < len; ++i) {
            MapType uuid = trustedUUIDS.getMap(i);
            int[] newUUID = V2514.createUUIDFromLongs(uuid, "M", "L");
            if (newUUID == null) continue;
            newUUIDs.addIntArray(newUUID);
        }
    }

    private static void updateHurtBy(MapType data) {
        V2514.replaceUUIDString(data, "HurtBy", "HurtBy");
    }

    private static void updateAnimalOwner(MapType data) {
        V2514.updateAnimal(data);
        V2514.replaceUUIDString(data, "OwnerUUID", "Owner");
    }

    private static void updateAnimal(MapType data) {
        V2514.updateMob(data);
        V2514.replaceUUIDLeastMost(data, "LoveCause", "LoveCause");
    }

    private static void updateMob(MapType data) {
        V2514.updateLivingEntity(data);
        MapType leash = data.getMap("Leash");
        if (leash == null) {
            return;
        }
        V2514.replaceUUIDLeastMost(leash, "UUID", "UUID");
    }

    private static void updateLivingEntity(MapType data) {
        ListType attributes = data.getList("Attributes", ObjectType.MAP);
        if (attributes == null) {
            return;
        }
        int len = attributes.size();
        for (int i = 0; i < len; ++i) {
            MapType attribute = attributes.getMap(i);
            ListType modifiers = attribute.getList("Modifiers", ObjectType.MAP);
            if (modifiers == null) continue;
            for (int k = 0; k < modifiers.size(); ++k) {
                V2514.replaceUUIDLeastMost(modifiers.getMap(k), "UUID", "UUID");
            }
        }
    }

    private static void updateProjectile(MapType data) {
        Object ownerUUID = data.getGeneric("OwnerUUID");
        if (ownerUUID != null) {
            data.remove("OwnerUUID");
            data.setGeneric("Owner", ownerUUID);
        }
    }

    private static void updateEntityUUID(MapType data) {
        V2514.replaceUUIDLeastMost(data, "UUID", "UUID");
    }

    public static void register() {
        MCTypeRegistry.ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String GKPvzpqdjq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateEntityUUID(data);
                return null;
            }
        });
        DataConverter<MapType, MapType> animalOwnerConverter = new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String tJAotbabJK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateAnimalOwner(data);
                return null;
            }
        };
        DataConverter<MapType, MapType> animalConverter = new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String GCaZKDOgCD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateAnimal(data);
                return null;
            }
        };
        DataConverter<MapType, MapType> mobConverter = new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String OKuBVCCpQc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateMob(data);
                return null;
            }
        };
        DataConverter<MapType, MapType> livingEntityConverter = new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String JFBViHkPan = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateLivingEntity(data);
                return null;
            }
        };
        DataConverter<MapType, MapType> projectileConverter = new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String FlEyTAUXnW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateProjectile(data);
                return null;
            }
        };
        for (String id : ABSTRACT_HORSES) {
            MCTypeRegistry.ENTITY.addConverterForId(id, animalOwnerConverter);
        }
        for (String id : TAMEABLE_ANIMALS) {
            MCTypeRegistry.ENTITY.addConverterForId(id, animalOwnerConverter);
        }
        for (String id : ANIMALS) {
            MCTypeRegistry.ENTITY.addConverterForId(id, animalConverter);
        }
        for (String id : MOBS) {
            MCTypeRegistry.ENTITY.addConverterForId(id, mobConverter);
        }
        for (String id : LIVING_ENTITIES) {
            MCTypeRegistry.ENTITY.addConverterForId(id, livingEntityConverter);
        }
        for (String id : PROJECTILES) {
            MCTypeRegistry.ENTITY.addConverterForId(id, projectileConverter);
        }
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:bee", new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String jYOrdkAvLN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateHurtBy(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:zombified_piglin", new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String YNzjLSiRgP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateHurtBy(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:fox", new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String IMnfNlfaVC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateFox(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:item", new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String TqzRBqjcuY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateItem(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:shulker_bullet", new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String aAYwcXTrHx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateShulkerBullet(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:area_effect_cloud", new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String uVUCBPQNaB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateAreaEffectCloud(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:zombie_villager", new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String VwrKeQyfFm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateZombieVillager(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:evoker_fangs", new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String vnQKBtvvEc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateEvokerFangs(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:piglin", new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String iuhwiwjHUC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updatePiglin(data);
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:conduit", new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String RKxAwBVbGh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.replaceUUIDMLTag(data, "target_uuid", "Target");
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:skull", new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String nTgIkJASkz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType owner = data.getMap("Owner");
                if (owner == null) {
                    return null;
                }
                data.remove("Owner");
                V2514.replaceUUIDString(owner, "Id", "Id");
                data.setMap("SkullOwner", owner);
                return null;
            }
        });
        MCTypeRegistry.PLAYER.addStructureConverter(new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String muSCCGnWMx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2514.updateLivingEntity(data);
                V2514.updateEntityUUID(data);
                MapType rootVehicle = data.getMap("RootVehicle");
                if (rootVehicle == null) {
                    return null;
                }
                V2514.replaceUUIDLeastMost(rootVehicle, "Attach", "Attach");
                return null;
            }
        });
        MCTypeRegistry.LEVEL.addStructureConverter(new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String QvvmmbajHE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType customBossEvents;
                V2514.replaceUUIDString(data, "WanderingTraderId", "WanderingTraderId");
                MapType dimensionData = data.getMap("DimensionData");
                if (dimensionData != null) {
                    for (String key : dimensionData.keys()) {
                        MapType dimension = dimensionData.getMap(key);
                        MapType dragonFight = dimension.getMap("DragonFight");
                        if (dragonFight == null) continue;
                        V2514.replaceUUIDLeastMost(dragonFight, "DragonUUID", "Dragon");
                    }
                }
                if ((customBossEvents = data.getMap("CustomBossEvents")) != null) {
                    for (String key : customBossEvents.keys()) {
                        MapType customBossEvent = customBossEvents.getMap(key);
                        ListType players = customBossEvent.getList("Players", ObjectType.MAP);
                        if (players == null) continue;
                        ListType newPlayers = Types.NBT.createEmptyList();
                        customBossEvent.setList("Players", newPlayers);
                        int len = players.size();
                        for (int i = 0; i < len; ++i) {
                            int[] newUUID = V2514.createUUIDFromLongs(players.getMap(i), "M", "L");
                            if (newUUID == null) continue;
                            newPlayers.addIntArray(newUUID);
                        }
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.SAVED_DATA_RAIDS.addStructureConverter(new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String kwvdJXQsWz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType root, long sourceVersion, long toVersion) {
                MapType data = root.getMap("data");
                if (data == null) {
                    return null;
                }
                ListType raids = data.getList("Raids", ObjectType.MAP);
                if (raids == null) {
                    return null;
                }
                int len = raids.size();
                for (int i = 0; i < len; ++i) {
                    MapType raid = raids.getMap(i);
                    ListType heros = raid.getList("HeroesOfTheVillage", ObjectType.MAP);
                    if (heros == null) continue;
                    ListType newHeros = Types.NBT.createEmptyList();
                    raid.setList("HeroesOfTheVillage", newHeros);
                    int klen = heros.size();
                    for (int k = 0; k < klen; ++k) {
                        MapType uuidOld = heros.getMap(i);
                        int[] uuidNew = V2514.createUUIDFromLongs(uuidOld, "UUIDMost", "UUIDLeast");
                        if (uuidNew == null) continue;
                        newHeros.addIntArray(uuidNew);
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(2514){
            private static transient /* synthetic */ String PcJzxSeALm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType tag = data.getMap("tag");
                if (tag == null) {
                    return null;
                }
                V2514.updateAttributeModifiers(tag);
                if ("minecraft:player_head".equals(data.getString("id"))) {
                    V2514.updateSkullOwner(tag);
                }
                return null;
            }
        });
    }

    private static void updateAttributeModifiers(MapType tag) {
        ListType attributes = tag.getList("AttributeModifiers", ObjectType.MAP);
        if (attributes == null) {
            return;
        }
        int len = attributes.size();
        for (int i = 0; i < len; ++i) {
            V2514.replaceUUIDLeastMost(attributes.getMap(i), "UUID", "UUID");
        }
    }

    private static void updateSkullOwner(MapType tag) {
        V2514.replaceUUIDString(tag.getMap("SkullOwner"), "Id", "Id");
    }

    private V2514() {
    }

    static {
        ABSTRACT_HORSES.add("minecraft:donkey");
        ABSTRACT_HORSES.add("minecraft:horse");
        ABSTRACT_HORSES.add("minecraft:llama");
        ABSTRACT_HORSES.add("minecraft:mule");
        ABSTRACT_HORSES.add("minecraft:skeleton_horse");
        ABSTRACT_HORSES.add("minecraft:trader_llama");
        ABSTRACT_HORSES.add("minecraft:zombie_horse");
        TAMEABLE_ANIMALS.add("minecraft:cat");
        TAMEABLE_ANIMALS.add("minecraft:parrot");
        TAMEABLE_ANIMALS.add("minecraft:wolf");
        ANIMALS.add("minecraft:bee");
        ANIMALS.add("minecraft:chicken");
        ANIMALS.add("minecraft:cow");
        ANIMALS.add("minecraft:fox");
        ANIMALS.add("minecraft:mooshroom");
        ANIMALS.add("minecraft:ocelot");
        ANIMALS.add("minecraft:panda");
        ANIMALS.add("minecraft:pig");
        ANIMALS.add("minecraft:polar_bear");
        ANIMALS.add("minecraft:rabbit");
        ANIMALS.add("minecraft:sheep");
        ANIMALS.add("minecraft:turtle");
        ANIMALS.add("minecraft:hoglin");
        MOBS.add("minecraft:bat");
        MOBS.add("minecraft:blaze");
        MOBS.add("minecraft:cave_spider");
        MOBS.add("minecraft:cod");
        MOBS.add("minecraft:creeper");
        MOBS.add("minecraft:dolphin");
        MOBS.add("minecraft:drowned");
        MOBS.add("minecraft:elder_guardian");
        MOBS.add("minecraft:ender_dragon");
        MOBS.add("minecraft:enderman");
        MOBS.add("minecraft:endermite");
        MOBS.add("minecraft:evoker");
        MOBS.add("minecraft:ghast");
        MOBS.add("minecraft:giant");
        MOBS.add("minecraft:guardian");
        MOBS.add("minecraft:husk");
        MOBS.add("minecraft:illusioner");
        MOBS.add("minecraft:magma_cube");
        MOBS.add("minecraft:pufferfish");
        MOBS.add("minecraft:zombified_piglin");
        MOBS.add("minecraft:salmon");
        MOBS.add("minecraft:shulker");
        MOBS.add("minecraft:silverfish");
        MOBS.add("minecraft:skeleton");
        MOBS.add("minecraft:slime");
        MOBS.add("minecraft:snow_golem");
        MOBS.add("minecraft:spider");
        MOBS.add("minecraft:squid");
        MOBS.add("minecraft:stray");
        MOBS.add("minecraft:tropical_fish");
        MOBS.add("minecraft:vex");
        MOBS.add("minecraft:villager");
        MOBS.add("minecraft:iron_golem");
        MOBS.add("minecraft:vindicator");
        MOBS.add("minecraft:pillager");
        MOBS.add("minecraft:wandering_trader");
        MOBS.add("minecraft:witch");
        MOBS.add("minecraft:wither");
        MOBS.add("minecraft:wither_skeleton");
        MOBS.add("minecraft:zombie");
        MOBS.add("minecraft:zombie_villager");
        MOBS.add("minecraft:phantom");
        MOBS.add("minecraft:ravager");
        MOBS.add("minecraft:piglin");
        LIVING_ENTITIES.add("minecraft:armor_stand");
        PROJECTILES.add("minecraft:arrow");
        PROJECTILES.add("minecraft:dragon_fireball");
        PROJECTILES.add("minecraft:firework_rocket");
        PROJECTILES.add("minecraft:fireball");
        PROJECTILES.add("minecraft:llama_spit");
        PROJECTILES.add("minecraft:small_fireball");
        PROJECTILES.add("minecraft:snowball");
        PROJECTILES.add("minecraft:spectral_arrow");
        PROJECTILES.add("minecraft:egg");
        PROJECTILES.add("minecraft:ender_pearl");
        PROJECTILES.add("minecraft:experience_bottle");
        PROJECTILES.add("minecraft:potion");
        PROJECTILES.add("minecraft:trident");
        PROJECTILES.add("minecraft:wither_skull");
    }
}

