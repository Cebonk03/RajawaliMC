// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Command extends MaterialData implements Redstone
{
    public Command() {
        super(Material.LEGACY_COMMAND);
    }
    
    public Command(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public Command(final Material type, final byte data) {
        super(type, data);
    }
    
    @Override
    public boolean isPowered() {
        return (this.getData() & 0x1) != 0x0;
    }
    
    public void setPowered(final boolean bool) {
        this.setData((byte)(bool ? (this.getData() | 0x1) : (this.getData() & 0xFFFFFFFE)));
    }
    
    @Override
    public String toString() {
        return super.toString() + " " + (this.isPowered() ? "" : "NOT ") + "POWERED";
    }
    
    @Override
    public Command clone() {
        return (Command)super.clone();
    }
}
