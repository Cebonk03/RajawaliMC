// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.ChatFormatting;
import java.util.Locale;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import java.util.Iterator;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeItem;
import java.util.List;
import net.minecraft.util.ARGB;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

record DyedItemColor(int rgb) implements TooltipProvider {
    public static final Codec<DyedItemColor> CODEC;
    public static final StreamCodec<ByteBuf, DyedItemColor> STREAM_CODEC;
    public static final int LEATHER_COLOR = -6265536;
    
    public static int getOrDefault(final ItemStack stack, final int defaultValue) {
        final DyedItemColor dyedItemColor = stack.get((DataComponentType<? extends DyedItemColor>)DataComponents.DYED_COLOR);
        return (dyedItemColor != null) ? ARGB.opaque(dyedItemColor.rgb()) : defaultValue;
    }
    
    public static ItemStack applyDyes(final ItemStack stack, final List<DyeItem> dyes) {
        if (!stack.is(ItemTags.DYEABLE)) {
            return ItemStack.EMPTY;
        }
        final ItemStack itemStack = stack.copyWithCount(1);
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        int i4 = 0;
        int i5 = 0;
        final DyedItemColor dyedItemColor = itemStack.get((DataComponentType<? extends DyedItemColor>)DataComponents.DYED_COLOR);
        if (dyedItemColor != null) {
            final int i6 = ARGB.red(dyedItemColor.rgb());
            final int i7 = ARGB.green(dyedItemColor.rgb());
            final int i8 = ARGB.blue(dyedItemColor.rgb());
            i4 += Math.max(i6, Math.max(i7, i8));
            i += i6;
            i2 += i7;
            i3 += i8;
            ++i5;
        }
        for (final DyeItem dyeItem : dyes) {
            final int i8 = dyeItem.getDyeColor().getTextureDiffuseColor();
            final int i9 = ARGB.red(i8);
            final int i10 = ARGB.green(i8);
            final int i11 = ARGB.blue(i8);
            i4 += Math.max(i9, Math.max(i10, i11));
            i += i9;
            i2 += i10;
            i3 += i11;
            ++i5;
        }
        int i6 = i / i5;
        int i7 = i2 / i5;
        int i8 = i3 / i5;
        final float f = i4 / (float)i5;
        final float f2 = (float)Math.max(i6, Math.max(i7, i8));
        i6 = (int)(i6 * f / f2);
        i7 = (int)(i7 * f / f2);
        i8 = (int)(i8 * f / f2);
        final int i11 = ARGB.color(0, i6, i7, i8);
        itemStack.set(DataComponents.DYED_COLOR, new DyedItemColor(i11));
        return itemStack;
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        if (flag.isAdvanced()) {
            tooltipAdder.accept(Component.translatable("item.color", String.format(Locale.ROOT, "#%06X", this.rgb)).withStyle(ChatFormatting.GRAY));
        }
        else {
            tooltipAdder.accept(Component.translatable("item.dyed").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
    }
    
    static {
        CODEC = ExtraCodecs.RGB_COLOR_CODEC.xmap((Function<? super Integer, ? extends DyedItemColor>)DyedItemColor::new, (Function<? super DyedItemColor, ? extends Integer>)DyedItemColor::rgb);
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Integer>)ByteBufCodecs.INT, DyedItemColor::rgb, DyedItemColor::new);
    }
}
