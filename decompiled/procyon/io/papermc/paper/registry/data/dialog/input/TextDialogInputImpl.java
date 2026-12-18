// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.input;

import net.minecraft.commands.functions.StringTemplate;
import com.google.common.base.Preconditions;
import net.kyori.adventure.text.Component;

record TextDialogInputImpl(String key, int width, Component label, boolean labelVisible, String initial, int maxLength, MultilineOptions multiline) implements TextDialogInput {
    record MultilineOptionsImpl(Integer maxLines, Integer height) implements MultilineOptions {
        public MultilineOptionsImpl {
            Preconditions.checkArgument(maxLines == null || maxLines > 0, (Object)"maxLines must be null or greater than 0");
            Preconditions.checkArgument(height == null || (height >= 1 && height <= 512), (Object)"height must be null or between 1 and 512");
        }
    }
    
    public static final class BuilderImpl implements Builder
    {
        private final String key;
        private int width;
        private final Component label;
        private boolean labelVisible;
        private String initial;
        private int maxLength;
        private MultilineOptions multiline;
        
        public BuilderImpl(final String key, final Component label) {
            this.width = 200;
            this.labelVisible = true;
            this.initial = "";
            this.maxLength = 32;
            this.multiline = null;
            Preconditions.checkArgument(StringTemplate.isValidVariableName(key), (Object)"key must be a valid input name");
            this.key = key;
            this.label = label;
        }
        
        @Override
        public Builder width(final int width) {
            Preconditions.checkArgument(width >= 1 && width <= 1024, (Object)"width must be between 1 and 1024");
            this.width = width;
            return this;
        }
        
        @Override
        public Builder labelVisible(final boolean labelVisible) {
            this.labelVisible = labelVisible;
            return this;
        }
        
        @Override
        public Builder initial(final String initial) {
            this.initial = initial;
            return this;
        }
        
        @Override
        public Builder maxLength(final int maxLength) {
            Preconditions.checkArgument(maxLength > 0, (Object)"maxLength must be greater than 0");
            this.maxLength = maxLength;
            return this;
        }
        
        @Override
        public Builder multiline(final MultilineOptions multiline) {
            this.multiline = multiline;
            return this;
        }
        
        @Override
        public TextDialogInput build() {
            Preconditions.checkState(this.initial.length() <= this.maxLength, (Object)"The initial value must be less than or equal to the maximum length.");
            return new TextDialogInputImpl(this.key, this.width, this.label, this.labelVisible, this.initial, this.maxLength, this.multiline);
        }
    }
}
