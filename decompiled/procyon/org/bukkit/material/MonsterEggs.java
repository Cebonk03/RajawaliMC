// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import java.util.ArrayList;
import org.bukkit.Material;
import java.util.List;

@Deprecated(since = "1.13", forRemoval = true)
public class MonsterEggs extends TexturedMaterial
{
    private static final List<Material> textures;
    
    public MonsterEggs() {
        super(Material.LEGACY_MONSTER_EGGS);
    }
    
    public MonsterEggs(final Material type) {
        super(MonsterEggs.textures.contains(type) ? Material.LEGACY_MONSTER_EGGS : type);
        if (MonsterEggs.textures.contains(type)) {
            this.setMaterial(type);
        }
    }
    
    @Deprecated(since = "1.6.2")
    public MonsterEggs(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public List<Material> getTextures() {
        return MonsterEggs.textures;
    }
    
    @Override
    public MonsterEggs clone() {
        return (MonsterEggs)super.clone();
    }
    
    static {
        (textures = new ArrayList<Material>()).add(Material.LEGACY_STONE);
        MonsterEggs.textures.add(Material.LEGACY_COBBLESTONE);
        MonsterEggs.textures.add(Material.LEGACY_SMOOTH_BRICK);
    }
}
