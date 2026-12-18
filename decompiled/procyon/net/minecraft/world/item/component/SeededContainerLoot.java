// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;

record SeededContainerLoot(ResourceKey<LootTable> lootTable, long seed) implements TooltipProvider {
    private static final Component UNKNOWN_CONTENTS;
    public static final Codec<SeededContainerLoot> CODEC;
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        tooltipAdder.accept(SeededContainerLoot.UNKNOWN_CONTENTS);
    }
    
    static {
        UNKNOWN_CONTENTS = Component.translatable("item.container.loot_table.unknown");
        CODEC = RecordCodecBuilder.create(instance -> instance.group(LootTable.KEY_CODEC.fieldOf("loot_table").forGetter(SeededContainerLoot::lootTable), Codec.LONG.optionalFieldOf("seed", 0L).forGetter(SeededContainerLoot::seed)).apply(instance, SeededContainerLoot::new));
    }
}
