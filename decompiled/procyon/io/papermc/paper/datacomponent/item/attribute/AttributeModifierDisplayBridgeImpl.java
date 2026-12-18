// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.attribute;

import net.minecraft.world.item.component.ItemAttributeModifiers;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.ComponentLike;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class AttributeModifierDisplayBridgeImpl implements AttributeModifierDisplayBridge
{
    @Override
    public AttributeModifierDisplay.Default reset() {
        return PaperAttributeModifierDisplay.Default.INSTANCE;
    }
    
    @Override
    public AttributeModifierDisplay.Hidden hidden() {
        return PaperAttributeModifierDisplay.Hidden.INSTANCE;
    }
    
    @Override
    public AttributeModifierDisplay.OverrideText override(final ComponentLike text) {
        return new PaperAttributeModifierDisplay.OverrideText(new ItemAttributeModifiers.Display.OverrideText(PaperAdventure.asVanilla(text.asComponent())));
    }
}
