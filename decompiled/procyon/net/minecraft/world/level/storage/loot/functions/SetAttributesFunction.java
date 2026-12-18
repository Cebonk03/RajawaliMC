// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import java.util.EnumSet;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.util.Function5;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import com.google.common.collect.Lists;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import java.util.Iterator;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.stream.Collector;
import com.google.common.collect.ImmutableSet;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import java.util.Collection;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import com.mojang.serialization.MapCodec;

public class SetAttributesFunction extends LootItemConditionalFunction
{
    public static final MapCodec<SetAttributesFunction> CODEC;
    private final List<Modifier> modifiers;
    private final boolean replace;
    
    SetAttributesFunction(final List<LootItemCondition> predicates, final List<Modifier> modifiers, final boolean replace) {
        super(predicates);
        this.modifiers = List.copyOf((Collection<? extends Modifier>)modifiers);
        this.replace = replace;
    }
    
    @Override
    public LootItemFunctionType<SetAttributesFunction> getType() {
        return LootItemFunctions.SET_ATTRIBUTES;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.modifiers.stream().flatMap(modifier -> modifier.amount.getReferencedContextParams().stream()).collect((Collector<? super Object, ?, Set<ContextKey<?>>>)ImmutableSet.toImmutableSet());
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        if (this.replace) {
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, this.updateModifiers(context, ItemAttributeModifiers.EMPTY));
        }
        else {
            stack.update(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY, itemAttributeModifiers -> this.updateModifiers(context, itemAttributeModifiers));
        }
        return stack;
    }
    
    private ItemAttributeModifiers updateModifiers(final LootContext context, ItemAttributeModifiers modifiers) {
        final RandomSource random = context.getRandom();
        for (final Modifier modifier : this.modifiers) {
            final EquipmentSlotGroup equipmentSlotGroup = Util.getRandom(modifier.slots, random);
            modifiers = modifiers.withModifierAdded(modifier.attribute, new AttributeModifier(modifier.id, modifier.amount.getFloat(context), modifier.operation), equipmentSlotGroup);
        }
        return modifiers;
    }
    
    public static ModifierBuilder modifier(final Identifier id, final Holder<Attribute> attribute, final AttributeModifier.Operation operation, final NumberProvider amount) {
        return new ModifierBuilder(id, attribute, operation, amount);
    }
    
    public static Builder setAttributes() {
        return new Builder();
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P2<RecordCodecBuilder.Mu<LootItemConditionalFunction>, List, Boolean>)instance.group(Modifier.CODEC.listOf().fieldOf("modifiers").forGetter(function -> function.modifiers), Codec.BOOL.optionalFieldOf("replace", true).forGetter(function -> function.replace))).apply(instance, SetAttributesFunction::new));
    }
    
    public static class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private final boolean replace;
        private final List<Modifier> modifiers;
        
        public Builder(final boolean replace) {
            this.modifiers = (List<Modifier>)Lists.newArrayList();
            this.replace = replace;
        }
        
        public Builder() {
            this(false);
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        public Builder withModifier(final ModifierBuilder modifierBuilder) {
            this.modifiers.add(modifierBuilder.build());
            return this;
        }
        
        @Override
        public LootItemFunction build() {
            return new SetAttributesFunction(this.getConditions(), this.modifiers, this.replace);
        }
    }
    
    record Modifier(Identifier id, Holder<Attribute> attribute, AttributeModifier.Operation operation, NumberProvider amount, List<EquipmentSlotGroup> slots) {
        private static final Codec<List<EquipmentSlotGroup>> SLOTS_CODEC;
        public static final Codec<Modifier> CODEC;
        
        static {
            SLOTS_CODEC = ExtraCodecs.nonEmptyList((Codec<List<EquipmentSlotGroup>>)ExtraCodecs.compactListCodec((Codec<T>)EquipmentSlotGroup.CODEC));
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Identifier.CODEC.fieldOf("id").forGetter(Modifier::id), Attribute.CODEC.fieldOf("attribute").forGetter(Modifier::attribute), AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(Modifier::operation), NumberProviders.CODEC.fieldOf("amount").forGetter(Modifier::amount), Modifier.SLOTS_CODEC.fieldOf("slot").forGetter(Modifier::slots)).apply(instance, Modifier::new));
        }
    }
    
    public static class ModifierBuilder
    {
        private final Identifier id;
        private final Holder<Attribute> attribute;
        private final AttributeModifier.Operation operation;
        private final NumberProvider amount;
        private final Set<EquipmentSlotGroup> slots;
        
        public ModifierBuilder(final Identifier id, final Holder<Attribute> attribute, final AttributeModifier.Operation operation, final NumberProvider amount) {
            this.slots = EnumSet.noneOf(EquipmentSlotGroup.class);
            this.id = id;
            this.attribute = attribute;
            this.operation = operation;
            this.amount = amount;
        }
        
        public ModifierBuilder forSlot(final EquipmentSlotGroup slot) {
            this.slots.add(slot);
            return this;
        }
        
        public Modifier build() {
            return new Modifier(this.id, this.attribute, this.operation, this.amount, List.copyOf((Collection<? extends EquipmentSlotGroup>)this.slots));
        }
    }
}
