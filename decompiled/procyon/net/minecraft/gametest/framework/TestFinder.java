// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import net.minecraft.core.Position;
import com.mojang.brigadier.context.CommandContext;
import java.util.List;
import java.util.Objects;
import java.util.Collection;
import java.util.LinkedList;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;

public class TestFinder implements TestInstanceFinder, TestPosFinder
{
    static final TestInstanceFinder NO_FUNCTIONS;
    static final TestPosFinder NO_STRUCTURES;
    private final TestInstanceFinder testInstanceFinder;
    private final TestPosFinder testPosFinder;
    private final CommandSourceStack source;
    
    @Override
    public Stream<BlockPos> findTestPos() {
        return this.testPosFinder.findTestPos();
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    TestFinder(final CommandSourceStack source, final TestInstanceFinder testInstanceFinder, final TestPosFinder testPosFinder) {
        this.source = source;
        this.testInstanceFinder = testInstanceFinder;
        this.testPosFinder = testPosFinder;
    }
    
    public CommandSourceStack source() {
        return this.source;
    }
    
    @Override
    public Stream<Holder.Reference<GameTestInstance>> findTests() {
        return this.testInstanceFinder.findTests();
    }
    
    static {
        NO_FUNCTIONS = Stream::empty;
        NO_STRUCTURES = Stream::empty;
    }
    
    public static class Builder
    {
        private final UnaryOperator<Supplier<Stream<Holder.Reference<GameTestInstance>>>> testFinderWrapper;
        private final UnaryOperator<Supplier<Stream<BlockPos>>> structureBlockPosFinderWrapper;
        
        public Builder() {
            this.testFinderWrapper = (UnaryOperator<Supplier<Stream<Holder.Reference<GameTestInstance>>>>)(supplier -> supplier);
            this.structureBlockPosFinderWrapper = (UnaryOperator<Supplier<Stream<BlockPos>>>)(supplier -> supplier);
        }
        
        private Builder(final UnaryOperator<Supplier<Stream<Holder.Reference<GameTestInstance>>>> testFinderWrapper, final UnaryOperator<Supplier<Stream<BlockPos>>> structureBlockPosFinderWrapper) {
            this.testFinderWrapper = testFinderWrapper;
            this.structureBlockPosFinderWrapper = structureBlockPosFinderWrapper;
        }
        
        public Builder createMultipleCopies(final int count) {
            return new Builder(createCopies(count), createCopies(count));
        }
        
        private static <Q> UnaryOperator<Supplier<Stream<Q>>> createCopies(final int count) {
            return (UnaryOperator<Supplier<Stream<Q>>>)(supplier -> {
                final LinkedList<Object> list = new LinkedList<Object>();
                final List<Object> list2 = supplier.get().toList();
                for (int i = 0; i < count; ++i) {
                    list.addAll(list2);
                }
                final LinkedList obj;
                Objects.requireNonNull(obj);
                return obj::stream;
            });
        }
        
        private TestFinder build(final CommandSourceStack source, final TestInstanceFinder instanceFinder, final TestPosFinder posFinder) {
            final UnaryOperator<Supplier<Stream<Holder.Reference<GameTestInstance>>>> testFinderWrapper = this.testFinderWrapper;
            Objects.requireNonNull(instanceFinder);
            final Supplier obj = testFinderWrapper.apply(instanceFinder::findTests);
            Objects.requireNonNull(obj);
            final TestInstanceFinder testInstanceFinder = obj::get;
            final UnaryOperator<Supplier<Stream<BlockPos>>> structureBlockPosFinderWrapper = this.structureBlockPosFinderWrapper;
            Objects.requireNonNull(posFinder);
            final Supplier obj2 = structureBlockPosFinderWrapper.apply(posFinder::findTestPos);
            Objects.requireNonNull(obj2);
            return new TestFinder(source, testInstanceFinder, obj2::get);
        }
        
        public TestFinder radius(final CommandContext<CommandSourceStack> context, final int radius) {
            final CommandSourceStack commandSourceStack = context.getSource();
            final BlockPos blockPos = BlockPos.containing(commandSourceStack.getPosition());
            return this.build(commandSourceStack, TestFinder.NO_FUNCTIONS, () -> StructureUtils.findTestBlocks(blockPos, radius, commandSourceStack.getLevel()));
        }
        
        public TestFinder nearest(final CommandContext<CommandSourceStack> context) {
            final CommandSourceStack commandSourceStack = context.getSource();
            final BlockPos blockPos = BlockPos.containing(commandSourceStack.getPosition());
            return this.build(commandSourceStack, TestFinder.NO_FUNCTIONS, () -> StructureUtils.findNearestTest(blockPos, 15, commandSourceStack.getLevel()).stream());
        }
        
        public TestFinder allNearby(final CommandContext<CommandSourceStack> context) {
            final CommandSourceStack commandSourceStack = context.getSource();
            final BlockPos blockPos = BlockPos.containing(commandSourceStack.getPosition());
            return this.build(commandSourceStack, TestFinder.NO_FUNCTIONS, () -> StructureUtils.findTestBlocks(blockPos, 250, commandSourceStack.getLevel()));
        }
        
        public TestFinder lookedAt(final CommandContext<CommandSourceStack> context) {
            final CommandSourceStack commandSourceStack = context.getSource();
            return this.build(commandSourceStack, TestFinder.NO_FUNCTIONS, () -> StructureUtils.lookedAtTestPos(BlockPos.containing(commandSourceStack.getPosition()), commandSourceStack.getPlayer().getCamera(), commandSourceStack.getLevel()));
        }
        
        public TestFinder failedTests(final CommandContext<CommandSourceStack> context, final boolean onlyRequired) {
            return this.build(context.getSource(), () -> FailedTestTracker.getLastFailedTests().filter(reference -> !onlyRequired || reference.value().required()), TestFinder.NO_STRUCTURES);
        }
        
        public TestFinder byResourceSelection(final CommandContext<CommandSourceStack> context, final Collection<Holder.Reference<GameTestInstance>> collection) {
            final CommandSourceStack source = context.getSource();
            Objects.requireNonNull(collection);
            return this.build(source, collection::stream, TestFinder.NO_STRUCTURES);
        }
        
        public TestFinder failedTests(final CommandContext<CommandSourceStack> context) {
            return this.failedTests(context, false);
        }
    }
}
