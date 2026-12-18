/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType;
import org.jspecify.annotations.Nullable;

public class RandomizedIntStateProvider
extends BlockStateProvider {
    public static final MapCodec<RandomizedIntStateProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)BlockStateProvider.CODEC.fieldOf("source")).forGetter(provider -> provider.source), ((MapCodec)Codec.STRING.fieldOf("property")).forGetter(provider -> provider.propertyName), ((MapCodec)IntProvider.CODEC.fieldOf("values")).forGetter(provider -> provider.values)).apply((Applicative<RandomizedIntStateProvider, ?>)instance, RandomizedIntStateProvider::new));
    private final BlockStateProvider source;
    private final String propertyName;
    private @Nullable IntegerProperty property;
    private final IntProvider values;
    private static transient /* synthetic */ String HdCGcVYRqA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public RandomizedIntStateProvider(BlockStateProvider source, IntegerProperty property, IntProvider values) {
        this.source = source;
        this.property = property;
        this.propertyName = property.getName();
        this.values = values;
        List<Integer> possibleValues = property.getPossibleValues();
        for (int value = values.getMinValue(); value <= values.getMaxValue(); ++value) {
            if (possibleValues.contains(value)) continue;
            throw new IllegalArgumentException("Property value out of range: " + property.getName() + ": " + value);
        }
    }

    public RandomizedIntStateProvider(BlockStateProvider source, String propertyName, IntProvider values) {
        this.source = source;
        this.propertyName = propertyName;
        this.values = values;
    }

    @Override
    protected BlockStateProviderType<?> type() {
        return BlockStateProviderType.RANDOMIZED_INT_STATE_PROVIDER;
    }

    @Override
    public BlockState getState(RandomSource random, BlockPos pos) {
        BlockState state = this.source.getState(random, pos);
        if (this.property == null || !state.hasProperty(this.property)) {
            IntegerProperty integerProperty = RandomizedIntStateProvider.findProperty(state, this.propertyName);
            if (integerProperty == null) {
                return state;
            }
            this.property = integerProperty;
        }
        return (BlockState)state.setValue(this.property, this.values.sample(random));
    }

    private static @Nullable IntegerProperty findProperty(BlockState state, String propertyName) {
        Collection<Property<?>> properties = state.getProperties();
        Optional<IntegerProperty> optional = properties.stream().filter(property -> property.getName().equals(propertyName)).filter(property -> property instanceof IntegerProperty).map(property -> (IntegerProperty)property).findAny();
        return optional.orElse(null);
    }
}

