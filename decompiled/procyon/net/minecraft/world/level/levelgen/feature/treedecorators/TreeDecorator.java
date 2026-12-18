// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.treedecorators;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.function.Predicate;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import java.util.Comparator;
import net.minecraft.core.Vec3i;
import java.util.Collection;
import java.util.Set;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.function.BiConsumer;
import net.minecraft.world.level.LevelSimulatedReader;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.Codec;

public abstract class TreeDecorator
{
    public static final Codec<TreeDecorator> CODEC;
    
    protected abstract TreeDecoratorType<?> type();
    
    public abstract void place(final Context p0);
    
    static {
        CODEC = BuiltInRegistries.TREE_DECORATOR_TYPE.byNameCodec().dispatch((Function<? super TreeDecorator, ? extends TreeDecoratorType<?>>)TreeDecorator::type, (Function<? super TreeDecoratorType<?>, ? extends MapCodec<? extends TreeDecorator>>)TreeDecoratorType::codec);
    }
    
    public static final class Context
    {
        private final LevelSimulatedReader level;
        private final BiConsumer<BlockPos, BlockState> decorationSetter;
        private final RandomSource random;
        private final ObjectArrayList<BlockPos> logs;
        private final ObjectArrayList<BlockPos> leaves;
        private final ObjectArrayList<BlockPos> roots;
        
        public Context(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> decorationSetter, final RandomSource random, final Set<BlockPos> logs, final Set<BlockPos> leaves, final Set<BlockPos> roots) {
            this.level = level;
            this.decorationSetter = decorationSetter;
            this.random = random;
            this.roots = new ObjectArrayList<BlockPos>(roots);
            this.logs = new ObjectArrayList<BlockPos>(logs);
            this.leaves = new ObjectArrayList<BlockPos>(leaves);
            this.logs.sort(Comparator.comparingInt(Vec3i::getY));
            this.leaves.sort(Comparator.comparingInt(Vec3i::getY));
            this.roots.sort(Comparator.comparingInt(Vec3i::getY));
        }
        
        public void placeVine(final BlockPos pos, final BooleanProperty sideProperty) {
            this.setBlock(pos, ((StateHolder<O, BlockState>)Blocks.VINE.defaultBlockState()).setValue((Property<Comparable>)sideProperty, true));
        }
        
        public void setBlock(final BlockPos pos, final BlockState state) {
            this.decorationSetter.accept(pos, state);
        }
        
        public boolean isAir(final BlockPos pos) {
            return this.level.isStateAtPosition(pos, BlockBehaviour.BlockStateBase::isAir);
        }
        
        public boolean checkBlock(final BlockPos pos, final Predicate<BlockState> predicate) {
            return this.level.isStateAtPosition(pos, predicate);
        }
        
        public LevelSimulatedReader level() {
            return this.level;
        }
        
        public RandomSource random() {
            return this.random;
        }
        
        public ObjectArrayList<BlockPos> logs() {
            return this.logs;
        }
        
        public ObjectArrayList<BlockPos> leaves() {
            return this.leaves;
        }
        
        public ObjectArrayList<BlockPos> roots() {
            return this.roots;
        }
    }
}
