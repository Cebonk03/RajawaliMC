// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import com.google.common.collect.Sets;
import java.util.Iterator;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.Types;
import ca.spottedleaf.dataconverter.types.ObjectType;
import java.util.UUID;
import ca.spottedleaf.dataconverter.types.MapType;
import java.util.Set;

public final class V2514
{
    private static final int VERSION = 2514;
    private static final Set<String> ABSTRACT_HORSES;
    private static final Set<String> TAMEABLE_ANIMALS;
    private static final Set<String> ANIMALS;
    private static final Set<String> MOBS;
    private static final Set<String> LIVING_ENTITIES;
    private static final Set<String> PROJECTILES;
    
    static int[] createUUIDArray(final long most, final long least) {
        return new int[] { (int)(most >>> 32), (int)most, (int)(least >>> 32), (int)least };
    }
    
    static int[] createUUIDFromString(final MapType data, final String path) {
        if (data == null) {
            return null;
        }
        final String uuidString = data.getString(path);
        if (uuidString == null) {
            return null;
        }
        try {
            final UUID uuid = UUID.fromString(uuidString);
            return createUUIDArray(uuid.getMostSignificantBits(), uuid.getLeastSignificantBits());
        }
        catch (final IllegalArgumentException ignore) {
            return null;
        }
    }
    
    static int[] createUUIDFromLongs(final MapType data, final String most, final String least) {
        if (data == null) {
            return null;
        }
        final long mostBits = data.getLong(most);
        final long leastBits = data.getLong(least);
        return (int[])((mostBits != 0L || leastBits != 0L) ? createUUIDArray(mostBits, leastBits) : null);
    }
    
    static void replaceUUIDString(final MapType data, final String oldPath, final String newPath) {
        final int[] newUUID = createUUIDFromString(data, oldPath);
        if (newUUID != null) {
            data.remove(oldPath);
            data.setInts(newPath, newUUID);
        }
    }
    
    static void replaceUUIDMLTag(final MapType data, final String oldPath, final String newPath) {
        final int[] uuid = createUUIDFromLongs(data.getMap(oldPath), "M", "L");
        if (uuid != null) {
            data.remove(oldPath);
            data.setInts(newPath, uuid);
        }
    }
    
    static void replaceUUIDLeastMost(final MapType data, final String prefix, final String newPath) {
        final String mostPath = prefix.concat("Most");
        final String leastPath = prefix.concat("Least");
        final int[] uuid = createUUIDFromLongs(data, mostPath, leastPath);
        if (uuid != null) {
            data.remove(mostPath);
            data.remove(leastPath);
            data.setInts(newPath, uuid);
        }
    }
    
    private static void updatePiglin(final MapType data) {
        final MapType brain = data.getMap("Brain");
        if (brain == null) {
            return;
        }
        final MapType memories = brain.getMap("memories");
        if (memories == null) {
            return;
        }
        final MapType angryAt = memories.getMap("minecraft:angry_at");
        replaceUUIDString(angryAt, "value", "value");
    }
    
    private static void updateEvokerFangs(final MapType data) {
        replaceUUIDLeastMost(data, "OwnerUUID", "Owner");
    }
    
    private static void updateZombieVillager(final MapType data) {
        replaceUUIDLeastMost(data, "ConversionPlayer", "ConversionPlayer");
    }
    
    private static void updateAreaEffectCloud(final MapType data) {
        replaceUUIDLeastMost(data, "OwnerUUID", "Owner");
    }
    
    private static void updateShulkerBullet(final MapType data) {
        replaceUUIDMLTag(data, "Owner", "Owner");
        replaceUUIDMLTag(data, "Target", "Target");
    }
    
    private static void updateItem(final MapType data) {
        replaceUUIDMLTag(data, "Owner", "Owner");
        replaceUUIDMLTag(data, "Thrower", "Thrower");
    }
    
    private static void updateFox(final MapType data) {
        final ListType trustedUUIDS = data.getList("TrustedUUIDs", ObjectType.MAP);
        if (trustedUUIDS == null) {
            return;
        }
        final ListType newUUIDs = Types.NBT.createEmptyList();
        data.remove("TrustedUUIDs");
        data.setList("Trusted", newUUIDs);
        for (int i = 0, len = trustedUUIDS.size(); i < len; ++i) {
            final MapType uuid = trustedUUIDS.getMap(i);
            final int[] newUUID = createUUIDFromLongs(uuid, "M", "L");
            if (newUUID != null) {
                newUUIDs.addIntArray(newUUID);
            }
        }
    }
    
    private static void updateHurtBy(final MapType data) {
        replaceUUIDString(data, "HurtBy", "HurtBy");
    }
    
    private static void updateAnimalOwner(final MapType data) {
        updateAnimal(data);
        replaceUUIDString(data, "OwnerUUID", "Owner");
    }
    
    private static void updateAnimal(final MapType data) {
        updateMob(data);
        replaceUUIDLeastMost(data, "LoveCause", "LoveCause");
    }
    
    private static void updateMob(final MapType data) {
        updateLivingEntity(data);
        final MapType leash = data.getMap("Leash");
        if (leash == null) {
            return;
        }
        replaceUUIDLeastMost(leash, "UUID", "UUID");
    }
    
    private static void updateLivingEntity(final MapType data) {
        final ListType attributes = data.getList("Attributes", ObjectType.MAP);
        if (attributes == null) {
            return;
        }
        for (int i = 0, len = attributes.size(); i < len; ++i) {
            final MapType attribute = attributes.getMap(i);
            final ListType modifiers = attribute.getList("Modifiers", ObjectType.MAP);
            if (modifiers != null) {
                for (int k = 0; k < modifiers.size(); ++k) {
                    replaceUUIDLeastMost(modifiers.getMap(k), "UUID", "UUID");
                }
            }
        }
    }
    
    private static void updateProjectile(final MapType data) {
        final Object ownerUUID = data.getGeneric("OwnerUUID");
        if (ownerUUID != null) {
            data.remove("OwnerUUID");
            data.setGeneric("Owner", ownerUUID);
        }
    }
    
    private static void updateEntityUUID(final MapType data) {
        replaceUUIDLeastMost(data, "UUID", "UUID");
    }
    
    public static void register() {
        MCTypeRegistry.ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateEntityUUID(data);
                return null;
            }
        });
        final DataConverter<MapType, MapType> animalOwnerConverter = new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateAnimalOwner(data);
                return null;
            }
        };
        final DataConverter<MapType, MapType> animalConverter = new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateAnimal(data);
                return null;
            }
        };
        final DataConverter<MapType, MapType> mobConverter = new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateMob(data);
                return null;
            }
        };
        final DataConverter<MapType, MapType> livingEntityConverter = new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateLivingEntity(data);
                return null;
            }
        };
        final DataConverter<MapType, MapType> projectileConverter = new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateProjectile(data);
                return null;
            }
        };
        for (final String id : V2514.ABSTRACT_HORSES) {
            MCTypeRegistry.ENTITY.addConverterForId(id, animalOwnerConverter);
        }
        for (final String id : V2514.TAMEABLE_ANIMALS) {
            MCTypeRegistry.ENTITY.addConverterForId(id, animalOwnerConverter);
        }
        for (final String id : V2514.ANIMALS) {
            MCTypeRegistry.ENTITY.addConverterForId(id, animalConverter);
        }
        for (final String id : V2514.MOBS) {
            MCTypeRegistry.ENTITY.addConverterForId(id, mobConverter);
        }
        for (final String id : V2514.LIVING_ENTITIES) {
            MCTypeRegistry.ENTITY.addConverterForId(id, livingEntityConverter);
        }
        for (final String id : V2514.PROJECTILES) {
            MCTypeRegistry.ENTITY.addConverterForId(id, projectileConverter);
        }
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:bee", new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateHurtBy(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:zombified_piglin", new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateHurtBy(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:fox", new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateFox(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:item", new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateItem(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:shulker_bullet", new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateShulkerBullet(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:area_effect_cloud", new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateAreaEffectCloud(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:zombie_villager", new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateZombieVillager(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:evoker_fangs", new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateEvokerFangs(data);
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:piglin", new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updatePiglin(data);
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:conduit", new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.replaceUUIDMLTag(data, "target_uuid", "Target");
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:skull", new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType owner = data.getMap("Owner");
                if (owner == null) {
                    return null;
                }
                data.remove("Owner");
                V2514.replaceUUIDString(owner, "Id", "Id");
                data.setMap("SkullOwner", owner);
                return null;
            }
        });
        MCTypeRegistry.PLAYER.addStructureConverter(new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.updateLivingEntity(data);
                V2514.updateEntityUUID(data);
                final MapType rootVehicle = data.getMap("RootVehicle");
                if (rootVehicle == null) {
                    return null;
                }
                V2514.replaceUUIDLeastMost(rootVehicle, "Attach", "Attach");
                return null;
            }
        });
        MCTypeRegistry.LEVEL.addStructureConverter(new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2514.replaceUUIDString(data, "WanderingTraderId", "WanderingTraderId");
                final MapType dimensionData = data.getMap("DimensionData");
                if (dimensionData != null) {
                    for (final String key : dimensionData.keys()) {
                        final MapType dimension = dimensionData.getMap(key);
                        final MapType dragonFight = dimension.getMap("DragonFight");
                        if (dragonFight == null) {
                            continue;
                        }
                        V2514.replaceUUIDLeastMost(dragonFight, "DragonUUID", "Dragon");
                    }
                }
                final MapType customBossEvents = data.getMap("CustomBossEvents");
                if (customBossEvents != null) {
                    for (final String key2 : customBossEvents.keys()) {
                        final MapType customBossEvent = customBossEvents.getMap(key2);
                        final ListType players = customBossEvent.getList("Players", ObjectType.MAP);
                        if (players == null) {
                            continue;
                        }
                        final ListType newPlayers = Types.NBT.createEmptyList();
                        customBossEvent.setList("Players", newPlayers);
                        for (int i = 0, len = players.size(); i < len; ++i) {
                            final int[] newUUID = V2514.createUUIDFromLongs(players.getMap(i), "M", "L");
                            if (newUUID != null) {
                                newPlayers.addIntArray(newUUID);
                            }
                        }
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.SAVED_DATA_RAIDS.addStructureConverter(new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType root, final long sourceVersion, final long toVersion) {
                final MapType data = root.getMap("data");
                if (data == null) {
                    return null;
                }
                final ListType raids = data.getList("Raids", ObjectType.MAP);
                if (raids == null) {
                    return null;
                }
                for (int i = 0, len = raids.size(); i < len; ++i) {
                    final MapType raid = raids.getMap(i);
                    final ListType heros = raid.getList("HeroesOfTheVillage", ObjectType.MAP);
                    if (heros != null) {
                        final ListType newHeros = Types.NBT.createEmptyList();
                        raid.setList("HeroesOfTheVillage", newHeros);
                        for (int k = 0, klen = heros.size(); k < klen; ++k) {
                            final MapType uuidOld = heros.getMap(i);
                            final int[] uuidNew = V2514.createUUIDFromLongs(uuidOld, "UUIDMost", "UUIDLeast");
                            if (uuidNew != null) {
                                newHeros.addIntArray(uuidNew);
                            }
                        }
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(2514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType tag = data.getMap("tag");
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
    
    private static void updateAttributeModifiers(final MapType tag) {
        final ListType attributes = tag.getList("AttributeModifiers", ObjectType.MAP);
        if (attributes == null) {
            return;
        }
        for (int i = 0, len = attributes.size(); i < len; ++i) {
            replaceUUIDLeastMost(attributes.getMap(i), "UUID", "UUID");
        }
    }
    
    private static void updateSkullOwner(final MapType tag) {
        replaceUUIDString(tag.getMap("SkullOwner"), "Id", "Id");
    }
    
    private V2514() {
    }
    
    static {
        ABSTRACT_HORSES = Sets.newHashSet();
        TAMEABLE_ANIMALS = Sets.newHashSet();
        ANIMALS = Sets.newHashSet();
        MOBS = Sets.newHashSet();
        LIVING_ENTITIES = Sets.newHashSet();
        PROJECTILES = Sets.newHashSet();
        V2514.ABSTRACT_HORSES.add("minecraft:donkey");
        V2514.ABSTRACT_HORSES.add("minecraft:horse");
        V2514.ABSTRACT_HORSES.add("minecraft:llama");
        V2514.ABSTRACT_HORSES.add("minecraft:mule");
        V2514.ABSTRACT_HORSES.add("minecraft:skeleton_horse");
        V2514.ABSTRACT_HORSES.add("minecraft:trader_llama");
        V2514.ABSTRACT_HORSES.add("minecraft:zombie_horse");
        V2514.TAMEABLE_ANIMALS.add("minecraft:cat");
        V2514.TAMEABLE_ANIMALS.add("minecraft:parrot");
        V2514.TAMEABLE_ANIMALS.add("minecraft:wolf");
        V2514.ANIMALS.add("minecraft:bee");
        V2514.ANIMALS.add("minecraft:chicken");
        V2514.ANIMALS.add("minecraft:cow");
        V2514.ANIMALS.add("minecraft:fox");
        V2514.ANIMALS.add("minecraft:mooshroom");
        V2514.ANIMALS.add("minecraft:ocelot");
        V2514.ANIMALS.add("minecraft:panda");
        V2514.ANIMALS.add("minecraft:pig");
        V2514.ANIMALS.add("minecraft:polar_bear");
        V2514.ANIMALS.add("minecraft:rabbit");
        V2514.ANIMALS.add("minecraft:sheep");
        V2514.ANIMALS.add("minecraft:turtle");
        V2514.ANIMALS.add("minecraft:hoglin");
        V2514.MOBS.add("minecraft:bat");
        V2514.MOBS.add("minecraft:blaze");
        V2514.MOBS.add("minecraft:cave_spider");
        V2514.MOBS.add("minecraft:cod");
        V2514.MOBS.add("minecraft:creeper");
        V2514.MOBS.add("minecraft:dolphin");
        V2514.MOBS.add("minecraft:drowned");
        V2514.MOBS.add("minecraft:elder_guardian");
        V2514.MOBS.add("minecraft:ender_dragon");
        V2514.MOBS.add("minecraft:enderman");
        V2514.MOBS.add("minecraft:endermite");
        V2514.MOBS.add("minecraft:evoker");
        V2514.MOBS.add("minecraft:ghast");
        V2514.MOBS.add("minecraft:giant");
        V2514.MOBS.add("minecraft:guardian");
        V2514.MOBS.add("minecraft:husk");
        V2514.MOBS.add("minecraft:illusioner");
        V2514.MOBS.add("minecraft:magma_cube");
        V2514.MOBS.add("minecraft:pufferfish");
        V2514.MOBS.add("minecraft:zombified_piglin");
        V2514.MOBS.add("minecraft:salmon");
        V2514.MOBS.add("minecraft:shulker");
        V2514.MOBS.add("minecraft:silverfish");
        V2514.MOBS.add("minecraft:skeleton");
        V2514.MOBS.add("minecraft:slime");
        V2514.MOBS.add("minecraft:snow_golem");
        V2514.MOBS.add("minecraft:spider");
        V2514.MOBS.add("minecraft:squid");
        V2514.MOBS.add("minecraft:stray");
        V2514.MOBS.add("minecraft:tropical_fish");
        V2514.MOBS.add("minecraft:vex");
        V2514.MOBS.add("minecraft:villager");
        V2514.MOBS.add("minecraft:iron_golem");
        V2514.MOBS.add("minecraft:vindicator");
        V2514.MOBS.add("minecraft:pillager");
        V2514.MOBS.add("minecraft:wandering_trader");
        V2514.MOBS.add("minecraft:witch");
        V2514.MOBS.add("minecraft:wither");
        V2514.MOBS.add("minecraft:wither_skeleton");
        V2514.MOBS.add("minecraft:zombie");
        V2514.MOBS.add("minecraft:zombie_villager");
        V2514.MOBS.add("minecraft:phantom");
        V2514.MOBS.add("minecraft:ravager");
        V2514.MOBS.add("minecraft:piglin");
        V2514.LIVING_ENTITIES.add("minecraft:armor_stand");
        V2514.PROJECTILES.add("minecraft:arrow");
        V2514.PROJECTILES.add("minecraft:dragon_fireball");
        V2514.PROJECTILES.add("minecraft:firework_rocket");
        V2514.PROJECTILES.add("minecraft:fireball");
        V2514.PROJECTILES.add("minecraft:llama_spit");
        V2514.PROJECTILES.add("minecraft:small_fireball");
        V2514.PROJECTILES.add("minecraft:snowball");
        V2514.PROJECTILES.add("minecraft:spectral_arrow");
        V2514.PROJECTILES.add("minecraft:egg");
        V2514.PROJECTILES.add("minecraft:ender_pearl");
        V2514.PROJECTILES.add("minecraft:experience_bottle");
        V2514.PROJECTILES.add("minecraft:potion");
        V2514.PROJECTILES.add("minecraft:trident");
        V2514.PROJECTILES.add("minecraft:wither_skull");
    }
}
