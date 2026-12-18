// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import java.util.List;
import io.sentry.IUnknownPropertiesConsumer;

public final class SentryStackTrace implements IUnknownPropertiesConsumer
{
    @Nullable
    private List<SentryStackFrame> frames;
    @Nullable
    private Map<String, String> registers;
    @Nullable
    private Boolean snapshot;
    @Nullable
    private Map<String, Object> unknown;
    
    public SentryStackTrace() {
    }
    
    public SentryStackTrace(@Nullable final List<SentryStackFrame> frames) {
        this.frames = frames;
    }
    
    @Nullable
    public List<SentryStackFrame> getFrames() {
        return this.frames;
    }
    
    public void setFrames(@Nullable final List<SentryStackFrame> frames) {
        this.frames = frames;
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = unknown;
    }
    
    @Nullable
    public Map<String, String> getRegisters() {
        return this.registers;
    }
    
    public void setRegisters(@Nullable final Map<String, String> registers) {
        this.registers = registers;
    }
    
    @Nullable
    public Boolean getSnapshot() {
        return this.snapshot;
    }
    
    public void setSnapshot(@Nullable final Boolean snapshot) {
        this.snapshot = snapshot;
    }
}
