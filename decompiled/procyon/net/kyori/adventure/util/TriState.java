// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.util;

import org.jetbrains.annotations.NotNull;
import java.util.function.BooleanSupplier;
import org.jetbrains.annotations.Nullable;

public enum TriState
{
    NOT_SET, 
    FALSE, 
    TRUE;
    
    @Nullable
    public Boolean toBoolean() {
        switch (TriState.TriState$1.$SwitchMap$net$kyori$adventure$util$TriState[this.ordinal()]) {
            case 1: {
                return Boolean.TRUE;
            }
            case 2: {
                return Boolean.FALSE;
            }
            default: {
                return null;
            }
        }
    }
    
    public boolean toBooleanOrElse(final boolean other) {
        switch (TriState.TriState$1.$SwitchMap$net$kyori$adventure$util$TriState[this.ordinal()]) {
            case 1: {
                return true;
            }
            case 2: {
                return false;
            }
            default: {
                return other;
            }
        }
    }
    
    public boolean toBooleanOrElseGet(@NotNull final BooleanSupplier supplier) {
        switch (TriState.TriState$1.$SwitchMap$net$kyori$adventure$util$TriState[this.ordinal()]) {
            case 1: {
                return true;
            }
            case 2: {
                return false;
            }
            default: {
                return supplier.getAsBoolean();
            }
        }
    }
    
    @NotNull
    public static TriState byBoolean(final boolean value) {
        return value ? TriState.TRUE : TriState.FALSE;
    }
    
    @NotNull
    public static TriState byBoolean(@Nullable final Boolean value) {
        return (value == null) ? TriState.NOT_SET : byBoolean((boolean)value);
    }
}
