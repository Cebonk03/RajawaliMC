// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.input;

import com.google.common.base.Preconditions;
import net.minecraft.commands.functions.StringTemplate;
import net.kyori.adventure.text.Component;

record BooleanDialogInputImpl(String key, Component label, boolean initial, String onTrue, String onFalse) implements BooleanDialogInput {
    public static final class BuilderImpl implements Builder
    {
        private final String key;
        private final Component label;
        private boolean initial;
        private String onTrue;
        private String onFalse;
        
        public BuilderImpl(final String key, final Component label) {
            this.initial = false;
            this.onTrue = "true";
            this.onFalse = "false";
            Preconditions.checkArgument(StringTemplate.isValidVariableName(key), (Object)"key must be a valid input name");
            this.key = key;
            this.label = label;
        }
        
        @Override
        public Builder initial(final boolean initial) {
            this.initial = initial;
            return this;
        }
        
        @Override
        public Builder onTrue(final String onTrue) {
            this.onTrue = onTrue;
            return this;
        }
        
        @Override
        public Builder onFalse(final String onFalse) {
            this.onFalse = onFalse;
            return this;
        }
        
        @Override
        public BooleanDialogInput build() {
            return new BooleanDialogInputImpl(this.key, this.label, this.initial, this.onTrue, this.onFalse);
        }
    }
}
