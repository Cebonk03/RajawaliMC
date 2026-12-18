// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;

public class Passthrough implements RuleBlockEntityModifier
{
    public static final Passthrough INSTANCE;
    public static final MapCodec<Passthrough> CODEC;
    
    @Override
    public CompoundTag apply(final RandomSource random, final CompoundTag tag) {
        return tag;
    }
    
    @Override
    public RuleBlockEntityModifierType<?> getType() {
        return RuleBlockEntityModifierType.PASSTHROUGH;
    }
    
    static {
        INSTANCE = new Passthrough();
        CODEC = MapCodec.unit(Passthrough.INSTANCE);
    }
}
