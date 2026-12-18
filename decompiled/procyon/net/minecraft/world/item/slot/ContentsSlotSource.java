// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.slot;

import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulators;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulator;
import com.mojang.serialization.MapCodec;

public class ContentsSlotSource extends TransformedSlotSource
{
    public static final MapCodec<ContentsSlotSource> MAP_CODEC;
    private final ContainerComponentManipulator<?> component;
    
    private ContentsSlotSource(final SlotSource slotSource, final ContainerComponentManipulator<?> component) {
        super(slotSource);
        this.component = component;
    }
    
    @Override
    public MapCodec<ContentsSlotSource> codec() {
        return ContentsSlotSource.MAP_CODEC;
    }
    
    @Override
    protected SlotCollection transform(final SlotCollection slots) {
        final ContainerComponentManipulator<?> component = this.component;
        Objects.requireNonNull(component);
        return slots.flatMap(component::getSlots);
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> TransformedSlotSource.commonFields((RecordCodecBuilder.Instance<TransformedSlotSource>)instance).and((App<RecordCodecBuilder.Mu<TransformedSlotSource>, ContainerComponentManipulator<?>>)ContainerComponentManipulators.CODEC.fieldOf("component").forGetter(contentsSlotSource -> contentsSlotSource.component)).apply(instance, ContentsSlotSource::new));
    }
}
