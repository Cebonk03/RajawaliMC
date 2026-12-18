// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.core.component.DataComponentType;
import java.util.Map;
import com.mojang.serialization.MapCodec;

public class ToggleTooltips extends LootItemConditionalFunction
{
    public static final MapCodec<ToggleTooltips> CODEC;
    private final Map<DataComponentType<?>, Boolean> values;
    
    private ToggleTooltips(final List<LootItemCondition> predicates, final Map<DataComponentType<?>, Boolean> values) {
        super(predicates);
        this.values = values;
    }
    
    @Override
    protected ItemStack run(final ItemStack stack, final LootContext context) {
        stack.update(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT, tooltipDisplay -> {
            this.values.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Map.Entry<DataComponentType<?>, Boolean> entry = iterator.next();
                final boolean value = entry.getValue();
                tooltipDisplay = tooltipDisplay.withHidden(entry.getKey(), !value);
            }
            return tooltipDisplay;
        });
        return stack;
    }
    
    @Override
    public LootItemFunctionType<ToggleTooltips> getType() {
        return LootItemFunctions.TOGGLE_TOOLTIPS;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((App<RecordCodecBuilder.Mu<LootItemConditionalFunction>, Map<DataComponentType<?>, Boolean>>)Codec.unboundedMap(DataComponentType.CODEC, Codec.BOOL).fieldOf("toggles").forGetter(toggleTooltips -> toggleTooltips.values)).apply(instance, ToggleTooltips::new));
    }
}
