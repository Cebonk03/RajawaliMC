// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity;

import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.Codec;

public interface RuleBlockEntityModifier
{
    public static final Codec<RuleBlockEntityModifier> CODEC = BuiltInRegistries.RULE_BLOCK_ENTITY_MODIFIER.byNameCodec().dispatch((Function<? super RuleBlockEntityModifier, ? extends RuleBlockEntityModifierType<?>>)RuleBlockEntityModifier::getType, (Function<? super RuleBlockEntityModifierType<?>, ? extends MapCodec<? extends RuleBlockEntityModifier>>)RuleBlockEntityModifierType::codec);
    
    CompoundTag apply(final RandomSource p0, final CompoundTag p1);
    
    RuleBlockEntityModifierType<?> getType();
}
