// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import net.minecraft.util.Util;
import com.google.common.collect.Lists;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import java.util.List;

record ItemLore(List<Component> lines, List<Component> styledLines) implements TooltipProvider {
    public static final ItemLore EMPTY;
    public static final int MAX_LINES = 256;
    private static final Style LORE_STYLE;
    public static final Codec<ItemLore> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemLore> STREAM_CODEC;
    
    public ItemLore(final List<Component> lines) {
        this(lines, Lists.transform(lines, component -> ComponentUtils.mergeStyles(component, ItemLore.LORE_STYLE)));
    }
    
    public ItemLore {
        if (lines.size() > 256) {
            throw new IllegalArgumentException("Got " + lines.size() + " lines, but maximum is 256");
        }
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj != this) {
            if (obj instanceof final ItemLore lore) {
                if (lore.lines.equals(this.lines) && lore.styledLines.equals(this.styledLines)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        int result = this.lines.hashCode();
        result = 31 * result + this.styledLines.hashCode();
        return result;
    }
    
    public ItemLore withLineAdded(final Component lines) {
        return new ItemLore(Util.copyAndAdd(this.lines, lines));
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        this.styledLines.forEach(tooltipAdder);
    }
    
    static {
        EMPTY = new ItemLore(List.of());
        LORE_STYLE = Style.EMPTY.withColor(ChatFormatting.DARK_PURPLE).withItalic(true);
        CODEC = ComponentSerialization.CODEC.sizeLimitedListOf(256).xmap((Function<? super List<Component>, ? extends ItemLore>)ItemLore::new, (Function<? super ItemLore, ? extends List<Component>>)ItemLore::lines);
        STREAM_CODEC = ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list(256)).map((Function<? super List<Component>, ? extends ItemLore>)ItemLore::new, (Function<? super ItemLore, ? extends List<Component>>)ItemLore::lines);
    }
}
