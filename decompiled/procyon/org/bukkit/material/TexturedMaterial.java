// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import java.util.List;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public abstract class TexturedMaterial extends MaterialData
{
    public TexturedMaterial(final Material m) {
        super(m);
    }
    
    @Deprecated(since = "1.6.2")
    public TexturedMaterial(final Material type, final byte data) {
        super(type, data);
    }
    
    public abstract List<Material> getTextures();
    
    public Material getMaterial() {
        int n = this.getTextureIndex();
        if (n > this.getTextures().size() - 1) {
            n = 0;
        }
        return this.getTextures().get(n);
    }
    
    public void setMaterial(final Material material) {
        if (this.getTextures().contains(material)) {
            this.setTextureIndex(this.getTextures().indexOf(material));
        }
        else {
            this.setTextureIndex(0);
        }
    }
    
    @Deprecated(since = "1.6.2")
    protected int getTextureIndex() {
        return this.getData();
    }
    
    @Deprecated(since = "1.6.2")
    protected void setTextureIndex(final int idx) {
        this.setData((byte)idx);
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.getMaterial()) + " " + super.toString();
    }
    
    @Override
    public TexturedMaterial clone() {
        return (TexturedMaterial)super.clone();
    }
}
