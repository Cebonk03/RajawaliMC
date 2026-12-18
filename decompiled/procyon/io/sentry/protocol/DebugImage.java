// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import io.sentry.IUnknownPropertiesConsumer;

public final class DebugImage implements IUnknownPropertiesConsumer
{
    public static final String PROGUARD = "proguard";
    @Nullable
    private String uuid;
    @Nullable
    private String type;
    @Nullable
    private String debugId;
    @Nullable
    private String debugFile;
    @Nullable
    private String codeId;
    @Nullable
    private String codeFile;
    @Nullable
    private String imageAddr;
    @Nullable
    private Long imageSize;
    @Nullable
    private String arch;
    @Nullable
    private Map<String, Object> unknown;
    
    @Nullable
    public String getUuid() {
        return this.uuid;
    }
    
    public void setUuid(@Nullable final String uuid) {
        this.uuid = uuid;
    }
    
    @Nullable
    public String getType() {
        return this.type;
    }
    
    public void setType(@Nullable final String type) {
        this.type = type;
    }
    
    @Nullable
    public String getDebugId() {
        return this.debugId;
    }
    
    public void setDebugId(@Nullable final String debugId) {
        this.debugId = debugId;
    }
    
    @Nullable
    public String getDebugFile() {
        return this.debugFile;
    }
    
    public void setDebugFile(@Nullable final String debugFile) {
        this.debugFile = debugFile;
    }
    
    @Nullable
    public String getCodeFile() {
        return this.codeFile;
    }
    
    public void setCodeFile(@Nullable final String codeFile) {
        this.codeFile = codeFile;
    }
    
    @Nullable
    public String getImageAddr() {
        return this.imageAddr;
    }
    
    public void setImageAddr(@Nullable final String imageAddr) {
        this.imageAddr = imageAddr;
    }
    
    @Nullable
    public Long getImageSize() {
        return this.imageSize;
    }
    
    public void setImageSize(@Nullable final Long imageSize) {
        this.imageSize = imageSize;
    }
    
    public void setImageSize(final long imageSize) {
        this.imageSize = imageSize;
    }
    
    @Nullable
    public String getArch() {
        return this.arch;
    }
    
    public void setArch(@Nullable final String arch) {
        this.arch = arch;
    }
    
    @Nullable
    public String getCodeId() {
        return this.codeId;
    }
    
    public void setCodeId(@Nullable final String codeId) {
        this.codeId = codeId;
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = unknown;
    }
}
