// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.Structure;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.SinglePieceStructure;

public class JungleTempleStructure extends SinglePieceStructure
{
    public static final MapCodec<JungleTempleStructure> CODEC;
    
    public JungleTempleStructure(final StructureSettings settings) {
        super(JungleTemplePiece::new, 12, 15, settings);
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.JUNGLE_TEMPLE;
    }
    
    static {
        CODEC = Structure.simpleCodec(JungleTempleStructure::new);
    }
}
