// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.util.ByIdMap;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.List;
import java.util.function.Function;
import java.util.ArrayList;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.world.item.DyeColor;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntList;

record FireworkExplosion(Shape shape, IntList colors, IntList fadeColors, boolean hasTrail, boolean hasTwinkle) implements TooltipProvider {
    public static final FireworkExplosion DEFAULT;
    public static final Codec<IntList> COLOR_LIST_CODEC;
    public static final Codec<FireworkExplosion> CODEC;
    private static final StreamCodec<ByteBuf, IntList> COLOR_LIST_STREAM_CODEC;
    public static final StreamCodec<ByteBuf, FireworkExplosion> STREAM_CODEC;
    private static final Component CUSTOM_COLOR_NAME;
    
    @Override
    public boolean equals(final Object obj) {
        if (this != obj) {
            if (obj instanceof final FireworkExplosion fireworks) {
                if (this.hasTrail == fireworks.hasTrail && this.hasTwinkle == fireworks.hasTwinkle && this.shape.equals(fireworks.shape) && this.colors.equals(fireworks.colors) && this.fadeColors.equals(fireworks.fadeColors)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.shape.hashCode() * 31 + this.colors.hashCode() * 31 + this.fadeColors.hashCode() * 31 + Boolean.hashCode(this.hasTrail) * 31 + Boolean.hashCode(this.hasTwinkle);
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        tooltipAdder.accept(this.shape.getName().withStyle(ChatFormatting.GRAY));
        this.addAdditionalTooltip(tooltipAdder);
    }
    
    public void addAdditionalTooltip(final Consumer<Component> tooltipAdder) {
        if (!this.colors.isEmpty()) {
            tooltipAdder.accept(appendColors(Component.empty().withStyle(ChatFormatting.GRAY), this.colors));
        }
        if (!this.fadeColors.isEmpty()) {
            tooltipAdder.accept(appendColors(Component.translatable("item.minecraft.firework_star.fade_to").append(CommonComponents.SPACE).withStyle(ChatFormatting.GRAY), this.fadeColors));
        }
        if (this.hasTrail) {
            tooltipAdder.accept(Component.translatable("item.minecraft.firework_star.trail").withStyle(ChatFormatting.GRAY));
        }
        if (this.hasTwinkle) {
            tooltipAdder.accept(Component.translatable("item.minecraft.firework_star.flicker").withStyle(ChatFormatting.GRAY));
        }
    }
    
    private static Component appendColors(final MutableComponent component, final IntList colors) {
        for (int i = 0; i < colors.size(); ++i) {
            if (i > 0) {
                component.append(", ");
            }
            component.append(getColorName(colors.getInt(i)));
        }
        return component;
    }
    
    private static Component getColorName(final int id) {
        final DyeColor dyeColor = DyeColor.byFireworkColor(id);
        return (dyeColor == null) ? FireworkExplosion.CUSTOM_COLOR_NAME : Component.translatable("item.minecraft.firework_star." + dyeColor.getName());
    }
    
    public FireworkExplosion withFadeColors(final IntList fadeColors) {
        return new FireworkExplosion(this.shape, this.colors, new IntArrayList(fadeColors), this.hasTrail, this.hasTwinkle);
    }
    
    static {
        DEFAULT = new FireworkExplosion(Shape.SMALL_BALL, IntList.of(), IntList.of(), false, false);
        COLOR_LIST_CODEC = Codec.INT.listOf().xmap((Function<? super List<Object>, ? extends IntList>)IntArrayList::new, (Function<? super IntList, ? extends List<Object>>)ArrayList::new);
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Shape.CODEC.fieldOf("shape").forGetter(FireworkExplosion::shape), FireworkExplosion.COLOR_LIST_CODEC.optionalFieldOf("colors", IntList.of()).forGetter(FireworkExplosion::colors), FireworkExplosion.COLOR_LIST_CODEC.optionalFieldOf("fade_colors", IntList.of()).forGetter(FireworkExplosion::fadeColors), Codec.BOOL.optionalFieldOf("has_trail", false).forGetter(FireworkExplosion::hasTrail), Codec.BOOL.optionalFieldOf("has_twinkle", false).forGetter(FireworkExplosion::hasTwinkle)).apply(instance, FireworkExplosion::new));
        COLOR_LIST_STREAM_CODEC = ByteBufCodecs.INT.apply(ByteBufCodecs.list()).map((Function<? super List<Integer>, ? extends IntList>)IntArrayList::new, (Function<? super IntList, ? extends List<Integer>>)ArrayList::new);
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Shape>)Shape.STREAM_CODEC, FireworkExplosion::shape, (StreamCodec<? super ByteBuf, IntList>)FireworkExplosion.COLOR_LIST_STREAM_CODEC, FireworkExplosion::colors, (StreamCodec<? super ByteBuf, IntList>)FireworkExplosion.COLOR_LIST_STREAM_CODEC, FireworkExplosion::fadeColors, (StreamCodec<? super ByteBuf, Boolean>)ByteBufCodecs.BOOL, FireworkExplosion::hasTrail, (StreamCodec<? super ByteBuf, Boolean>)ByteBufCodecs.BOOL, FireworkExplosion::hasTwinkle, FireworkExplosion::new);
        CUSTOM_COLOR_NAME = Component.translatable("item.minecraft.firework_star.custom_color");
    }
    
    public enum Shape implements StringRepresentable
    {
        SMALL_BALL(0, "small_ball"), 
        LARGE_BALL(1, "large_ball"), 
        STAR(2, "star"), 
        CREEPER(3, "creeper"), 
        BURST(4, "burst");
        
        private static final IntFunction<Shape> BY_ID;
        public static final StreamCodec<ByteBuf, Shape> STREAM_CODEC;
        public static final Codec<Shape> CODEC;
        private final int id;
        private final String name;
        
        private Shape(final int id, final String name) {
            this.id = id;
            this.name = name;
        }
        
        public MutableComponent getName() {
            return Component.translatable("item.minecraft.firework_star.shape." + this.name);
        }
        
        public int getId() {
            return this.id;
        }
        
        public static Shape byId(final int id) {
            return Shape.BY_ID.apply(id);
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            BY_ID = ByIdMap.continuous(Shape::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
            STREAM_CODEC = ByteBufCodecs.idMapper(Shape.BY_ID, Shape::getId);
            CODEC = StringRepresentable.fromValues(Shape::values);
        }
    }
}
