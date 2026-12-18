// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.type;

import net.kyori.adventure.text.Component;
import io.papermc.paper.registry.data.dialog.ActionButton;

record NoticeTypeImpl(ActionButton action) implements NoticeType {
    public static final ActionButton DEFAULT_ACTION;
    
    public NoticeTypeImpl {
        this(NoticeTypeImpl.DEFAULT_ACTION);
    }
    
    static {
        DEFAULT_ACTION = ActionButton.builder(Component.translatable("gui.ok")).build();
    }
}
