// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.ansi;

import org.jetbrains.annotations.NotNull;
import java.util.Arrays;
import org.jetbrains.annotations.Nullable;
import java.util.Objects;

abstract class ANSIComponentRendererImpl<S> implements ANSIComponentRenderer<S>
{
    private static final int MAX_DEPTH = 128;
    private static final int UNSET = -1;
    private final StyleOps<S> ops;
    private final ColorLevel color;
    protected StringBuilder builder;
    private final Frame active;
    private Frame[] styles;
    private int head;
    private boolean stylePending;
    
    protected ANSIComponentRendererImpl(final StyleOps<S> ops, final ColorLevel colorLevel) {
        this.active = new Frame();
        this.styles = new Frame[8];
        this.head = -1;
        this.ops = Objects.requireNonNull(ops, "ops");
        this.color = Objects.requireNonNull(colorLevel, "colorLevel");
        this.active.clear();
    }
    
    @Nullable
    private Frame peek() {
        if (this.head < 0) {
            return null;
        }
        return this.styles[this.head];
    }
    
    private Frame push() {
        final int idx = ++this.head;
        if (idx >= 128) {
            throw new IllegalStateException("Too many styles! Maximum depth of 128 exceeded");
        }
        if (idx >= this.styles.length) {
            this.styles = Arrays.copyOf(this.styles, this.styles.length * 2);
        }
        Frame frame = this.styles[idx];
        if (frame == null) {
            final Frame[] styles = this.styles;
            final int n = idx;
            final Frame frame2 = new Frame();
            styles[n] = frame2;
            frame = frame2;
        }
        if (idx > 0) {
            frame.set(this.styles[idx - 1]);
        }
        else {
            frame.clear();
        }
        return frame;
    }
    
    private Frame pop() {
        if (this.head < 0) {
            throw new IllegalStateException("Tried to pop beyond what was pushed!");
        }
        return this.styles[this.head--];
    }
    
    @NotNull
    @Override
    public ANSIComponentRenderer<S> pushStyle(@NotNull final S style) {
        final Frame frame = this.push();
        frame.apply(style, this.ops);
        this.stylePending = true;
        return this;
    }
    
    @NotNull
    @Override
    public ANSIComponentRenderer<S> text(@NotNull final String text) {
        this.appendUpdatedStyle();
        this.builder.append(text);
        return this;
    }
    
    private void appendUpdatedStyle() {
        if (this.stylePending) {
            final Frame style = this.peek();
            this.printDifferences(this.active, style);
            if (style == null) {
                this.active.clear();
            }
            else {
                this.active.set(style);
            }
            this.stylePending = false;
        }
    }
    
    @NotNull
    @Override
    public ANSIComponentRenderer<S> popStyle(@NotNull final S style) {
        this.pop();
        this.stylePending = true;
        return this;
    }
    
    @NotNull
    @Override
    public ANSIComponentRenderer<S> complete() {
        if (this.head != -1) {
            throw new IllegalStateException("Ended build with unbalanced stack. Remaining items are: " + Arrays.toString(Arrays.copyOf(this.styles, this.head + 1)));
        }
        this.appendUpdatedStyle();
        return this;
    }
    
    private void printDifferences(@NotNull final Frame active, @Nullable final Frame target) {
        if (this.color == ColorLevel.NONE) {
            return;
        }
        final StringBuilder builder = this.builder;
        if (target == null) {
            if (active.style != 0 || active.color != -1) {
                Formats.emit(Formats.reset(), builder);
            }
        }
        else if (active.style != target.style || target.color == -1) {
            if (active.style != 0 || (active.color != -1 && target.color == -1)) {
                Formats.emit(Formats.reset(), builder);
            }
            if ((target.style & 0x1) != 0x0) {
                Formats.emit(Formats.bold(true), builder);
            }
            if ((target.style & 0x2) != 0x0) {
                Formats.emit(Formats.italics(true), builder);
            }
            if ((target.style & 0x4) != 0x0) {
                Formats.emit(Formats.obfuscated(true), builder);
            }
            if ((target.style & 0x8) != 0x0) {
                Formats.emit(Formats.strikethrough(true), builder);
            }
            if ((target.style & 0x10) != 0x0) {
                Formats.emit(Formats.underlined(true), builder);
            }
            if (target.color != -1) {
                Formats.emit(this.color.determineEscape(target.color), builder);
            }
        }
        else if (active.color != target.color) {
            Formats.emit(this.color.determineEscape(target.color), builder);
        }
    }
    
    static final class Frame
    {
        static final int BOLD = 1;
        static final int ITALICS = 2;
        static final int OBFUSCATED = 4;
        static final int STRIKETHROUGH = 8;
        static final int UNDERLINED = 16;
        int color;
        int style;
        
        void set(@NotNull final Frame other) {
            this.color = other.color;
            this.style = other.style;
        }
        
         <S> void apply(@NotNull final S that, @NotNull final StyleOps<S> ops) {
            final int color = ops.color(that);
            if (color != -1) {
                this.color = ops.color(that);
            }
            this.apply(1, ops.bold(that));
            this.apply(2, ops.italics(that));
            this.apply(4, ops.obfuscated(that));
            this.apply(8, ops.strikethrough(that));
            this.apply(16, ops.underlined(that));
        }
        
        private void apply(final int flag, final StyleOps.State state) {
            switch (state) {
                case TRUE: {
                    this.style |= flag;
                    break;
                }
                case FALSE: {
                    this.style &= ~flag;
                    break;
                }
            }
        }
        
        public void clear() {
            this.color = -1;
            this.style = 0;
        }
    }
    
    static final class ToString<S> extends ANSIComponentRendererImpl<S> implements ANSIComponentRenderer.ToString<S>
    {
        ToString(final StyleOps<S> ops, final ColorLevel colorLevel) {
            super(ops, colorLevel);
            this.builder = new StringBuilder();
        }
        
        @NotNull
        @Override
        public String asString() {
            final String output = this.builder.toString();
            this.builder.delete(0, this.builder.length());
            return output;
        }
    }
}
