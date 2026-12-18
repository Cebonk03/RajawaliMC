// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.entity.EntityType;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class SpawnEgg extends MaterialData
{
    public SpawnEgg() {
        super(Material.LEGACY_MONSTER_EGG);
    }
    
    @Deprecated(since = "1.6.2")
    public SpawnEgg(final Material type, final byte data) {
        super(type, data);
    }
    
    @Deprecated(since = "1.6.2")
    public SpawnEgg(final byte data) {
        super(Material.LEGACY_MONSTER_EGG, data);
    }
    
    public SpawnEgg(final EntityType type) {
        this();
        this.setSpawnedType(type);
    }
    
    @Deprecated(since = "1.9")
    public EntityType getSpawnedType() {
        return EntityType.fromId(this.getData());
    }
    
    @Deprecated(since = "1.9")
    public void setSpawnedType(final EntityType type) {
        this.setData((byte)type.getTypeId());
    }
    
    @Override
    public String toString() {
        return "SPAWN EGG{" + String.valueOf(this.getSpawnedType());
    }
    
    @Override
    public SpawnEgg clone() {
        return (SpawnEgg)super.clone();
    }
}
