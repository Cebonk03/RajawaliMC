// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.world.item.Items;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.Item;
import java.util.Optional;
import net.minecraft.world.item.component.TooltipProvider;

record PotDecorations(Optional<Item> back, Optional<Item> left, Optional<Item> right, Optional<Item> front) implements TooltipProvider {
    public static final PotDecorations EMPTY;
    public static final Codec<PotDecorations> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, PotDecorations> STREAM_CODEC;
    
    private PotDecorations(final List<Item> decorations) {
        this(getItem(decorations, 0), getItem(decorations, 1), getItem(decorations, 2), getItem(decorations, 3));
    }
    
    public PotDecorations(final Item back, final Item left, final Item right, final Item front) {
        this(List.of(back, left, right, front));
    }
    
    private static Optional<Item> getItem(final List<Item> decorations, final int index) {
        if (index >= decorations.size()) {
            return Optional.empty();
        }
        final Item item = decorations.get(index);
        return (item == Items.BRICK) ? Optional.empty() : Optional.of(item);
    }
    
    public List<Item> ordered() {
        return Stream.of((Optional[])new Optional[] { this.back, this.left, this.right, this.front }).map(optional -> optional.orElse(Items.BRICK)).toList();
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        if (!this.equals(PotDecorations.EMPTY)) {
            tooltipAdder.accept(CommonComponents.EMPTY);
            addSideDetailsToTooltip(tooltipAdder, this.front);
            addSideDetailsToTooltip(tooltipAdder, this.left);
            addSideDetailsToTooltip(tooltipAdder, this.right);
            addSideDetailsToTooltip(tooltipAdder, this.back);
        }
    }
    
    private static void addSideDetailsToTooltip(final Consumer<Component> tooltipAdder, final Optional<Item> item) {
        tooltipAdder.accept(new ItemStack(item.orElse(Items.BRICK), 1).getHoverName().plainCopy().withStyle(ChatFormatting.GRAY));
    }
    
    static {
        EMPTY = new PotDecorations(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        CODEC = BuiltInRegistries.ITEM.byNameCodec().sizeLimitedListOf(4).xmap((Function<? super List<Object>, ? extends PotDecorations>)PotDecorations::new, (Function<? super PotDecorations, ? extends List<Object>>)PotDecorations::ordered);
        STREAM_CODEC = ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.ITEM).apply(ByteBufCodecs.list(4)).map((Function<? super List<Object>, ? extends PotDecorations>)PotDecorations::new, (Function<? super PotDecorations, ? extends List<Object>>)PotDecorations::ordered);
    }
}
