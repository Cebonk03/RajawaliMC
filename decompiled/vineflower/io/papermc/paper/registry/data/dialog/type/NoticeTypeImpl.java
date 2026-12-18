package io.papermc.paper.registry.data.dialog.type;

import io.papermc.paper.registry.data.dialog.ActionButton;
import net.kyori.adventure.text.Component;

public record NoticeTypeImpl(ActionButton action) implements NoticeType {
   public static final ActionButton DEFAULT_ACTION = ActionButton.builder(Component.translatable("gui.ok")).build();

   public NoticeTypeImpl() {
      this(DEFAULT_ACTION);
   }
}
