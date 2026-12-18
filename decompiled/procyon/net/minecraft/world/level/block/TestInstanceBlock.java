// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class TestInstanceBlock extends BaseEntityBlock implements GameMasterBlock
{
    public static final MapCodec<TestInstanceBlock> CODEC;
    
    public TestInstanceBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new TestInstanceBlockEntity(pos, state);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof TestInstanceBlockEntity)) {
            return InteractionResult.PASS;
        }
        final TestInstanceBlockEntity testInstanceBlockEntity = (TestInstanceBlockEntity)blockEntity;
        if (!player.canUseGameMasterBlocks()) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide()) {
            player.openTestInstanceBlock(testInstanceBlockEntity);
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected MapCodec<TestInstanceBlock> codec() {
        return TestInstanceBlock.CODEC;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(TestInstanceBlock::new);
    }
}
