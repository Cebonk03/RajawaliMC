// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.block.BlockFace;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public abstract class SimpleAttachableMaterialData extends MaterialData implements Attachable
{
    public SimpleAttachableMaterialData(final Material type, final BlockFace direction) {
        this(type);
        this.setFacingDirection(direction);
    }
    
    public SimpleAttachableMaterialData(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public SimpleAttachableMaterialData(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public BlockFace getFacing() {
        final BlockFace attachedFace = this.getAttachedFace();
        return (attachedFace == null) ? null : attachedFace.getOppositeFace();
    }
    
    @Override
    public String toString() {
        return super.toString() + " facing " + String.valueOf(this.getFacing());
    }
    
    @Override
    public SimpleAttachableMaterialData clone() {
        return (SimpleAttachableMaterialData)super.clone();
    }
}
