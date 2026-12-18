// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import java.util.ArrayList;
import org.bukkit.Material;
import java.util.List;

@Deprecated(since = "1.13", forRemoval = true)
public class Step extends TexturedMaterial
{
    private static final List<Material> textures;
    
    public Step() {
        super(Material.LEGACY_STEP);
    }
    
    public Step(final Material type) {
        super(Step.textures.contains(type) ? Material.LEGACY_STEP : type);
        if (Step.textures.contains(type)) {
            this.setMaterial(type);
        }
    }
    
    @Deprecated(since = "1.6.2")
    public Step(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public List<Material> getTextures() {
        return Step.textures;
    }
    
    public boolean isInverted() {
        return (this.getData() & 0x8) != 0x0;
    }
    
    public void setInverted(final boolean inv) {
        int dat = this.getData() & 0x7;
        if (inv) {
            dat |= 0x8;
        }
        this.setData((byte)dat);
    }
    
    @Deprecated(since = "1.20.5")
    @Override
    protected int getTextureIndex() {
        return this.getData() & 0x7;
    }
    
    @Deprecated(since = "1.6.2")
    @Override
    protected void setTextureIndex(final int idx) {
        this.setData((byte)((this.getData() & 0x8) | idx));
    }
    
    @Override
    public Step clone() {
        return (Step)super.clone();
    }
    
    @Override
    public String toString() {
        return super.toString() + (this.isInverted() ? "inverted" : "");
    }
    
    static {
        (textures = new ArrayList<Material>()).add(Material.LEGACY_STONE);
        Step.textures.add(Material.LEGACY_SANDSTONE);
        Step.textures.add(Material.LEGACY_WOOD);
        Step.textures.add(Material.LEGACY_COBBLESTONE);
        Step.textures.add(Material.LEGACY_BRICK);
        Step.textures.add(Material.LEGACY_SMOOTH_BRICK);
        Step.textures.add(Material.LEGACY_NETHER_BRICK);
        Step.textures.add(Material.LEGACY_QUARTZ_BLOCK);
    }
}
