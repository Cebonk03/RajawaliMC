// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.scores;

import java.util.Objects;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.Component;

record PlayerScoreEntry(String owner, int value, Component display, NumberFormat numberFormatOverride) {
    public boolean isHidden() {
        return this.owner.startsWith("#");
    }
    
    public Component ownerName() {
        return (this.display != null) ? this.display : Component.literal(this.owner());
    }
    
    public MutableComponent formatValue(final NumberFormat format) {
        return Objects.requireNonNullElse(this.numberFormatOverride, format).format(this.value);
    }
}
