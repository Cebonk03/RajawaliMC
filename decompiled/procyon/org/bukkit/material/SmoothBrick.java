// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import java.util.ArrayList;
import org.bukkit.Material;
import java.util.List;

@Deprecated(since = "1.13", forRemoval = true)
public class SmoothBrick extends TexturedMaterial
{
    private static final List<Material> textures;
    
    public SmoothBrick() {
        super(Material.LEGACY_SMOOTH_BRICK);
    }
    
    public SmoothBrick(final Material type) {
        super(SmoothBrick.textures.contains(type) ? Material.LEGACY_SMOOTH_BRICK : type);
        if (SmoothBrick.textures.contains(type)) {
            this.setMaterial(type);
        }
    }
    
    @Deprecated(since = "1.6.2")
    public SmoothBrick(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public List<Material> getTextures() {
        return SmoothBrick.textures;
    }
    
    @Override
    public SmoothBrick clone() {
        return (SmoothBrick)super.clone();
    }
    
    static {
        (textures = new ArrayList<Material>()).add(Material.LEGACY_STONE);
        SmoothBrick.textures.add(Material.LEGACY_MOSSY_COBBLESTONE);
        SmoothBrick.textures.add(Material.LEGACY_COBBLESTONE);
        SmoothBrick.textures.add(Material.LEGACY_SMOOTH_BRICK);
    }
}
