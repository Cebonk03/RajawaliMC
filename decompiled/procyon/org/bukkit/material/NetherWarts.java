// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.NetherWartsState;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class NetherWarts extends MaterialData
{
    public NetherWarts() {
        super(Material.LEGACY_NETHER_WARTS);
    }
    
    public NetherWarts(final NetherWartsState state) {
        this();
        this.setState(state);
    }
    
    public NetherWarts(final Material type) {
        super(type);
    }
    
    @Deprecated(since = "1.6.2")
    public NetherWarts(final Material type, final byte data) {
        super(type, data);
    }
    
    public NetherWartsState getState() {
        switch (this.getData()) {
            case 0: {
                return NetherWartsState.SEEDED;
            }
            case 1: {
                return NetherWartsState.STAGE_ONE;
            }
            case 2: {
                return NetherWartsState.STAGE_TWO;
            }
            default: {
                return NetherWartsState.RIPE;
            }
        }
    }
    
    public void setState(final NetherWartsState state) {
        switch (state) {
            case SEEDED: {
                this.setData((byte)0);
                return;
            }
            case STAGE_ONE: {
                this.setData((byte)1);
                return;
            }
            case STAGE_TWO: {
                this.setData((byte)2);
                return;
            }
            case RIPE: {
                this.setData((byte)3);
            }
            default: {}
        }
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.getState()) + " " + super.toString();
    }
    
    @Override
    public NetherWarts clone() {
        return (NetherWarts)super.clone();
    }
}
