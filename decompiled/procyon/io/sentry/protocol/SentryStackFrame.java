// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import com.google.gson.annotations.SerializedName;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import java.util.List;
import io.sentry.IUnknownPropertiesConsumer;

public final class SentryStackFrame implements IUnknownPropertiesConsumer
{
    @Nullable
    private List<String> preContext;
    @Nullable
    private List<String> postContext;
    @Nullable
    private Map<String, String> vars;
    @Nullable
    private List<Integer> framesOmitted;
    @Nullable
    private String filename;
    @Nullable
    private String function;
    @Nullable
    private String module;
    @Nullable
    private Integer lineno;
    @Nullable
    private Integer colno;
    @Nullable
    private String absPath;
    @Nullable
    private String contextLine;
    @Nullable
    private Boolean inApp;
    @SerializedName("package")
    @Nullable
    private String _package;
    @SerializedName("native")
    @Nullable
    private Boolean _native;
    @Nullable
    private String platform;
    @Nullable
    private String imageAddr;
    @Nullable
    private String symbolAddr;
    @Nullable
    private String instructionAddr;
    @Nullable
    private Map<String, Object> unknown;
    @Nullable
    private String rawFunction;
    
    @Nullable
    public List<String> getPreContext() {
        return this.preContext;
    }
    
    public void setPreContext(@Nullable final List<String> preContext) {
        this.preContext = preContext;
    }
    
    @Nullable
    public List<String> getPostContext() {
        return this.postContext;
    }
    
    public void setPostContext(@Nullable final List<String> postContext) {
        this.postContext = postContext;
    }
    
    @Nullable
    public Map<String, String> getVars() {
        return this.vars;
    }
    
    public void setVars(@Nullable final Map<String, String> vars) {
        this.vars = vars;
    }
    
    @Nullable
    public List<Integer> getFramesOmitted() {
        return this.framesOmitted;
    }
    
    public void setFramesOmitted(@Nullable final List<Integer> framesOmitted) {
        this.framesOmitted = framesOmitted;
    }
    
    @Nullable
    public String getFilename() {
        return this.filename;
    }
    
    public void setFilename(@Nullable final String filename) {
        this.filename = filename;
    }
    
    @Nullable
    public String getFunction() {
        return this.function;
    }
    
    public void setFunction(@Nullable final String function) {
        this.function = function;
    }
    
    @Nullable
    public String getModule() {
        return this.module;
    }
    
    public void setModule(@Nullable final String module) {
        this.module = module;
    }
    
    @Nullable
    public Integer getLineno() {
        return this.lineno;
    }
    
    public void setLineno(@Nullable final Integer lineno) {
        this.lineno = lineno;
    }
    
    @Nullable
    public Integer getColno() {
        return this.colno;
    }
    
    public void setColno(@Nullable final Integer colno) {
        this.colno = colno;
    }
    
    @Nullable
    public String getAbsPath() {
        return this.absPath;
    }
    
    public void setAbsPath(@Nullable final String absPath) {
        this.absPath = absPath;
    }
    
    @Nullable
    public String getContextLine() {
        return this.contextLine;
    }
    
    public void setContextLine(@Nullable final String contextLine) {
        this.contextLine = contextLine;
    }
    
    @Nullable
    public Boolean isInApp() {
        return this.inApp;
    }
    
    public void setInApp(@Nullable final Boolean inApp) {
        this.inApp = inApp;
    }
    
    @Nullable
    public String getPackage() {
        return this._package;
    }
    
    public void setPackage(@Nullable final String _package) {
        this._package = _package;
    }
    
    @Nullable
    public String getPlatform() {
        return this.platform;
    }
    
    public void setPlatform(@Nullable final String platform) {
        this.platform = platform;
    }
    
    @Nullable
    public String getImageAddr() {
        return this.imageAddr;
    }
    
    public void setImageAddr(@Nullable final String imageAddr) {
        this.imageAddr = imageAddr;
    }
    
    @Nullable
    public String getSymbolAddr() {
        return this.symbolAddr;
    }
    
    public void setSymbolAddr(@Nullable final String symbolAddr) {
        this.symbolAddr = symbolAddr;
    }
    
    @Nullable
    public String getInstructionAddr() {
        return this.instructionAddr;
    }
    
    public void setInstructionAddr(@Nullable final String instructionAddr) {
        this.instructionAddr = instructionAddr;
    }
    
    @Nullable
    public Boolean isNative() {
        return this._native;
    }
    
    public void setNative(@Nullable final Boolean _native) {
        this._native = _native;
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = unknown;
    }
    
    @Nullable
    public String getRawFunction() {
        return this.rawFunction;
    }
    
    public void setRawFunction(@Nullable final String rawFunction) {
        this.rawFunction = rawFunction;
    }
}
