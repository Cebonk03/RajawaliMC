package net.kyori.adventure.text.renderer;

import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentBuilder;

// $VF: synthetic class
final class TranslatableComponentRenderer$$Lambda implements Consumer {
   private final TranslatableComponentRenderer arg$1;
   private final ComponentBuilder arg$2;
   private final Object arg$3;

   private TranslatableComponentRenderer$$Lambda(TranslatableComponentRenderer var1, ComponentBuilder var2, Object var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.lambda$optionallyRenderChildrenAppendAndBuild$1(this.arg$2, this.arg$3, (Component)var1);
   }
}
