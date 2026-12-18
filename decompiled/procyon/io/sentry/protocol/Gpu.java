// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.TestOnly;
import io.sentry.util.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import io.sentry.IUnknownPropertiesConsumer;

public final class Gpu implements IUnknownPropertiesConsumer
{
    public static final String TYPE = "gpu";
    @Nullable
    private String name;
    @Nullable
    private Integer id;
    @Nullable
    private Integer vendorId;
    @Nullable
    private String vendorName;
    @Nullable
    private Integer memorySize;
    @Nullable
    private String apiType;
    @Nullable
    private Boolean multiThreadedRendering;
    @Nullable
    private String version;
    @Nullable
    private String npotSupport;
    @Nullable
    private Map<String, Object> unknown;
    
    public Gpu() {
    }
    
    Gpu(@NotNull final Gpu gpu) {
        this.name = gpu.name;
        this.id = gpu.id;
        this.vendorId = gpu.vendorId;
        this.vendorName = gpu.vendorName;
        this.memorySize = gpu.memorySize;
        this.apiType = gpu.apiType;
        this.multiThreadedRendering = gpu.multiThreadedRendering;
        this.version = gpu.version;
        this.npotSupport = gpu.npotSupport;
        this.unknown = CollectionUtils.newConcurrentHashMap(gpu.unknown);
    }
    
    @Nullable
    public String getName() {
        return this.name;
    }
    
    public void setName(final String name) {
        this.name = name;
    }
    
    @Nullable
    public Integer getId() {
        return this.id;
    }
    
    public void setId(final Integer id) {
        this.id = id;
    }
    
    @Nullable
    public Integer getVendorId() {
        return this.vendorId;
    }
    
    public void setVendorId(final Integer vendorId) {
        this.vendorId = vendorId;
    }
    
    @Nullable
    public String getVendorName() {
        return this.vendorName;
    }
    
    public void setVendorName(@Nullable final String vendorName) {
        this.vendorName = vendorName;
    }
    
    @Nullable
    public Integer getMemorySize() {
        return this.memorySize;
    }
    
    public void setMemorySize(@Nullable final Integer memorySize) {
        this.memorySize = memorySize;
    }
    
    @Nullable
    public String getApiType() {
        return this.apiType;
    }
    
    public void setApiType(@Nullable final String apiType) {
        this.apiType = apiType;
    }
    
    @Nullable
    public Boolean isMultiThreadedRendering() {
        return this.multiThreadedRendering;
    }
    
    public void setMultiThreadedRendering(@Nullable final Boolean multiThreadedRendering) {
        this.multiThreadedRendering = multiThreadedRendering;
    }
    
    @Nullable
    public String getVersion() {
        return this.version;
    }
    
    public void setVersion(@Nullable final String version) {
        this.version = version;
    }
    
    @Nullable
    public String getNpotSupport() {
        return this.npotSupport;
    }
    
    public void setNpotSupport(@Nullable final String npotSupport) {
        this.npotSupport = npotSupport;
    }
    
    @TestOnly
    @Nullable
    Map<String, Object> getUnknown() {
        return this.unknown;
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = new ConcurrentHashMap<String, Object>(unknown);
    }
}
