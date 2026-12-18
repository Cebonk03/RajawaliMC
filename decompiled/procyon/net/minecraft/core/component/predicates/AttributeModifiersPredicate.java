// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component.predicates;

import com.mojang.datafixers.util.Function5;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.core.HolderSet;
import java.util.function.Predicate;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import com.mojang.serialization.Codec;
import net.minecraft.advancements.criterion.CollectionPredicate;
import java.util.Optional;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.advancements.criterion.SingleComponentItemPredicate;

record AttributeModifiersPredicate(Optional<CollectionPredicate<ItemAttributeModifiers.Entry, EntryPredicate>> modifiers) implements SingleComponentItemPredicate<ItemAttributeModifiers> {
    public static final Codec<AttributeModifiersPredicate> CODEC;
    
    @Override
    public DataComponentType<ItemAttributeModifiers> componentType() {
        return DataComponents.ATTRIBUTE_MODIFIERS;
    }
    
    @Override
    public boolean matches(final ItemAttributeModifiers value) {
        return !this.modifiers.isPresent() || this.modifiers.get().test(value.modifiers());
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(CollectionPredicate.codec(EntryPredicate.CODEC).optionalFieldOf("modifiers").forGetter(AttributeModifiersPredicate::modifiers)).apply(instance, AttributeModifiersPredicate::new));
    }
    
    record EntryPredicate(Optional<HolderSet<Attribute>> attribute, Optional<Identifier> id, MinMaxBounds.Doubles amount, Optional<AttributeModifier.Operation> operation, Optional<EquipmentSlotGroup> slot) implements Predicate<ItemAttributeModifiers.Entry> {
        public static final Codec<EntryPredicate> CODEC;
        
        @Override
        public boolean test(final ItemAttributeModifiers.Entry value) {
            return (!this.attribute.isPresent() || this.attribute.get().contains(value.attribute())) && (!this.id.isPresent() || this.id.get().equals(value.modifier().id())) && this.amount.matches(value.modifier().amount()) && (!this.operation.isPresent() || this.operation.get() == value.modifier().operation()) && (!this.slot.isPresent() || this.slot.get() == value.slot());
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.ATTRIBUTE).optionalFieldOf("attribute").forGetter(EntryPredicate::attribute), Identifier.CODEC.optionalFieldOf("id").forGetter(EntryPredicate::id), MinMaxBounds.Doubles.CODEC.optionalFieldOf("amount", MinMaxBounds.Doubles.ANY).forGetter(EntryPredicate::amount), AttributeModifier.Operation.CODEC.optionalFieldOf("operation").forGetter(EntryPredicate::operation), EquipmentSlotGroup.CODEC.optionalFieldOf("slot").forGetter(EntryPredicate::slot)).apply(instance, EntryPredicate::new));
        }
    }
}
