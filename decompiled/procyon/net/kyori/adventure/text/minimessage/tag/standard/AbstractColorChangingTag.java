// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.tag.standard;

import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.minimessage.internal.serializer.Emitable;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.internal.Internals;
import net.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;
import net.kyori.adventure.text.format.TextColor;
import java.util.PrimitiveIterator;
import net.kyori.adventure.text.VirtualComponent;
import java.util.Collections;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.VirtualComponentRenderer;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Inserting;
import net.kyori.adventure.text.minimessage.internal.parser.node.TagNode;
import net.kyori.adventure.text.minimessage.internal.parser.node.ValueNode;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.minimessage.tree.Node;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.examination.Examinable;
import net.kyori.adventure.text.minimessage.tag.Modifying;

abstract class AbstractColorChangingTag implements Modifying, Examinable
{
    private static final ComponentFlattener LENGTH_CALCULATOR;
    private boolean visited;
    private int size;
    private int disableApplyingColorDepth;
    private final boolean emitVirtuals;
    
    AbstractColorChangingTag(final Context ctx) {
        this.size = 0;
        this.disableApplyingColorDepth = -1;
        this.emitVirtuals = ctx.emitVirtuals();
    }
    
    protected final int size() {
        return this.size;
    }
    
    @Override
    public final void visit(@NotNull final Node current, final int depth) {
        if (this.visited) {
            throw new IllegalStateException("Color changing tag instances cannot be re-used, return a new one for each resolve");
        }
        if (current instanceof ValueNode) {
            final String value = ((ValueNode)current).value();
            this.size += value.codePointCount(0, value.length());
        }
        else if (current instanceof TagNode) {
            final TagNode tag = (TagNode)current;
            if (tag.tag() instanceof Inserting) {
                AbstractColorChangingTag.LENGTH_CALCULATOR.flatten(((Inserting)tag.tag()).value(), s -> this.size += s.codePointCount(0, s.length()));
            }
        }
    }
    
    @Override
    public final void postVisit() {
        this.visited = true;
        this.init();
    }
    
    @Override
    public final Component apply(@NotNull final Component current, final int depth) {
        if (this.emitVirtuals && depth == 0) {
            return Component.virtual(Void.class, (VirtualComponentRenderer<Void>)new AbstractColorChangingTag.TagInfoHolder((Consumer)this.preserveData(), current), current.style());
        }
        if ((this.disableApplyingColorDepth != -1 && depth > this.disableApplyingColorDepth) || current.style().color() != null) {
            if (this.disableApplyingColorDepth == -1 || depth < this.disableApplyingColorDepth) {
                this.disableApplyingColorDepth = depth;
            }
            if (current instanceof TextComponent) {
                this.skipColorForLengthOf(((TextComponent)current).content());
            }
            return current.children(Collections.emptyList());
        }
        this.disableApplyingColorDepth = -1;
        if (current instanceof VirtualComponent) {
            this.skipColorForLengthOf(((VirtualComponent)current).content());
            return current.children(Collections.emptyList());
        }
        if (current instanceof TextComponent && ((TextComponent)current).content().length() > 0) {
            final TextComponent textComponent = (TextComponent)current;
            final String content = textComponent.content();
            final TextComponent.Builder parent = Component.text();
            final int[] holder = { 0 };
            final PrimitiveIterator.OfInt it = content.codePoints().iterator();
            while (it.hasNext()) {
                holder[0] = it.nextInt();
                final Component comp = Component.text(new String(holder, 0, 1), current.style().color(this.color()));
                this.advanceColor();
                parent.append(comp);
            }
            return ((ComponentBuilder<Component, B>)parent).build();
        }
        if (!(current instanceof TextComponent)) {
            final Component ret = current.children(Collections.emptyList()).colorIfAbsent(this.color());
            this.advanceColor();
            return ret;
        }
        return Component.empty().mergeStyle(current);
    }
    
    private void skipColorForLengthOf(final String content) {
        for (int len = content.codePointCount(0, content.length()), i = 0; i < len; ++i) {
            this.advanceColor();
        }
    }
    
    protected abstract void init();
    
    protected abstract void advanceColor();
    
    protected abstract TextColor color();
    
    @NotNull
    protected abstract Consumer<TokenEmitter> preserveData();
    
    @NotNull
    @Override
    public abstract Stream<? extends ExaminableProperty> examinableProperties();
    
    @NotNull
    @Override
    public final String toString() {
        return Internals.toString((Examinable)this);
    }
    
    @Override
    public abstract boolean equals(@Nullable final Object other);
    
    @Override
    public abstract int hashCode();
    
    @Nullable
    static Emitable claimComponent(final Component comp) {
        if (!(comp instanceof VirtualComponent)) {
            return null;
        }
        final VirtualComponentRenderer<?> holder = ((VirtualComponent)comp).renderer();
        if (!(holder instanceof AbstractColorChangingTag.TagInfoHolder)) {
            return null;
        }
        return (Emitable)holder;
    }
    
    static {
        LENGTH_CALCULATOR = ComponentFlattener.builder().mapper(TextComponent.class, TextComponent::content).unknownMapper(x -> "_").build();
    }
}
