// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.attribute.AttributeModifierDisplay;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.Attribute;
import java.util.List;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ItemAttributeModifiers
{
    @Contract(value = "-> new", pure = true)
    default Builder itemAttributes() {
        return ItemComponentTypesBridge.bridge().modifiers();
    }
    
    @Contract(pure = true)
    List<Entry> modifiers();
    
    @ApiStatus.NonExtendable
    public interface Entry
    {
        @Contract(pure = true)
        Attribute attribute();
        
        @Contract(pure = true)
        AttributeModifier modifier();
        
        default EquipmentSlotGroup getGroup() {
            return this.modifier().getSlotGroup();
        }
        
        @Contract(pure = true)
        AttributeModifierDisplay display();
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<ItemAttributeModifiers>
    {
        @Contract(value = "_, _ -> this", mutates = "this")
        default Builder addModifier(final Attribute attribute, final AttributeModifier modifier) {
            return this.addModifier(attribute, modifier, modifier.getSlotGroup());
        }
        
        @Contract(value = "_, _, _ -> this", mutates = "this")
        default Builder addModifier(final Attribute attribute, final AttributeModifier modifier, final EquipmentSlotGroup equipmentSlotGroup) {
            return this.addModifier(attribute, modifier, equipmentSlotGroup, AttributeModifierDisplay.reset());
        }
        
        @Contract(value = "_, _, _ -> this", mutates = "this")
        default Builder addModifier(final Attribute attribute, final AttributeModifier modifier, final AttributeModifierDisplay display) {
            return this.addModifier(attribute, modifier, modifier.getSlotGroup(), display);
        }
        
        @Contract(value = "_, _, _, _ -> this", mutates = "this")
        Builder addModifier(final Attribute p0, final AttributeModifier p1, final EquipmentSlotGroup p2, final AttributeModifierDisplay p3);
    }
}
