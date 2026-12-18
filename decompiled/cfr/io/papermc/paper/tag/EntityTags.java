/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.tag;

import io.papermc.paper.tag.EntitySetTag;
import java.util.Objects;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.entity.EntityType;

public class EntityTags {
    @Deprecated(since="1.21.8")
    public static final EntitySetTag UNDEADS = EntityTags.replacedBy(Tag.ENTITY_TYPES_UNDEAD, "undeads");
    public static final EntitySetTag HORSES = (EntitySetTag)((EntitySetTag)((EntitySetTag)new EntitySetTag(EntityTags.keyFor("horses"), new EntityType[0]).contains("HORSE")).ensureSize("HORSES", 3)).lock();
    public static final EntitySetTag MINECARTS = (EntitySetTag)((EntitySetTag)((EntitySetTag)new EntitySetTag(EntityTags.keyFor("minecarts"), new EntityType[0]).contains("MINECART")).ensureSize("MINECARTS", 7)).lock();
    public static final EntitySetTag SPLITTING_MOBS = (EntitySetTag)((EntitySetTag)new EntitySetTag(EntityTags.keyFor("splitting_mobs"), new EntityType[0]).add(new EntityType[]{EntityType.SLIME, EntityType.MAGMA_CUBE})).lock();
    @Deprecated(since="1.21")
    public static final EntitySetTag WATER_BASED = EntityTags.replacedBy(Tag.ENTITY_TYPES_AQUATIC, "water_based");
    private static transient /* synthetic */ String oFWHWAndcq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static NamespacedKey keyFor(String key) {
        return new NamespacedKey("paper", key + "_settag");
    }

    private static EntitySetTag replacedBy(Tag<EntityType> vanillaTag) {
        return EntityTags.replacedBy(vanillaTag, Objects.requireNonNull(vanillaTag).key().value());
    }

    private static EntitySetTag replacedBy(Tag<EntityType> vanillaTag, String legacyKey) {
        Objects.requireNonNull(vanillaTag);
        return (EntitySetTag)((EntitySetTag)new EntitySetTag(EntityTags.keyFor(legacyKey), new EntityType[0]).add(vanillaTag)).lock();
    }
}

