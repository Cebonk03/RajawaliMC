// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text;

import net.kyori.adventure.util.Buildable;
import java.util.ArrayList;
import java.util.Collections;
import net.kyori.examination.Examinable;
import net.kyori.adventure.internal.Internals;
import java.util.function.Predicate;
import java.util.Arrays;
import java.util.Objects;
import net.kyori.adventure.text.format.Style;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import org.jetbrains.annotations.Nullable;

final class TranslatableComponentImpl extends AbstractComponent implements TranslatableComponent
{
    private final String key;
    @Nullable
    private final String fallback;
    private final List<TranslationArgument> args;
    
    static TranslatableComponent create(@NotNull final List<Component> children, @NotNull final Style style, @NotNull final String key, @Nullable final String fallback, @NotNull final ComponentLike[] args) {
        Objects.requireNonNull(args, "args");
        return create(children, style, key, fallback, Arrays.asList(args));
    }
    
    static TranslatableComponent create(@NotNull final List<? extends ComponentLike> children, @NotNull final Style style, @NotNull final String key, @Nullable final String fallback, @NotNull final List<? extends ComponentLike> args) {
        return new TranslatableComponentImpl(ComponentLike.asComponents(children, TranslatableComponentImpl.IS_NOT_EMPTY), Objects.requireNonNull(style, "style"), Objects.requireNonNull(key, "key"), fallback, asArguments(args));
    }
    
    TranslatableComponentImpl(@NotNull final List<Component> children, @NotNull final Style style, @NotNull final String key, @Nullable final String fallback, @NotNull final List<TranslationArgument> args) {
        super(children, style);
        this.key = key;
        this.fallback = fallback;
        this.args = args;
    }
    
    @NotNull
    @Override
    public String key() {
        return this.key;
    }
    
    @NotNull
    @Override
    public TranslatableComponent key(@NotNull final String key) {
        if (Objects.equals(this.key, key)) {
            return this;
        }
        return create(this.children, this.style, key, this.fallback, this.args);
    }
    
    @Deprecated
    @NotNull
    @Override
    public List<Component> args() {
        return ComponentLike.asComponents(this.args);
    }
    
    @NotNull
    @Override
    public List<TranslationArgument> arguments() {
        return this.args;
    }
    
    @NotNull
    @Override
    public TranslatableComponent arguments(@NotNull final ComponentLike... args) {
        return create(this.children, this.style, this.key, this.fallback, args);
    }
    
    @NotNull
    @Override
    public TranslatableComponent arguments(@NotNull final List<? extends ComponentLike> args) {
        return create(this.children, this.style, this.key, this.fallback, args);
    }
    
    @Nullable
    @Override
    public String fallback() {
        return this.fallback;
    }
    
    @NotNull
    @Override
    public TranslatableComponent fallback(@Nullable final String fallback) {
        return create(this.children, this.style, this.key, fallback, this.args);
    }
    
    @NotNull
    @Override
    public TranslatableComponent children(@NotNull final List<? extends ComponentLike> children) {
        return create(children, this.style, this.key, this.fallback, this.args);
    }
    
    @NotNull
    @Override
    public TranslatableComponent style(@NotNull final Style style) {
        return create(this.children, style, this.key, this.fallback, this.args);
    }
    
    @Override
    public boolean equals(@Nullable final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TranslatableComponent)) {
            return false;
        }
        if (!super.equals(other)) {
            return false;
        }
        final TranslatableComponent that = (TranslatableComponent)other;
        return Objects.equals(this.key, that.key()) && Objects.equals(this.fallback, that.fallback()) && Objects.equals(this.args, that.arguments());
    }
    
    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + this.key.hashCode();
        result = 31 * result + Objects.hashCode(this.fallback);
        result = 31 * result + this.args.hashCode();
        return result;
    }
    
    @Override
    public String toString() {
        return Internals.toString((Examinable)this);
    }
    
    @NotNull
    @Override
    public Builder toBuilder() {
        return (Builder)new TranslatableComponentImpl.BuilderImpl((TranslatableComponent)this);
    }
    
    static List<TranslationArgument> asArguments(@NotNull final List<? extends ComponentLike> likes) {
        if (likes.isEmpty()) {
            return Collections.emptyList();
        }
        final List<TranslationArgument> ret = new ArrayList<TranslationArgument>(likes.size());
        for (int i = 0; i < likes.size(); ++i) {
            final ComponentLike like = (ComponentLike)likes.get(i);
            if (like == null) {
                throw new NullPointerException("likes[" + i + "]");
            }
            if (like instanceof TranslationArgument) {
                ret.add((TranslationArgument)like);
            }
            else if (like instanceof TranslationArgumentLike) {
                ret.add(Objects.requireNonNull(((TranslationArgumentLike)like).asTranslationArgument(), "likes[" + i + "].asTranslationArgument()"));
            }
            else {
                ret.add(TranslationArgument.component(like));
            }
        }
        return Collections.unmodifiableList((List<? extends TranslationArgument>)ret);
    }
}
