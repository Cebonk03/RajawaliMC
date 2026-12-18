package net.kyori.ansi;

import java.util.Arrays;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

abstract class ANSIComponentRendererImpl<S> implements ANSIComponentRenderer<S> {
   private static final int MAX_DEPTH = 128;
   private static final int UNSET = -1;
   private final StyleOps<S> ops;
   private final ColorLevel color;
   protected StringBuilder builder;
   private final ANSIComponentRendererImpl.Frame active = new ANSIComponentRendererImpl.Frame();
   private ANSIComponentRendererImpl.Frame[] styles = new ANSIComponentRendererImpl.Frame[8];
   private int head = -1;
   private boolean stylePending;

   protected ANSIComponentRendererImpl(final StyleOps<S> ops, final ColorLevel colorLevel) {
      this.ops = Objects.requireNonNull(ops, "ops");
      this.color = Objects.requireNonNull(colorLevel, "colorLevel");
      this.active.clear();
   }

   @Nullable
   private ANSIComponentRendererImpl.Frame peek() {
      return this.head < 0 ? null : this.styles[this.head];
   }

   private ANSIComponentRendererImpl.Frame push() {
      int idx = ++this.head;
      if (idx >= 128) {
         throw new IllegalStateException("Too many styles! Maximum depth of 128 exceeded");
      }

      if (idx >= this.styles.length) {
         this.styles = Arrays.copyOf(this.styles, this.styles.length * 2);
      }

      ANSIComponentRendererImpl.Frame frame = this.styles[idx];
      if (frame == null) {
         frame = this.styles[idx] = new ANSIComponentRendererImpl.Frame();
      }

      if (idx > 0) {
         frame.set(this.styles[idx - 1]);
      } else {
         frame.clear();
      }

      return frame;
   }

   private ANSIComponentRendererImpl.Frame pop() {
      if (this.head < 0) {
         throw new IllegalStateException("Tried to pop beyond what was pushed!");
      } else {
         return this.styles[this.head--];
      }
   }

   @NotNull
   @Override
   public ANSIComponentRenderer<S> pushStyle(@NotNull final S style) {
      ANSIComponentRendererImpl.Frame frame = this.push();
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
         ANSIComponentRendererImpl.Frame style = this.peek();
         this.printDifferences(this.active, style);
         if (style == null) {
            this.active.clear();
         } else {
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
         throw new IllegalStateException(
            "Ended build with unbalanced stack. Remaining items are: " + Arrays.toString(Arrays.copyOf(this.styles, this.head + 1))
         );
      }

      this.appendUpdatedStyle();
      return this;
   }

   private void printDifferences(@NotNull final ANSIComponentRendererImpl.Frame active, @Nullable final ANSIComponentRendererImpl.Frame target) {
      if (this.color != ColorLevel.NONE) {
         StringBuilder builder = this.builder;
         if (target == null) {
            if (active.style != 0 || active.color != -1) {
               Formats.emit(Formats.reset(), builder);
            }
         } else if (active.style == target.style && target.color != -1) {
            if (active.color != target.color) {
               Formats.emit(this.color.determineEscape(target.color), builder);
            }
         } else {
            if (active.style != 0 || active.color != -1 && target.color == -1) {
               Formats.emit(Formats.reset(), builder);
            }

            if ((target.style & 1) != 0) {
               Formats.emit(Formats.bold(true), builder);
            }

            if ((target.style & 2) != 0) {
               Formats.emit(Formats.italics(true), builder);
            }

            if ((target.style & 4) != 0) {
               Formats.emit(Formats.obfuscated(true), builder);
            }

            if ((target.style & 8) != 0) {
               Formats.emit(Formats.strikethrough(true), builder);
            }

            if ((target.style & 16) != 0) {
               Formats.emit(Formats.underlined(true), builder);
            }

            if (target.color != -1) {
               Formats.emit(this.color.determineEscape(target.color), builder);
            }
         }
      }
   }

   static final class Frame {
      static final int BOLD = 1;
      static final int ITALICS = 2;
      static final int OBFUSCATED = 4;
      static final int STRIKETHROUGH = 8;
      static final int UNDERLINED = 16;
      int color;
      int style;

      void set(@NotNull final ANSIComponentRendererImpl.Frame other) {
         this.color = other.color;
         this.style = other.style;
      }

      <S> void apply(@NotNull final S that, @NotNull final StyleOps<S> ops) {
         int color = ops.color(that);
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
            case TRUE:
               this.style |= flag;
               break;
            case FALSE:
               this.style &= ~flag;
            case UNSET:
         }
      }

      public void clear() {
         this.color = -1;
         this.style = 0;
      }
   }

   static final class ToString<S> extends ANSIComponentRendererImpl<S> implements ANSIComponentRenderer.ToString<S> {
      ToString(final StyleOps<S> ops, final ColorLevel colorLevel) {
         super(ops, colorLevel);
         this.builder = new StringBuilder();
      }

      @NotNull
      @Override
      public String asString() {
         String output = this.builder.toString();
         this.builder.delete(0, this.builder.length());
         return output;
      }
   }

   static final class ToStringBuilder<S> extends ANSIComponentRendererImpl<S> implements ANSIComponentRenderer.ToStringBuilder<S> {
      ToStringBuilder(final StyleOps<S> ops, final ColorLevel colorLevel) {
         super(ops, colorLevel);
      }

      @Override
      public void builder(@NotNull final StringBuilder builder) {
         this.builder = Objects.requireNonNull(builder, "builder");
      }

      @NotNull
      @Override
      public StringBuilder builder() {
         return this.builder;
      }
   }
}
