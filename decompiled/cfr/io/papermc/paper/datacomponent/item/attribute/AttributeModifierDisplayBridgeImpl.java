/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.attribute;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.datacomponent.item.attribute.AttributeModifierDisplay;
import io.papermc.paper.datacomponent.item.attribute.AttributeModifierDisplayBridge;
import io.papermc.paper.datacomponent.item.attribute.PaperAttributeModifierDisplay;
import net.kyori.adventure.text.ComponentLike;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class AttributeModifierDisplayBridgeImpl
implements AttributeModifierDisplayBridge {
    private static transient /* synthetic */ String ngWMEsmouY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public AttributeModifierDisplay.Default reset() {
        return PaperAttributeModifierDisplay.Default.INSTANCE;
    }

    @Override
    public AttributeModifierDisplay.Hidden hidden() {
        return PaperAttributeModifierDisplay.Hidden.INSTANCE;
    }

    @Override
    public AttributeModifierDisplay.OverrideText override(ComponentLike text) {
        return new PaperAttributeModifierDisplay.OverrideText(new ItemAttributeModifiers.Display.OverrideText(PaperAdventure.asVanilla(text.asComponent())));
    }
}

