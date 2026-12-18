// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.CropState;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Crops extends MaterialData
{
    protected static final Material DEFAULT_TYPE;
    protected static final CropState DEFAULT_STATE;
    
    public Crops() {
        this(Crops.DEFAULT_TYPE, Crops.DEFAULT_STATE);
    }
    
    public Crops(final CropState state) {
        this(Crops.DEFAULT_TYPE, state);
        this.setState(state);
    }
    
    public Crops(final Material type, final CropState state) {
        super(type);
        this.setState(state);
    }
    
    public Crops(final Material type) {
        this(type, Crops.DEFAULT_STATE);
    }
    
    @Deprecated(since = "1.6.2")
    public Crops(final Material type, final byte data) {
        super(type, data);
    }
    
    public CropState getState() {
        switch (this.getItemType()) {
            case LEGACY_CROPS:
            case LEGACY_CARROT:
            case LEGACY_POTATO: {
                return CropState.getByData((byte)(this.getData() & 0x7));
            }
            case LEGACY_BEETROOT_BLOCK:
            case LEGACY_NETHER_WARTS: {
                return CropState.getByData((byte)(((this.getData() & 0x3) * 7 + 2) / 3));
            }
            default: {
                throw new IllegalArgumentException("Block type is not a crop");
            }
        }
    }
    
    public void setState(final CropState state) {
        switch (this.getItemType()) {
            case LEGACY_CROPS:
            case LEGACY_CARROT:
            case LEGACY_POTATO: {
                this.setData((byte)((this.getData() & 0x8) | state.getData()));
                break;
            }
            case LEGACY_BEETROOT_BLOCK:
            case LEGACY_NETHER_WARTS: {
                this.setData((byte)((this.getData() & 0xC) | state.getData() >> 1));
                break;
            }
            default: {
                throw new IllegalArgumentException("Block type is not a crop");
            }
        }
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.getState()) + " " + super.toString();
    }
    
    @Override
    public Crops clone() {
        return (Crops)super.clone();
    }
    
    static {
        DEFAULT_TYPE = Material.LEGACY_CROPS;
        DEFAULT_STATE = CropState.SEEDED;
    }
}
