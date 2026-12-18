// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.bukkit.TreeSpecies;
import org.bukkit.Material;

@Deprecated(since = "1.13", forRemoval = true)
public class Wood extends MaterialData
{
    protected static final Material DEFAULT_TYPE;
    protected static final TreeSpecies DEFAULT_SPECIES;
    
    public Wood() {
        this(Wood.DEFAULT_TYPE, Wood.DEFAULT_SPECIES);
    }
    
    public Wood(final TreeSpecies species) {
        this(Wood.DEFAULT_TYPE, species);
    }
    
    public Wood(final Material type) {
        this(type, Wood.DEFAULT_SPECIES);
    }
    
    public Wood(final Material type, final TreeSpecies species) {
        super(getSpeciesType(type, species));
        this.setSpecies(species);
    }
    
    @Deprecated(since = "1.9")
    public Wood(final Material type, final byte data) {
        super(type, data);
    }
    
    public TreeSpecies getSpecies() {
        switch (this.getItemType()) {
            case LEGACY_WOOD:
            case LEGACY_WOOD_DOUBLE_STEP: {
                return TreeSpecies.getByData(this.getData());
            }
            case LEGACY_LOG:
            case LEGACY_LEAVES: {
                return TreeSpecies.getByData((byte)(this.getData() & 0x3));
            }
            case LEGACY_LOG_2:
            case LEGACY_LEAVES_2: {
                return TreeSpecies.getByData((byte)((this.getData() & 0x3) | 0x4));
            }
            case LEGACY_SAPLING:
            case LEGACY_WOOD_STEP: {
                return TreeSpecies.getByData((byte)(this.getData() & 0x7));
            }
            default: {
                throw new IllegalArgumentException("Invalid block type for tree species");
            }
        }
    }
    
    private static Material getSpeciesType(final Material type, final TreeSpecies species) {
        Label_0136: {
            switch (species) {
                case GENERIC:
                case REDWOOD:
                case BIRCH:
                case JUNGLE: {
                    switch (type) {
                        case LEGACY_LOG_2: {
                            return Material.LEGACY_LOG;
                        }
                        case LEGACY_LEAVES_2: {
                            return Material.LEGACY_LEAVES;
                        }
                        default: {
                            break Label_0136;
                        }
                    }
                    break;
                }
                case ACACIA:
                case DARK_OAK: {
                    switch (type) {
                        case LEGACY_LOG: {
                            return Material.LEGACY_LOG_2;
                        }
                        case LEGACY_LEAVES: {
                            return Material.LEGACY_LEAVES_2;
                        }
                        default: {
                            break Label_0136;
                        }
                    }
                    break;
                }
            }
        }
        return type;
    }
    
    public void setSpecies(final TreeSpecies species) {
        boolean firstType = false;
        switch (this.getItemType()) {
            case LEGACY_WOOD:
            case LEGACY_WOOD_DOUBLE_STEP: {
                this.setData(species.getData());
                break;
            }
            case LEGACY_LOG:
            case LEGACY_LEAVES: {
                firstType = true;
            }
            case LEGACY_LOG_2:
            case LEGACY_LEAVES_2: {
                switch (species) {
                    case GENERIC:
                    case REDWOOD:
                    case BIRCH:
                    case JUNGLE: {
                        if (!firstType) {
                            throw new IllegalArgumentException("Invalid tree species for block type, use block type 2 instead");
                        }
                        break;
                    }
                    case ACACIA:
                    case DARK_OAK: {
                        if (firstType) {
                            throw new IllegalArgumentException("Invalid tree species for block type 2, use block type instead");
                        }
                        break;
                    }
                }
                this.setData((byte)((this.getData() & 0xC) | (species.getData() & 0x3)));
                break;
            }
            case LEGACY_SAPLING:
            case LEGACY_WOOD_STEP: {
                this.setData((byte)((this.getData() & 0x8) | species.getData()));
                break;
            }
            default: {
                throw new IllegalArgumentException("Invalid block type for tree species");
            }
        }
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.getSpecies()) + " " + super.toString();
    }
    
    @Override
    public Wood clone() {
        return (Wood)super.clone();
    }
    
    static {
        DEFAULT_TYPE = Material.LEGACY_WOOD;
        DEFAULT_SPECIES = TreeSpecies.GENERIC;
    }
}
