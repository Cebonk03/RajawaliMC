/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.type;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.type.MultiActionType;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record MultiActionTypeImpl(List<ActionButton> actions, @Nullable ActionButton exitAction, int columns) implements MultiActionType
{
    private static transient /* synthetic */ String COTscONKwq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MultiActionTypeImpl(List<ActionButton> actions, @Nullable ActionButton exitAction, int columns) {
        actions = List.copyOf(actions);
    }

    public static final class BuilderImpl
    implements MultiActionType.Builder {
        private final List<ActionButton> actions;
        private @Nullable ActionButton exitAction = null;
        private int columns = 2;
        private static transient /* synthetic */ String KaTiUifPCS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public BuilderImpl(List<ActionButton> actions) {
            Preconditions.checkArgument(!actions.isEmpty(), "actions cannot be empty");
            this.actions = actions;
        }

        @Override
        public MultiActionType.Builder exitAction(@Nullable ActionButton exitAction) {
            this.exitAction = exitAction;
            return this;
        }

        @Override
        public MultiActionType.Builder columns(int columns) {
            Preconditions.checkArgument(columns > 0, "columns must be greater than 0");
            this.columns = columns;
            return this;
        }

        @Override
        public MultiActionType build() {
            return new MultiActionTypeImpl(this.actions, this.exitAction, this.columns);
        }
    }
}

