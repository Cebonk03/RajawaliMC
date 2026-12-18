/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public record ActionButtonImpl(Component label, @Nullable Component tooltip, int width, @Nullable DialogAction action) implements ActionButton
{
    private static transient /* synthetic */ String CADTSYNJLy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static final class BuilderImpl
    implements ActionButton.Builder {
        private final Component label;
        private @Nullable Component tooltip;
        private int width = 150;
        private @Nullable DialogAction action;
        private static transient /* synthetic */ String aKpkfAIQyr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public BuilderImpl(Component label) {
            this.label = label;
        }

        @Override
        public ActionButton.Builder tooltip(@Nullable Component tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        @Override
        public ActionButton.Builder width(int width) {
            Preconditions.checkArgument(width >= 1 && width <= 1024, "Width must be between 1 and 1024");
            this.width = width;
            return this;
        }

        @Override
        public ActionButton.Builder action(@Nullable DialogAction action) {
            this.action = action;
            return this;
        }

        @Override
        public ActionButton build() {
            return new ActionButtonImpl(this.label, this.tooltip, this.width, this.action);
        }
    }
}

