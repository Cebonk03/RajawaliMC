// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.MapCodec;

public class NopProcessor extends StructureProcessor
{
    public static final MapCodec<NopProcessor> CODEC;
    public static final NopProcessor INSTANCE;
    
    private NopProcessor() {
    }
    
    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.NOP;
    }
    
    static {
        CODEC = MapCodec.unit(() -> NopProcessor.INSTANCE);
        INSTANCE = new NopProcessor();
    }
}
