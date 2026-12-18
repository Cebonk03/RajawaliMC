// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum TerrainAdjustment implements StringRepresentable
{
    NONE("none"), 
    BURY("bury"), 
    BEARD_THIN("beard_thin"), 
    BEARD_BOX("beard_box"), 
    ENCAPSULATE("encapsulate");
    
    public static final Codec<TerrainAdjustment> CODEC;
    private final String id;
    
    private TerrainAdjustment(final String id) {
        this.id = id;
    }
    
    @Override
    public String getSerializedName() {
        return this.id;
    }
    
    static {
        CODEC = StringRepresentable.fromEnum(TerrainAdjustment::values);
    }
}
