/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.attribute;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.datacomponent.item.attribute.AttributeModifierDisplay;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.lang.runtime.SwitchBootstraps;
import java.util.Objects;
import net.kyori.adventure.text.Component;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public sealed interface PaperAttributeModifierDisplay {
    public static AttributeModifierDisplay fromVanilla(ItemAttributeModifiers.Display display) {
        ItemAttributeModifiers.Display display2 = display;
        Objects.requireNonNull(display2);
        ItemAttributeModifiers.Display display3 = display2;
        int n = 0;
        return switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{ItemAttributeModifiers.Display.Default.class, ItemAttributeModifiers.Display.Hidden.class, ItemAttributeModifiers.Display.OverrideText.class}, (Object)display3, n)) {
            case 0 -> {
                ItemAttributeModifiers.Display.Default $ = (ItemAttributeModifiers.Display.Default)display3;
                yield Default.INSTANCE;
            }
            case 1 -> {
                ItemAttributeModifiers.Display.Hidden $ = (ItemAttributeModifiers.Display.Hidden)display3;
                yield Hidden.INSTANCE;
            }
            case 2 -> {
                ItemAttributeModifiers.Display.OverrideText override = (ItemAttributeModifiers.Display.OverrideText)display3;
                yield new OverrideText(override);
            }
            default -> throw new UnsupportedOperationException("Don't know how to convert " + String.valueOf(display.getClass()));
        };
    }

    public static ItemAttributeModifiers.Display toVanilla(AttributeModifierDisplay display) {
        if (display instanceof PaperAttributeModifierDisplay) {
            PaperAttributeModifierDisplay paperDisplay = (PaperAttributeModifierDisplay)((Object)display);
            return paperDisplay.internal();
        }
        throw new UnsupportedOperationException("Must implement PaperAttributeModifierDisplay!");
    }

    public ItemAttributeModifiers.Display internal();

    public record Default(ItemAttributeModifiers.Display internal) implements AttributeModifierDisplay.Default,
    PaperAttributeModifierDisplay
    {
        public static final Default INSTANCE = new Default(ItemAttributeModifiers.Display.attributeModifiers());
        private static transient /* synthetic */ String GSrRPHdOtQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public record Hidden(ItemAttributeModifiers.Display internal) implements AttributeModifierDisplay.Hidden,
    PaperAttributeModifierDisplay
    {
        public static final Hidden INSTANCE = new Hidden(ItemAttributeModifiers.Display.hidden());
        private static transient /* synthetic */ String GoZIMCKqaR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public static final class OverrideText
    extends Record
    implements AttributeModifierDisplay.OverrideText,
    PaperAttributeModifierDisplay {
        private final ItemAttributeModifiers.Display.OverrideText internal;
        private static transient /* synthetic */ String LmQlMQIgUi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public OverrideText(ItemAttributeModifiers.Display.OverrideText internal) {
            this.internal = internal;
        }

        @Override
        public Component text() {
            return PaperAdventure.asAdventure(this.internal.component());
        }

        @Override
        public final String toString() {
            return ObjectMethods.bootstrap("toString", new MethodHandle[]{OverrideText.class, "internal", "internal"}, this);
        }

        @Override
        public final int hashCode() {
            return (int)ObjectMethods.bootstrap("hashCode", new MethodHandle[]{OverrideText.class, "internal", "internal"}, this);
        }

        @Override
        public final boolean equals(Object o) {
            return (boolean)ObjectMethods.bootstrap("equals", new MethodHandle[]{OverrideText.class, "internal", "internal"}, this, o);
        }

        @Override
        public ItemAttributeModifiers.Display.OverrideText internal() {
            return this.internal;
        }
    }
}

