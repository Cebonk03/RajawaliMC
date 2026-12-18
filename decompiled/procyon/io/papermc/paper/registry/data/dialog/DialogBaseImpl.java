// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog;

import java.util.Collections;
import java.util.Collection;
import com.google.common.base.Preconditions;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import java.util.List;
import net.kyori.adventure.text.Component;

record DialogBaseImpl(Component title, Component externalTitle, boolean canCloseWithEscape, boolean pause, DialogAfterAction afterAction, List<DialogBody> body, List<DialogInput> inputs) implements DialogBase {
    public DialogBaseImpl {
        Preconditions.checkArgument(!pause || afterAction != DialogAfterAction.NONE, (Object)"Dialogs that pause the game must use after_action values that unpause it after user action!");
        body = List.copyOf((Collection<? extends DialogBody>)body);
        inputs = List.copyOf((Collection<? extends DialogInput>)inputs);
    }
    
    public static final class BuilderImpl implements Builder
    {
        private final Component title;
        private Component externalTitle;
        private boolean canCloseWithEscape;
        private boolean pause;
        private DialogAfterAction afterAction;
        private List<DialogBody> body;
        private List<DialogInput> inputs;
        
        public BuilderImpl(final Component title) {
            this.canCloseWithEscape = true;
            this.pause = true;
            this.afterAction = DialogAfterAction.CLOSE;
            this.body = Collections.emptyList();
            this.inputs = Collections.emptyList();
            this.title = title;
        }
        
        @Override
        public BuilderImpl externalTitle(final Component externalTitle) {
            this.externalTitle = externalTitle;
            return this;
        }
        
        @Override
        public BuilderImpl canCloseWithEscape(final boolean canCloseWithEscape) {
            this.canCloseWithEscape = canCloseWithEscape;
            return this;
        }
        
        @Override
        public BuilderImpl pause(final boolean pause) {
            this.pause = pause;
            return this;
        }
        
        @Override
        public BuilderImpl afterAction(final DialogAfterAction afterAction) {
            this.afterAction = afterAction;
            return this;
        }
        
        @Override
        public BuilderImpl body(final List<? extends DialogBody> body) {
            this.body = List.copyOf((Collection<? extends DialogBody>)body);
            return this;
        }
        
        @Override
        public BuilderImpl inputs(final List<? extends DialogInput> inputs) {
            this.inputs = List.copyOf((Collection<? extends DialogInput>)inputs);
            return this;
        }
        
        @Override
        public DialogBase build() {
            return new DialogBaseImpl(this.title, this.externalTitle, this.canCloseWithEscape, this.pause, this.afterAction, this.body, this.inputs);
        }
    }
}
