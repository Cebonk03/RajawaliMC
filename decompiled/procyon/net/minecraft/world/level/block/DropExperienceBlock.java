// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.MapCodec;

public class DropExperienceBlock extends Block
{
    public static final MapCodec<DropExperienceBlock> CODEC;
    private final IntProvider xpRange;
    
    public MapCodec<? extends DropExperienceBlock> codec() {
        return DropExperienceBlock.CODEC;
    }
    
    public DropExperienceBlock(final IntProvider xpRange, final Properties properties) {
        super(properties);
        this.xpRange = xpRange;
    }
    
    @Override
    protected void spawnAfterBreak(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack stack, final boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, stack, dropExperience);
    }
    
    @Override
    public int getExpDrop(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack stack, final boolean dropExperience) {
        if (dropExperience) {
            return this.tryDropExperience(level, pos, stack, this.xpRange);
        }
        return 0;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(IntProvider.codec(0, 10).fieldOf("experience").forGetter(dropExperienceBlock -> dropExperienceBlock.xpRange), BlockBehaviour.propertiesCodec()).apply(instance, DropExperienceBlock::new));
    }
}
