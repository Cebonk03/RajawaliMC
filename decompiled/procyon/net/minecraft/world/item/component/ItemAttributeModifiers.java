// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function4;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ByIdMap;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.entity.player.Player;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import net.minecraft.world.entity.EquipmentSlot;
import java.util.function.BiConsumer;
import org.apache.commons.lang3.function.TriConsumer;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.core.Holder;
import java.text.DecimalFormat;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.List;

record ItemAttributeModifiers(List<Entry> modifiers) {
    public static final ItemAttributeModifiers EMPTY;
    public static final Codec<ItemAttributeModifiers> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemAttributeModifiers> STREAM_CODEC;
    public static final DecimalFormat ATTRIBUTE_MODIFIER_FORMAT;
    
    @Override
    public boolean equals(final Object obj) {
        if (obj != this) {
            if (obj instanceof final ItemAttributeModifiers attributeModifiers) {
                if (attributeModifiers.modifiers.equals(this.modifiers)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public ItemAttributeModifiers withModifierAdded(final Holder<Attribute> attribute, final AttributeModifier modifier, final EquipmentSlotGroup slot) {
        final ImmutableList.Builder<Entry> builder = ImmutableList.builderWithExpectedSize(this.modifiers.size() + 1);
        for (int itr = 0, len = this.modifiers.size(); itr < len; ++itr) {
            final Entry entry = this.modifiers.get(itr);
            if (!entry.matches(attribute, modifier.id())) {
                builder.add(entry);
            }
        }
        builder.add(new Entry(attribute, modifier, slot));
        return new ItemAttributeModifiers(builder.build());
    }
    
    public void forEach(final EquipmentSlotGroup slot, final TriConsumer<Holder<Attribute>, AttributeModifier, Display> action) {
        for (int itr = 0, len = this.modifiers.size(); itr < len; ++itr) {
            final Entry entry = this.modifiers.get(itr);
            if (entry.slot.equals(slot)) {
                action.accept(entry.attribute, entry.modifier, entry.display);
            }
        }
    }
    
    public void forEach(final EquipmentSlotGroup slotGroup, final BiConsumer<Holder<Attribute>, AttributeModifier> action) {
        for (int itr = 0, len = this.modifiers.size(); itr < len; ++itr) {
            final Entry entry = this.modifiers.get(itr);
            if (entry.slot.equals(slotGroup)) {
                action.accept(entry.attribute, entry.modifier);
            }
        }
    }
    
    public void forEach(final EquipmentSlot slot, final BiConsumer<Holder<Attribute>, AttributeModifier> action) {
        for (int itr = 0, len = this.modifiers.size(); itr < len; ++itr) {
            final Entry entry = this.modifiers.get(itr);
            if (entry.slot.test(slot)) {
                action.accept(entry.attribute, entry.modifier);
            }
        }
    }
    
    public double compute(final Holder<Attribute> attribute, final double baseValue, final EquipmentSlot slot) {
        double d = baseValue;
        for (int itr = 0, len = this.modifiers.size(); itr < len; ++itr) {
            final Entry entry = this.modifiers.get(itr);
            if (entry.slot.test(slot) && entry.attribute == attribute) {
                final double amount = entry.modifier.amount();
                final double n = d;
                d = n + switch (entry.modifier.operation()) {
                    default -> throw new MatchException(null, null);
                    case ADD_VALUE -> amount;
                    case ADD_MULTIPLIED_BASE -> amount * baseValue;
                    case ADD_MULTIPLIED_TOTAL -> amount * d;
                };
            }
        }
        return d;
    }
    
    static {
        EMPTY = new ItemAttributeModifiers(List.of());
        CODEC = Entry.CODEC.listOf().xmap((Function<? super List<Entry>, ? extends ItemAttributeModifiers>)ItemAttributeModifiers::new, (Function<? super ItemAttributeModifiers, ? extends List<Entry>>)ItemAttributeModifiers::modifiers);
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, List>)Entry.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, Entry, T1>)ByteBufCodecs.list()), ItemAttributeModifiers::modifiers, ItemAttributeModifiers::new);
        ATTRIBUTE_MODIFIER_FORMAT = new DecimalFormat("#.##", DecimalFormatSymbols.getInstance(Locale.ROOT));
    }
    
    public static class Builder
    {
        private final ImmutableList.Builder<Entry> entries;
        
        Builder() {
            this.entries = ImmutableList.builder();
        }
        
        public Builder add(final Holder<Attribute> attribute, final AttributeModifier modifier, final EquipmentSlotGroup slot) {
            this.entries.add(new Entry(attribute, modifier, slot));
            return this;
        }
        
        public Builder add(final Holder<Attribute> attribute, final AttributeModifier modifier, final EquipmentSlotGroup slot, final Display display) {
            this.entries.add(new Entry(attribute, modifier, slot, display));
            return this;
        }
        
        public ItemAttributeModifiers build() {
            return new ItemAttributeModifiers(this.entries.build());
        }
    }
    
    public interface Display
    {
        public static final Codec<Display> CODEC = Type.CODEC.dispatch("type", (Function<? super Display, ? extends Type>)Display::type, type -> type.codec);
        public static final StreamCodec<RegistryFriendlyByteBuf, Display> STREAM_CODEC = Type.STREAM_CODEC.cast().dispatch((Function<? super Display, ? extends Type>)Display::type, (Function<? super Type, ? extends StreamCodec<? super RegistryFriendlyByteBuf, ? extends Display>>)Type::streamCodec);
        
        default Display attributeModifiers() {
            return Default.INSTANCE;
        }
        
        default Display hidden() {
            return Hidden.INSTANCE;
        }
        
        default Display override(final Component component) {
            return new OverrideText(component);
        }
        
        Type type();
        
        void apply(final Consumer<Component> p0, final Player p1, final Holder<Attribute> p2, final AttributeModifier p3);
        
        record Default() implements Display {
            static final Default INSTANCE;
            static final MapCodec<Default> CODEC;
            static final StreamCodec<RegistryFriendlyByteBuf, Default> STREAM_CODEC;
            
            @Override
            public Type type() {
                return Type.DEFAULT;
            }
            
            @Override
            public void apply(final Consumer<Component> output, final Player player, final Holder<Attribute> attribute, final AttributeModifier modifier) {
                double amount = modifier.amount();
                boolean flag = false;
                if (player != null) {
                    if (modifier.is(Item.BASE_ATTACK_DAMAGE_ID)) {
                        amount += player.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
                        flag = true;
                    }
                    else if (modifier.is(Item.BASE_ATTACK_SPEED_ID)) {
                        amount += player.getAttributeBaseValue(Attributes.ATTACK_SPEED);
                        flag = true;
                    }
                }
                double d;
                if (modifier.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_BASE || modifier.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
                    d = amount * 100.0;
                }
                else if (attribute.is(Attributes.KNOCKBACK_RESISTANCE)) {
                    d = amount * 10.0;
                }
                else {
                    d = amount;
                }
                if (flag) {
                    output.accept(CommonComponents.space().append(Component.translatable("attribute.modifier.equals." + modifier.operation().id(), ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(d), Component.translatable(attribute.value().getDescriptionId()))).withStyle(ChatFormatting.DARK_GREEN));
                }
                else if (amount > 0.0) {
                    output.accept(Component.translatable("attribute.modifier.plus." + modifier.operation().id(), ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(d), Component.translatable(attribute.value().getDescriptionId())).withStyle(attribute.value().getStyle(true)));
                }
                else if (amount < 0.0) {
                    output.accept(Component.translatable("attribute.modifier.take." + modifier.operation().id(), ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(-d), Component.translatable(attribute.value().getDescriptionId())).withStyle(attribute.value().getStyle(false)));
                }
            }
            
            static {
                INSTANCE = new Default();
                CODEC = MapCodec.unit(Default.INSTANCE);
                STREAM_CODEC = StreamCodec.unit(Default.INSTANCE);
            }
        }
        
        record Hidden() implements Display {
            static final Hidden INSTANCE;
            static final MapCodec<Hidden> CODEC;
            static final StreamCodec<RegistryFriendlyByteBuf, Hidden> STREAM_CODEC;
            
            @Override
            public Type type() {
                return Type.HIDDEN;
            }
            
            @Override
            public void apply(final Consumer<Component> output, final Player player, final Holder<Attribute> attribute, final AttributeModifier modifier) {
            }
            
            static {
                INSTANCE = new Hidden();
                CODEC = MapCodec.unit(Hidden.INSTANCE);
                STREAM_CODEC = StreamCodec.unit(Hidden.INSTANCE);
            }
        }
        
        record OverrideText(Component component) implements Display {
            static final MapCodec<OverrideText> CODEC;
            static final StreamCodec<RegistryFriendlyByteBuf, OverrideText> STREAM_CODEC;
            
            @Override
            public Type type() {
                return Type.OVERRIDE;
            }
            
            @Override
            public void apply(final Consumer<Component> output, final Player player, final Holder<Attribute> attribute, final AttributeModifier modifier) {
                output.accept(this.component);
            }
            
            static {
                CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ComponentSerialization.CODEC.fieldOf("value").forGetter(OverrideText::component)).apply(instance, OverrideText::new));
                STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Component>)ComponentSerialization.STREAM_CODEC, OverrideText::component, OverrideText::new);
            }
        }
        
        public enum Type implements StringRepresentable
        {
            DEFAULT("default", 0, (MapCodec<? extends Display>)Default.CODEC, (StreamCodec<RegistryFriendlyByteBuf, ? extends Display>)Default.STREAM_CODEC), 
            HIDDEN("hidden", 1, (MapCodec<? extends Display>)Hidden.CODEC, (StreamCodec<RegistryFriendlyByteBuf, ? extends Display>)Hidden.STREAM_CODEC), 
            OVERRIDE("override", 2, (MapCodec<? extends Display>)OverrideText.CODEC, (StreamCodec<RegistryFriendlyByteBuf, ? extends Display>)OverrideText.STREAM_CODEC);
            
            static final Codec<Type> CODEC;
            private static final IntFunction<Type> BY_ID;
            static final StreamCodec<ByteBuf, Type> STREAM_CODEC;
            private final String name;
            private final int id;
            final MapCodec<? extends Display> codec;
            private final StreamCodec<RegistryFriendlyByteBuf, ? extends Display> streamCodec;
            
            private Type(final String name, final int id, final MapCodec<? extends Display> codec, final StreamCodec<RegistryFriendlyByteBuf, ? extends Display> streamCodec) {
                this.name = name;
                this.id = id;
                this.codec = codec;
                this.streamCodec = streamCodec;
            }
            
            @Override
            public String getSerializedName() {
                return this.name;
            }
            
            private int id() {
                return this.id;
            }
            
            private StreamCodec<RegistryFriendlyByteBuf, ? extends Display> streamCodec() {
                return this.streamCodec;
            }
            
            static {
                CODEC = StringRepresentable.fromEnum(Type::values);
                BY_ID = ByIdMap.continuous(Type::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
                STREAM_CODEC = ByteBufCodecs.idMapper(Type.BY_ID, Type::id);
            }
        }
    }
    
    record Entry(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot, Display display) {
        public static final Codec<Entry> CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC;
        
        public Entry(final Holder<Attribute> attribute, final AttributeModifier modifier, final EquipmentSlotGroup slot) {
            this(attribute, modifier, slot, Display.attributeModifiers());
        }
        
        public boolean matches(final Holder<Attribute> attribute, final Identifier id) {
            return attribute.equals(this.attribute) && this.modifier.is(id);
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Attribute.CODEC.fieldOf("type").forGetter(Entry::attribute), AttributeModifier.MAP_CODEC.forGetter(Entry::modifier), EquipmentSlotGroup.CODEC.optionalFieldOf("slot", EquipmentSlotGroup.ANY).forGetter(Entry::slot), Display.CODEC.optionalFieldOf("display", Display.Default.INSTANCE).forGetter(Entry::display)).apply(instance, Entry::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<Attribute>>)Attribute.STREAM_CODEC, Entry::attribute, (StreamCodec<? super RegistryFriendlyByteBuf, AttributeModifier>)AttributeModifier.STREAM_CODEC, Entry::modifier, (StreamCodec<? super RegistryFriendlyByteBuf, EquipmentSlotGroup>)EquipmentSlotGroup.STREAM_CODEC, Entry::slot, (StreamCodec<? super RegistryFriendlyByteBuf, Display>)Display.STREAM_CODEC, Entry::display, Entry::new);
        }
    }
}
