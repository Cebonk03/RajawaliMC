// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import java.util.ArrayList;
import io.sentry.util.Objects;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import io.sentry.IUnknownPropertiesConsumer;

public final class SdkVersion implements IUnknownPropertiesConsumer
{
    @NotNull
    private String name;
    @NotNull
    private String version;
    @Nullable
    private List<SentryPackage> packages;
    @Nullable
    private List<String> integrations;
    @Nullable
    private Map<String, Object> unknown;
    
    public SdkVersion(@NotNull final String name, @NotNull final String version) {
        this.name = Objects.requireNonNull(name, "name is required.");
        this.version = Objects.requireNonNull(version, "version is required.");
    }
    
    @Deprecated
    public SdkVersion() {
        this("", "");
    }
    
    @NotNull
    public String getVersion() {
        return this.version;
    }
    
    public void setVersion(@NotNull final String version) {
        this.version = Objects.requireNonNull(version, "version is required.");
    }
    
    @NotNull
    public String getName() {
        return this.name;
    }
    
    public void setName(@NotNull final String name) {
        this.name = Objects.requireNonNull(name, "name is required.");
    }
    
    public void addPackage(@NotNull final String name, @NotNull final String version) {
        Objects.requireNonNull(name, "name is required.");
        Objects.requireNonNull(version, "version is required.");
        final SentryPackage newPackage = new SentryPackage(name, version);
        if (this.packages == null) {
            this.packages = new ArrayList<SentryPackage>();
        }
        this.packages.add(newPackage);
    }
    
    public void addIntegration(@NotNull final String integration) {
        Objects.requireNonNull(integration, "integration is required.");
        if (this.integrations == null) {
            this.integrations = new ArrayList<String>();
        }
        this.integrations.add(integration);
    }
    
    @ApiStatus.Internal
    @Override
    public void acceptUnknownProperties(@NotNull final Map<String, Object> unknown) {
        this.unknown = unknown;
    }
    
    @Nullable
    public List<SentryPackage> getPackages() {
        return this.packages;
    }
    
    @Nullable
    public List<String> getIntegrations() {
        return this.integrations;
    }
    
    @NotNull
    public static SdkVersion updateSdkVersion(@Nullable SdkVersion sdk, @NotNull final String name, @NotNull final String version) {
        Objects.requireNonNull(name, "name is required.");
        Objects.requireNonNull(version, "version is required.");
        if (sdk == null) {
            sdk = new SdkVersion(name, version);
        }
        else {
            sdk.setName(name);
            sdk.setVersion(version);
        }
        return sdk;
    }
}
