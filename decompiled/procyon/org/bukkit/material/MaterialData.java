// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class MaterialData implements Cloneable
{
    private final Material type;
    private byte data;
    
    public MaterialData(final Material type) {
        this(type, (byte)0);
    }
    
    @Deprecated(since = "1.6.2")
    public MaterialData(final Material type, final byte data) {
        this.data = 0;
        this.type = type;
        this.data = data;
    }
    
    @Deprecated(since = "1.6.2")
    public byte getData() {
        return this.data;
    }
    
    @Deprecated(since = "1.6.2")
    public void setData(final byte data) {
        this.data = data;
    }
    
    public Material getItemType() {
        return this.type;
    }
    
    @Deprecated(since = "1.12")
    public ItemStack toItemStack() {
        return new ItemStack(this.type, 0, this.data);
    }
    
    public ItemStack toItemStack(final int amount) {
        return new ItemStack(this.type, amount, this.data);
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.getItemType()) + "(" + this.getData();
    }
    
    @Override
    public int hashCode() {
        return this.getItemType().hashCode() << 8 ^ this.getData();
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj != null && obj instanceof MaterialData) {
            final MaterialData md = (MaterialData)obj;
            return md.getItemType() == this.getItemType() && md.getData() == this.getData();
        }
        return false;
    }
    
    public MaterialData clone() {
        try {
            return (MaterialData)super.clone();
        }
        catch (final CloneNotSupportedException e) {
            throw new Error(e);
        }
    }
}
