// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.input;

import com.google.common.base.Preconditions;
import net.minecraft.commands.functions.StringTemplate;
import net.kyori.adventure.text.Component;

record NumberRangeDialogInputImpl(String key, int width, Component label, String labelFormat, float start, float end, Float initial, Float step) implements NumberRangeDialogInput {
    public static final class BuilderImpl implements Builder
    {
        private final String key;
        private final Component label;
        private final float start;
        private final float end;
        private int width;
        private String labelFormat;
        private Float initial;
        private Float step;
        
        public BuilderImpl(final String key, final Component label, final float start, final float end) {
            this.width = 200;
            this.labelFormat = "options.generic_value";
            this.initial = null;
            this.step = null;
            Preconditions.checkArgument(StringTemplate.isValidVariableName(key), (Object)"key must be a valid input name");
            this.key = key;
            this.label = label;
            this.start = start;
            this.end = end;
        }
        
        @Override
        public BuilderImpl width(final int width) {
            Preconditions.checkArgument(width >= 1 && width <= 1024, (Object)"width must be between 1 and 1024");
            this.width = width;
            return this;
        }
        
        @Override
        public BuilderImpl labelFormat(final String labelFormat) {
            this.labelFormat = labelFormat;
            return this;
        }
        
        @Override
        public BuilderImpl initial(final Float initial) {
            if (initial != null) {
                Preconditions.checkArgument(initial >= this.start && initial <= this.end, (Object)"initial must be within the range");
            }
            this.initial = initial;
            return this;
        }
        
        @Override
        public BuilderImpl step(final Float step) {
            Preconditions.checkArgument(step == null || step > 0.0f, (Object)"step must be null or greater than 0");
            this.step = step;
            return this;
        }
        
        @Override
        public NumberRangeDialogInput build() {
            return new NumberRangeDialogInputImpl(this.key, this.width, this.label, this.labelFormat, this.start, this.end, this.initial, this.step);
        }
    }
}
