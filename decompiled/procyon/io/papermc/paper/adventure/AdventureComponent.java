// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure;

import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.MutableComponent;
import java.util.List;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.kyori.adventure.text.TextComponent;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;

public final class AdventureComponent implements Component
{
    final net.kyori.adventure.text.Component adventure;
    private Component vanilla;
    
    public AdventureComponent(final net.kyori.adventure.text.Component adventure) {
        this.adventure = adventure;
    }
    
    public Component deepConverted() {
        Component vanilla = this.vanilla;
        if (vanilla == null) {
            vanilla = PaperAdventure.WRAPPER_AWARE_SERIALIZER.serialize(this.adventure);
            this.vanilla = vanilla;
        }
        return vanilla;
    }
    
    public Component deepConvertedIfPresent() {
        return this.vanilla;
    }
    
    @Override
    public Style getStyle() {
        return this.deepConverted().getStyle();
    }
    
    @Override
    public ComponentContents getContents() {
        if (this.adventure instanceof final TextComponent textComponent) {
            return PlainTextContents.create(textComponent.content());
        }
        return this.deepConverted().getContents();
    }
    
    @Override
    public String getString() {
        return PlainTextComponentSerializer.plainText().serialize(this.adventure);
    }
    
    @Override
    public List<Component> getSiblings() {
        return this.deepConverted().getSiblings();
    }
    
    @Override
    public MutableComponent plainCopy() {
        return this.deepConverted().plainCopy();
    }
    
    @Override
    public MutableComponent copy() {
        return this.deepConverted().copy();
    }
    
    @Override
    public FormattedCharSequence getVisualOrderText() {
        return this.deepConverted().getVisualOrderText();
    }
    
    public net.kyori.adventure.text.Component adventure$component() {
        return this.adventure;
    }
    
    @Override
    public int hashCode() {
        return this.deepConverted().hashCode();
    }
    
    @Override
    public boolean equals(final Object obj) {
        return this.deepConverted().equals(obj);
    }
}
