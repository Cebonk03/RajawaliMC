// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.stateproviders;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import java.util.Collection;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class RandomizedIntStateProvider extends BlockStateProvider
{
    public static final MapCodec<RandomizedIntStateProvider> CODEC;
    private final BlockStateProvider source;
    private final String propertyName;
    private IntegerProperty property;
    private final IntProvider values;
    
    public RandomizedIntStateProvider(final BlockStateProvider source, final IntegerProperty property, final IntProvider values) {
        this.source = source;
        this.property = property;
        this.propertyName = property.getName();
        this.values = values;
        final Collection<Integer> possibleValues = property.getPossibleValues();
        for (int value = values.getMinValue(); value <= values.getMaxValue(); ++value) {
            if (!possibleValues.contains(value)) {
                throw new IllegalArgumentException("Property value out of range: " + property.getName() + ": " + value);
            }
        }
    }
    
    public RandomizedIntStateProvider(final BlockStateProvider source, final String propertyName, final IntProvider values) {
        this.source = source;
        this.propertyName = propertyName;
        this.values = values;
    }
    
    @Override
    protected BlockStateProviderType<?> type() {
        return BlockStateProviderType.RANDOMIZED_INT_STATE_PROVIDER;
    }
    
    @Override
    public BlockState getState(final RandomSource random, final BlockPos pos) {
        final BlockState state = this.source.getState(random, pos);
        if (this.property == null || !state.hasProperty(this.property)) {
            final IntegerProperty integerProperty = findProperty(state, this.propertyName);
            if (integerProperty == null) {
                return state;
            }
            this.property = integerProperty;
        }
        return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)this.property, this.values.sample(random));
    }
    
    private static IntegerProperty findProperty(final BlockState state, final String propertyName) {
        final Collection<Property<?>> properties = state.getProperties();
        final Optional<IntegerProperty> optional = properties.stream().filter(property -> property.getName().equals(propertyName)).filter(property -> property instanceof IntegerProperty).map(property -> property).findAny();
        return optional.orElse(null);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BlockStateProvider.CODEC.fieldOf("source").forGetter(provider -> provider.source), Codec.STRING.fieldOf("property").forGetter(provider -> provider.propertyName), IntProvider.CODEC.fieldOf("values").forGetter(provider -> provider.values)).apply(instance, RandomizedIntStateProvider::new));
    }
}
