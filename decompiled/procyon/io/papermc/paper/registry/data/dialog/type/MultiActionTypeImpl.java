// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.type;

import com.google.common.base.Preconditions;
import java.util.Collection;
import io.papermc.paper.registry.data.dialog.ActionButton;
import java.util.List;

record MultiActionTypeImpl(List<ActionButton> actions, ActionButton exitAction, int columns) implements MultiActionType {
    public MultiActionTypeImpl {
        actions = List.copyOf((Collection<? extends ActionButton>)actions);
    }
    
    public static final class BuilderImpl implements Builder
    {
        private final List<ActionButton> actions;
        private ActionButton exitAction;
        private int columns;
        
        public BuilderImpl(final List<ActionButton> actions) {
            this.exitAction = null;
            this.columns = 2;
            Preconditions.checkArgument(!actions.isEmpty(), (Object)"actions cannot be empty");
            this.actions = actions;
        }
        
        @Override
        public Builder exitAction(final ActionButton exitAction) {
            this.exitAction = exitAction;
            return this;
        }
        
        @Override
        public Builder columns(final int columns) {
            Preconditions.checkArgument(columns > 0, (Object)"columns must be greater than 0");
            this.columns = columns;
            return this;
        }
        
        @Override
        public MultiActionType build() {
            return new MultiActionTypeImpl(this.actions, this.exitAction, this.columns);
        }
    }
}
