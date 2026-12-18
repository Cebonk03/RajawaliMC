// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import net.kyori.adventure.text.Component;

record ActionButtonImpl(Component label, Component tooltip, int width, DialogAction action) implements ActionButton {
    public static final class BuilderImpl implements Builder
    {
        private final Component label;
        private Component tooltip;
        private int width;
        private DialogAction action;
        
        public BuilderImpl(final Component label) {
            this.width = 150;
            this.label = label;
        }
        
        @Override
        public Builder tooltip(final Component tooltip) {
            this.tooltip = tooltip;
            return this;
        }
        
        @Override
        public Builder width(final int width) {
            Preconditions.checkArgument(width >= 1 && width <= 1024, (Object)"Width must be between 1 and 1024");
            this.width = width;
            return this;
        }
        
        @Override
        public Builder action(final DialogAction action) {
            this.action = action;
            return this;
        }
        
        @Override
        public ActionButton build() {
            return new ActionButtonImpl(this.label, this.tooltip, this.width, this.action);
        }
    }
}
