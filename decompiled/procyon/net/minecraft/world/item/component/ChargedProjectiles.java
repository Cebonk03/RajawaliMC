// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import java.util.Iterator;
import net.minecraft.world.item.Item;
import java.util.Collection;
import com.google.common.base.Function;
import com.google.common.collect.Lists;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public final class ChargedProjectiles implements TooltipProvider
{
    public static final ChargedProjectiles EMPTY;
    public static final Codec<ChargedProjectiles> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ChargedProjectiles> STREAM_CODEC;
    private final List<ItemStack> items;
    
    private ChargedProjectiles(final List<ItemStack> items) {
        this.items = items;
    }
    
    public static ChargedProjectiles of(final ItemStack stack) {
        return new ChargedProjectiles(List.of(stack.copy()));
    }
    
    public static ChargedProjectiles of(final List<ItemStack> stack) {
        return new ChargedProjectiles(List.copyOf((Collection<? extends ItemStack>)Lists.transform(stack, (Function<? super ItemStack, ?>)ItemStack::copy)));
    }
    
    public boolean contains(final Item item) {
        for (final ItemStack itemStack : this.items) {
            if (itemStack.is(item)) {
                return true;
            }
        }
        return false;
    }
    
    public List<ItemStack> getItems() {
        return Lists.transform(this.items, (Function<? super ItemStack, ? extends ItemStack>)ItemStack::copy);
    }
    
    public boolean isEmpty() {
        return this.items.isEmpty();
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final ChargedProjectiles chargedProjectiles) {
                if (ItemStack.listMatches(this.items, chargedProjectiles.items)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return ItemStack.hashStackList(this.items);
    }
    
    @Override
    public String toString() {
        return "ChargedProjectiles[items=" + String.valueOf(this.items);
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        ItemStack itemStack = null;
        int i = 0;
        for (final ItemStack itemStack2 : this.items) {
            if (itemStack == null) {
                itemStack = itemStack2;
                i = 1;
            }
            else if (ItemStack.matches(itemStack, itemStack2)) {
                ++i;
            }
            else {
                addProjectileTooltip(context, tooltipAdder, itemStack, i);
                itemStack = itemStack2;
                i = 1;
            }
        }
        if (itemStack != null) {
            addProjectileTooltip(context, tooltipAdder, itemStack, i);
        }
    }
    
    private static void addProjectileTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final ItemStack stack, final int count) {
        if (count == 1) {
            tooltipAdder.accept(Component.translatable("item.minecraft.crossbow.projectile.single", stack.getDisplayName()));
        }
        else {
            tooltipAdder.accept(Component.translatable("item.minecraft.crossbow.projectile.multiple", count, stack.getDisplayName()));
        }
        final TooltipDisplay tooltipDisplay = stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        stack.addDetailsToTooltip(context, tooltipDisplay, null, TooltipFlag.NORMAL, component -> tooltipAdder.accept(Component.literal("  ").append(component).withStyle(ChatFormatting.GRAY)));
    }
    
    static {
        EMPTY = new ChargedProjectiles(List.of());
        CODEC = ItemStack.CODEC.listOf().xmap((java.util.function.Function<? super List<ItemStack>, ? extends ChargedProjectiles>)ChargedProjectiles::new, chargedProjectiles -> chargedProjectiles.items);
        STREAM_CODEC = ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()).apply(ByteBufCodecs::increaseDepth).map((java.util.function.Function<? super Object, ? extends ChargedProjectiles>)ChargedProjectiles::new, chargedProjectiles -> chargedProjectiles.items);
    }
}
