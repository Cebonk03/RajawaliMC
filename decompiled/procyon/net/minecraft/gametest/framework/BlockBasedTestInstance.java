// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.TestBlock;
import net.minecraft.world.level.block.Blocks;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.function.Consumer;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.properties.TestBlockMode;
import net.minecraft.world.level.block.entity.TestBlockEntity;
import net.minecraft.core.Holder;
import com.mojang.serialization.MapCodec;

public class BlockBasedTestInstance extends GameTestInstance
{
    public static final MapCodec<BlockBasedTestInstance> CODEC;
    
    public BlockBasedTestInstance(final TestData<Holder<TestEnvironmentDefinition>> info) {
        super(info);
    }
    
    @Override
    public void run(final GameTestHelper helper) {
        final BlockPos blockPos = this.findStartBlock(helper);
        final TestBlockEntity testBlockEntity = helper.getBlockEntity(blockPos, TestBlockEntity.class);
        testBlockEntity.trigger();
        helper.onEachTick(() -> {
            final List<BlockPos> list = this.findTestBlocks(helper, TestBlockMode.ACCEPT);
            if (list.isEmpty()) {
                helper.fail(Component.translatable("test_block.error.missing", TestBlockMode.ACCEPT.getDisplayName()));
            }
            final boolean flag = list.stream().map(pos -> helper.getBlockEntity(pos, TestBlockEntity.class)).anyMatch(TestBlockEntity::hasTriggered);
            if (flag) {
                helper.succeed();
            }
            else {
                this.forAllTriggeredTestBlocks(helper, TestBlockMode.FAIL, blockEntity -> helper.fail(Component.literal(blockEntity.getMessage())));
                this.forAllTriggeredTestBlocks(helper, TestBlockMode.LOG, TestBlockEntity::trigger);
            }
        });
    }
    
    private void forAllTriggeredTestBlocks(final GameTestHelper helper, final TestBlockMode mode, final Consumer<TestBlockEntity> onTrigger) {
        for (final BlockPos blockPos : this.findTestBlocks(helper, mode)) {
            final TestBlockEntity testBlockEntity = helper.getBlockEntity(blockPos, TestBlockEntity.class);
            if (testBlockEntity.hasTriggered()) {
                onTrigger.accept(testBlockEntity);
                testBlockEntity.reset();
            }
        }
    }
    
    private BlockPos findStartBlock(final GameTestHelper helper) {
        final List<BlockPos> list = this.findTestBlocks(helper, TestBlockMode.START);
        if (list.isEmpty()) {
            helper.fail(Component.translatable("test_block.error.missing", TestBlockMode.START.getDisplayName()));
        }
        if (list.size() != 1) {
            helper.fail(Component.translatable("test_block.error.too_many", TestBlockMode.START.getDisplayName()));
        }
        return list.getFirst();
    }
    
    private List<BlockPos> findTestBlocks(final GameTestHelper helper, final TestBlockMode mode) {
        final List<BlockPos> list = new ArrayList<BlockPos>();
        helper.forEveryBlockInStructure(pos -> {
            final BlockState blockState = helper.getBlockState(pos);
            if (blockState.is(Blocks.TEST_BLOCK) && blockState.getValue(TestBlock.MODE) == mode) {
                list.add(pos.immutable());
            }
            return;
        });
        return list;
    }
    
    @Override
    public MapCodec<BlockBasedTestInstance> codec() {
        return BlockBasedTestInstance.CODEC;
    }
    
    @Override
    protected MutableComponent typeDescription() {
        return Component.translatable("test_instance.type.block_based");
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(TestData.CODEC.forGetter(GameTestInstance::info)).apply(instance, BlockBasedTestInstance::new));
    }
}
