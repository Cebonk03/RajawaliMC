// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.Consumer;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableBiMap;
import java.util.Objects;
import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import java.util.function.Function;
import org.apache.commons.lang3.function.TriFunction;

record WeatheringCopperBlocks(Block unaffected, Block exposed, Block weathered, Block oxidized, Block waxed, Block waxedExposed, Block waxedWeathered, Block waxedOxidized) {
    public static <WaxedBlock extends Block, WeatheringBlock extends Block & WeatheringCopper> WeatheringCopperBlocks create(final String name, final TriFunction<String, Function<BlockBehaviour.Properties, Block>, BlockBehaviour.Properties, Block> register, final Function<BlockBehaviour.Properties, WaxedBlock> block, final BiFunction<WeatheringCopper.WeatherState, BlockBehaviour.Properties, WeatheringBlock> weatheringBlock, final Function<WeatheringCopper.WeatherState, BlockBehaviour.Properties> properties) {
        final Block unaffected = register.apply(name, properties1 -> weatheringBlock.apply(WeatheringCopper.WeatherState.UNAFFECTED, properties1), (BlockBehaviour.Properties)properties.apply(WeatheringCopper.WeatherState.UNAFFECTED));
        final Block exposed = register.apply("exposed_" + name, properties1 -> weatheringBlock.apply(WeatheringCopper.WeatherState.EXPOSED, properties1), (BlockBehaviour.Properties)properties.apply(WeatheringCopper.WeatherState.EXPOSED));
        final Block weathered = register.apply("weathered_" + name, properties1 -> weatheringBlock.apply(WeatheringCopper.WeatherState.WEATHERED, properties1), (BlockBehaviour.Properties)properties.apply(WeatheringCopper.WeatherState.WEATHERED));
        final Block oxidized = register.apply("oxidized_" + name, properties1 -> weatheringBlock.apply(WeatheringCopper.WeatherState.OXIDIZED, properties1), (BlockBehaviour.Properties)properties.apply(WeatheringCopper.WeatherState.OXIDIZED));
        final String s = "waxed_" + name;
        Objects.requireNonNull(block);
        final Block waxed = register.apply(s, block::apply, properties.apply(WeatheringCopper.WeatherState.UNAFFECTED));
        final String s2 = "waxed_exposed_" + name;
        Objects.requireNonNull(block);
        final Block waxedExposed = register.apply(s2, block::apply, properties.apply(WeatheringCopper.WeatherState.EXPOSED));
        final String s3 = "waxed_weathered_" + name;
        Objects.requireNonNull(block);
        final Block waxedWeathered = register.apply(s3, block::apply, properties.apply(WeatheringCopper.WeatherState.WEATHERED));
        final String s4 = "waxed_oxidized_" + name;
        Objects.requireNonNull(block);
        return new WeatheringCopperBlocks(unaffected, exposed, weathered, oxidized, waxed, waxedExposed, waxedWeathered, register.apply(s4, block::apply, properties.apply(WeatheringCopper.WeatherState.OXIDIZED)));
    }
    
    public ImmutableBiMap<Block, Block> weatheringMapping() {
        return ImmutableBiMap.of(this.unaffected, this.exposed, this.exposed, this.weathered, this.weathered, this.oxidized);
    }
    
    public ImmutableBiMap<Block, Block> waxedMapping() {
        return ImmutableBiMap.of(this.unaffected, this.waxed, this.exposed, this.waxedExposed, this.weathered, this.waxedWeathered, this.oxidized, this.waxedOxidized);
    }
    
    public ImmutableList<Block> asList() {
        return ImmutableList.of(this.unaffected, this.waxed, this.exposed, this.waxedExposed, this.weathered, this.waxedWeathered, this.oxidized, this.waxedOxidized);
    }
    
    public void forEach(final Consumer<Block> action) {
        action.accept(this.unaffected);
        action.accept(this.exposed);
        action.accept(this.weathered);
        action.accept(this.oxidized);
        action.accept(this.waxed);
        action.accept(this.waxedExposed);
        action.accept(this.waxedWeathered);
        action.accept(this.waxedOxidized);
    }
}
