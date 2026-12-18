// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;

public class Clear implements RuleBlockEntityModifier
{
    private static final Clear INSTANCE;
    public static final MapCodec<Clear> CODEC;
    
    @Override
    public CompoundTag apply(final RandomSource random, final CompoundTag tag) {
        return new CompoundTag();
    }
    
    @Override
    public RuleBlockEntityModifierType<?> getType() {
        return RuleBlockEntityModifierType.CLEAR;
    }
    
    static {
        INSTANCE = new Clear();
        CODEC = MapCodec.unit(Clear.INSTANCE);
    }
}
