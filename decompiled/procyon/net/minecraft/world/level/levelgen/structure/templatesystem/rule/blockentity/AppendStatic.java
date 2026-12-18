// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.nbt.CompoundTag;
import com.mojang.serialization.MapCodec;

public class AppendStatic implements RuleBlockEntityModifier
{
    public static final MapCodec<AppendStatic> CODEC;
    private final CompoundTag tag;
    
    public AppendStatic(final CompoundTag tag) {
        this.tag = tag;
    }
    
    @Override
    public CompoundTag apply(final RandomSource random, final CompoundTag tag) {
        return (tag == null) ? this.tag.copy() : tag.merge(this.tag);
    }
    
    @Override
    public RuleBlockEntityModifierType<?> getType() {
        return RuleBlockEntityModifierType.APPEND_STATIC;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(CompoundTag.CODEC.fieldOf("data").forGetter(appendStatic -> appendStatic.tag)).apply(instance, AppendStatic::new));
    }
}
