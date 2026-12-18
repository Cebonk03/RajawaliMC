// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import io.papermc.paper.adventure.AdventureComponent;
import net.minecraft.ChatFormatting;
import java.util.function.UnaryOperator;
import com.google.common.collect.Lists;
import net.minecraft.locale.Language;
import net.minecraft.util.FormattedCharSequence;
import java.util.List;

public final class MutableComponent implements Component
{
    private final ComponentContents contents;
    private final List<Component> siblings;
    private Style style;
    private FormattedCharSequence visualOrderText;
    private Language decomposedWith;
    
    MutableComponent(final ComponentContents contents, final List<Component> siblings, final Style style) {
        this.visualOrderText = FormattedCharSequence.EMPTY;
        this.contents = contents;
        this.siblings = siblings;
        this.style = style;
    }
    
    public static MutableComponent create(final ComponentContents contents) {
        return new MutableComponent(contents, (List<Component>)Lists.newArrayList(), Style.EMPTY);
    }
    
    @Override
    public ComponentContents getContents() {
        return this.contents;
    }
    
    @Override
    public List<Component> getSiblings() {
        return this.siblings;
    }
    
    public MutableComponent setStyle(final Style style) {
        this.style = style;
        return this;
    }
    
    @Override
    public Style getStyle() {
        return this.style;
    }
    
    public MutableComponent append(final String string) {
        return string.isEmpty() ? this : this.append(Component.literal(string));
    }
    
    public MutableComponent append(final Component sibling) {
        this.siblings.add(sibling);
        return this;
    }
    
    public MutableComponent withStyle(final UnaryOperator<Style> modifyFunc) {
        this.setStyle(modifyFunc.apply(this.getStyle()));
        return this;
    }
    
    public MutableComponent withStyle(final Style style) {
        this.setStyle(style.applyTo(this.getStyle()));
        return this;
    }
    
    public MutableComponent withStyle(final ChatFormatting... formats) {
        this.setStyle(this.getStyle().applyFormats(formats));
        return this;
    }
    
    public MutableComponent withStyle(final ChatFormatting format) {
        this.setStyle(this.getStyle().applyFormat(format));
        return this;
    }
    
    public MutableComponent withColor(final int color) {
        this.setStyle(this.getStyle().withColor(color));
        return this;
    }
    
    public MutableComponent withoutShadow() {
        this.setStyle(this.getStyle().withoutShadow());
        return this;
    }
    
    @Override
    public FormattedCharSequence getVisualOrderText() {
        final Language instance = Language.getInstance();
        if (this.decomposedWith != instance) {
            this.visualOrderText = instance.getVisualOrder(this);
            this.decomposedWith = instance;
        }
        return this.visualOrderText;
    }
    
    @Override
    public boolean equals(Object other) {
        if (other instanceof final AdventureComponent adventureComponent) {
            other = adventureComponent.deepConverted();
        }
        if (this != other) {
            if (other instanceof final MutableComponent mutableComponent) {
                if (this.contents.equals(mutableComponent.contents) && this.style.equals(mutableComponent.style) && this.siblings.equals(mutableComponent.siblings)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        int i = 1;
        i = 31 * i + this.contents.hashCode();
        i = 31 * i + this.style.hashCode();
        return 31 * i + this.siblings.hashCode();
    }
    
    @Override
    public String toString() {
        final StringBuilder stringBuilder = new StringBuilder(this.contents.toString());
        final boolean flag = !this.style.isEmpty();
        final boolean flag2 = !this.siblings.isEmpty();
        if (flag || flag2) {
            stringBuilder.append('[');
            if (flag) {
                stringBuilder.append("style=");
                stringBuilder.append(this.style);
            }
            if (flag && flag2) {
                stringBuilder.append(", ");
            }
            if (flag2) {
                stringBuilder.append("siblings=");
                stringBuilder.append(this.siblings);
            }
            stringBuilder.append(']');
        }
        return stringBuilder.toString();
    }
}
