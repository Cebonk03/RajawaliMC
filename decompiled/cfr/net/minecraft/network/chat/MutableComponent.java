/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import com.google.common.collect.Lists;
import io.papermc.paper.adventure.AdventureComponent;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

public final class MutableComponent
implements Component {
    private final ComponentContents contents;
    private final List<Component> siblings;
    private Style style;
    private FormattedCharSequence visualOrderText = FormattedCharSequence.EMPTY;
    private @Nullable Language decomposedWith;
    private static transient /* synthetic */ String zsLPGwliEY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    MutableComponent(ComponentContents contents, List<Component> siblings, Style style) {
        this.contents = contents;
        this.siblings = siblings;
        this.style = style;
    }

    public static MutableComponent create(ComponentContents contents) {
        return new MutableComponent(contents, Lists.newArrayList(), Style.EMPTY);
    }

    @Override
    public ComponentContents getContents() {
        return this.contents;
    }

    @Override
    public List<Component> getSiblings() {
        return this.siblings;
    }

    public MutableComponent setStyle(Style style) {
        this.style = style;
        return this;
    }

    @Override
    public Style getStyle() {
        return this.style;
    }

    public MutableComponent append(String string) {
        return string.isEmpty() ? this : this.append(Component.literal(string));
    }

    public MutableComponent append(Component sibling) {
        this.siblings.add(sibling);
        return this;
    }

    public MutableComponent withStyle(UnaryOperator<Style> modifyFunc) {
        this.setStyle((Style)modifyFunc.apply(this.getStyle()));
        return this;
    }

    public MutableComponent withStyle(Style style) {
        this.setStyle(style.applyTo(this.getStyle()));
        return this;
    }

    public MutableComponent withStyle(ChatFormatting ... formats) {
        this.setStyle(this.getStyle().applyFormats(formats));
        return this;
    }

    public MutableComponent withStyle(ChatFormatting format) {
        this.setStyle(this.getStyle().applyFormat(format));
        return this;
    }

    public MutableComponent withColor(int color) {
        this.setStyle(this.getStyle().withColor(color));
        return this;
    }

    public MutableComponent withoutShadow() {
        this.setStyle(this.getStyle().withoutShadow());
        return this;
    }

    @Override
    public FormattedCharSequence getVisualOrderText() {
        Language instance = Language.getInstance();
        if (this.decomposedWith != instance) {
            this.visualOrderText = instance.getVisualOrder(this);
            this.decomposedWith = instance;
        }
        return this.visualOrderText;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean equals(Object other) {
        if (other instanceof AdventureComponent) {
            AdventureComponent adventureComponent = (AdventureComponent)other;
            other = adventureComponent.deepConverted();
        }
        if (this == other) return true;
        if (!(other instanceof MutableComponent)) return false;
        MutableComponent mutableComponent = (MutableComponent)other;
        if (!this.contents.equals(mutableComponent.contents)) return false;
        if (!this.style.equals(mutableComponent.style)) return false;
        if (!this.siblings.equals(mutableComponent.siblings)) return false;
        return true;
    }

    public int hashCode() {
        int i = 1;
        i = 31 * i + this.contents.hashCode();
        i = 31 * i + this.style.hashCode();
        return 31 * i + this.siblings.hashCode();
    }

    public String toString() {
        boolean flag1;
        StringBuilder stringBuilder = new StringBuilder(this.contents.toString());
        boolean flag = !this.style.isEmpty();
        boolean bl = flag1 = !this.siblings.isEmpty();
        if (flag || flag1) {
            stringBuilder.append('[');
            if (flag) {
                stringBuilder.append("style=");
                stringBuilder.append(this.style);
            }
            if (flag && flag1) {
                stringBuilder.append(", ");
            }
            if (flag1) {
                stringBuilder.append("siblings=");
                stringBuilder.append(this.siblings);
            }
            stringBuilder.append(']');
        }
        return stringBuilder.toString();
    }
}

