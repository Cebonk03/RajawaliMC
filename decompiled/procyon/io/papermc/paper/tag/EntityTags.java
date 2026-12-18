// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.tag;

import java.util.Objects;
import org.bukkit.entity.EntityType;
import org.bukkit.Tag;
import org.bukkit.NamespacedKey;

public class EntityTags
{
    @Deprecated(since = "1.21.8")
    public static final EntitySetTag UNDEADS;
    public static final EntitySetTag HORSES;
    public static final EntitySetTag MINECARTS;
    public static final EntitySetTag SPLITTING_MOBS;
    @Deprecated(since = "1.21")
    public static final EntitySetTag WATER_BASED;
    
    private static NamespacedKey keyFor(final String key) {
        return new NamespacedKey("paper", key + "_settag");
    }
    
    private static EntitySetTag replacedBy(final Tag<EntityType> vanillaTag) {
        return replacedBy(vanillaTag, Objects.requireNonNull(vanillaTag).key().value());
    }
    
    private static EntitySetTag replacedBy(final Tag<EntityType> vanillaTag, final String legacyKey) {
        Objects.requireNonNull(vanillaTag);
        return ((BaseTag<T, EntitySetTag>)new EntitySetTag(keyFor(legacyKey), new EntityType[0]).add(vanillaTag)).lock();
    }
    
    static {
        UNDEADS = replacedBy(Tag.ENTITY_TYPES_UNDEAD, "undeads");
        HORSES = ((BaseTag<T, EntitySetTag>)((BaseTag<T, EntitySetTag>)((BaseTag<T, EntitySetTag>)new EntitySetTag(keyFor("horses"), new EntityType[0])).contains("HORSE")).ensureSize("HORSES", 3)).lock();
        MINECARTS = ((BaseTag<T, EntitySetTag>)((BaseTag<T, EntitySetTag>)((BaseTag<T, EntitySetTag>)new EntitySetTag(keyFor("minecarts"), new EntityType[0])).contains("MINECART")).ensureSize("MINECARTS", 7)).lock();
        SPLITTING_MOBS = ((BaseTag<T, EntitySetTag>)new EntitySetTag(keyFor("splitting_mobs"), new EntityType[0]).add(EntityType.SLIME, EntityType.MAGMA_CUBE)).lock();
        WATER_BASED = replacedBy(Tag.ENTITY_TYPES_AQUATIC, "water_based");
    }
}
