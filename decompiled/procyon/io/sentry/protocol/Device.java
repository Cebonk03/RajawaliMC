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
import java.util.TimeZone;
import java.util.Date;
import org.jetbrains.annotations.Nullable;
import io.sentry.IUnknownPropertiesConsumer;

public final class Device implements IUnknownPropertiesConsumer
{
    public static final String TYPE = "device";
    @Nullable
    private String name;
    @Nullable
    private String manufacturer;
    @Nullable
    private String brand;
    @Nullable
    private String family;
    @Nullable
    private String model;
    @Nullable
    private String modelId;
    @Nullable
    private String[] archs;
    @Nullable
    private Float batteryLevel;
    @Nullable
    private Boolean charging;
    @Nullable
    private Boolean online;
    @Nullable
    private DeviceOrientation orientation;
    @Nullable
    private Boolean simulator;
    @Nullable
    private Long memorySize;
    @Nullable
    private Long freeMemory;
    @Nullable
    private Long usableMemory;
    @Nullable
    private Boolean lowMemory;
    @Nullable
    private Long storageSize;
    @Nullable
    private Long freeStorage;
    @Nullable
    private Long externalStorageSize;
    @Nullable
    private Long externalFreeStorage;
    @Nullable
    private Integer screenWidthPixels;
    @Nullable
    private Integer screenHeightPixels;
    @Nullable
    private Float screenDensity;
    @Nullable
    private Integer screenDpi;
    @Nullable
    private Date bootTime;
    @Nullable
    private TimeZone timezone;
    @Nullable
    private String id;
    @Nullable
    private String language;
    @Nullable
    private String connectionType;
    @Nullable
    private Float batteryTemperature;
    @Nullable
    private Map<String, Object> unknown;
    
    public Device() {
    }
    
    Device(@NotNull final Device device) {
        this.name = device.name;
        this.manufacturer = device.manufacturer;
        this.brand = device.brand;
        this.family = device.family;
        this.model = device.model;
        this.modelId = device.modelId;
        this.charging = device.charging;
        this.online = device.online;
        this.orientation = device.orientation;
        this.simulator = device.simulator;
        this.memorySize = device.memorySize;
        this.freeMemory = device.freeMemory;
        this.usableMemory = device.usableMemory;
        this.lowMemory = device.lowMemory;
        this.storageSize = device.storageSize;
        this.freeStorage = device.freeStorage;
        this.externalStorageSize = device.externalStorageSize;
        this.externalFreeStorage = device.externalFreeStorage;
        this.screenWidthPixels = device.screenWidthPixels;
        this.screenHeightPixels = device.screenHeightPixels;
        this.screenDensity = device.screenDensity;
        this.screenDpi = device.screenDpi;
        this.bootTime = device.bootTime;
        this.id = device.id;
        this.language = device.language;
        this.connectionType = device.connectionType;
        this.batteryTemperature = device.batteryTemperature;
        this.batteryLevel = device.batteryLevel;
        final String[] archsRef = device.archs;
        this.archs = (String[])((archsRef != null) ? ((String[])archsRef.clone()) : null);
        final TimeZone timezoneRef = device.timezone;
        this.timezone = ((timezoneRef != null) ? ((TimeZone)timezoneRef.clone()) : null);
        this.unknown = CollectionUtils.newConcurrentHashMap(device.unknown);
    }
    
    @Nullable
    public String getName() {
        return this.name;
    }
    
    public void setName(@Nullable final String name) {
        this.name = name;
    }
    
    @Nullable
    public String getManufacturer() {
        return this.manufacturer;
    }
    
    public void setManufacturer(@Nullable final String manufacturer) {
        this.manufacturer = manufacturer;
    }
    
    @Nullable
    public String getBrand() {
        return this.brand;
    }
    
    public void setBrand(@Nullable final String brand) {
        this.brand = brand;
    }
    
    @Nullable
    public String getFamily() {
        return this.family;
    }
    
    public void setFamily(@Nullable final String family) {
        this.family = family;
    }
    
    @Nullable
    public String getModel() {
        return this.model;
    }
    
    public void setModel(@Nullable final String model) {
        this.model = model;
    }
    
    @Nullable
    public String getModelId() {
        return this.modelId;
    }
    
    public void setModelId(@Nullable final String modelId) {
        this.modelId = modelId;
    }
    
    @Nullable
    public Float getBatteryLevel() {
        return this.batteryLevel;
    }
    
    public void setBatteryLevel(@Nullable final Float batteryLevel) {
        this.batteryLevel = batteryLevel;
    }
    
    @Nullable
    public Boolean isCharging() {
        return this.charging;
    }
    
    public void setCharging(@Nullable final Boolean charging) {
        this.charging = charging;
    }
    
    @Nullable
    public Boolean isOnline() {
        return this.online;
    }
    
    public void setOnline(@Nullable final Boolean online) {
        this.online = online;
    }
    
    @Nullable
    public DeviceOrientation getOrientation() {
        return this.orientation;
    }
    
    public void setOrientation(@Nullable final DeviceOrientation orientation) {
        this.orientation = orientation;
    }
    
    @Nullable
    public Boolean isSimulator() {
        return this.simulator;
    }
    
    public void setSimulator(@Nullable final Boolean simulator) {
        this.simulator = simulator;
    }
    
    @Nullable
    public Long getMemorySize() {
        return this.memorySize;
    }
    
    public void setMemorySize(@Nullable final Long memorySize) {
        this.memorySize = memorySize;
    }
    
    @Nullable
    public Long getFreeMemory() {
        return this.freeMemory;
    }
    
    public void setFreeMemory(@Nullable final Long freeMemory) {
        this.freeMemory = freeMemory;
    }
    
    @Nullable
    public Long getUsableMemory() {
        return this.usableMemory;
    }
    
    public void setUsableMemory(@Nullable final Long usableMemory) {
        this.usableMemory = usableMemory;
    }
    
    @Nullable
    public Boolean isLowMemory() {
        return this.lowMemory;
    }
    
    public void setLowMemory(@Nullable final Boolean lowMemory) {
        this.lowMemory = lowMemory;
    }
    
    @Nullable
    public Long getStorageSize() {
        return this.storageSize;
    }
    
    public void setStorageSize(@Nullable final Long storageSize) {
        this.storageSize = storageSize;
    }
    
    @Nullable
    public Long getFreeStorage() {
        return this.freeStorage;
    }
    
    public void setFreeStorage(@Nullable final Long freeStorage) {
        this.freeStorage = freeStorage;
    }
    
    @Nullable
    public Long getExternalStorageSize() {
        return this.externalStorageSize;
    }
    
    public void setExternalStorageSize(@Nullable final Long externalStorageSize) {
        this.externalStorageSize = externalStorageSize;
    }
    
    @Nullable
    public Long getExternalFreeStorage() {
        return this.externalFreeStorage;
    }
    
    public void setExternalFreeStorage(@Nullable final Long externalFreeStorage) {
        this.externalFreeStorage = externalFreeStorage;
    }
    
    @Nullable
    public Float getScreenDensity() {
        return this.screenDensity;
    }
    
    public void setScreenDensity(@Nullable final Float screenDensity) {
        this.screenDensity = screenDensity;
    }
    
    @Nullable
    public Integer getScreenDpi() {
        return this.screenDpi;
    }
    
    public void setScreenDpi(@Nullable final Integer screenDpi) {
        this.screenDpi = screenDpi;
    }
    
    @Nullable
    public Date getBootTime() {
        final Date bootTimeRef = this.bootTime;
        return (bootTimeRef != null) ? ((Date)bootTimeRef.clone()) : null;
    }
    
    public void setBootTime(@Nullable final Date bootTime) {
        this.bootTime = bootTime;
    }
    
    @Nullable
    public TimeZone getTimezone() {
        return this.timezone;
    }
    
    public void setTimezone(@Nullable final TimeZone timezone) {
        this.timezone = timezone;
    }
    
    @Nullable
    public String[] getArchs() {
        return this.archs;
    }
    
    public void setArchs(@Nullable final String[] archs) {
        this.archs = archs;
    }
    
    @Nullable
    public Integer getScreenWidthPixels() {
        return this.screenWidthPixels;
    }
    
    public void setScreenWidthPixels(@Nullable final Integer screenWidthPixels) {
        this.screenWidthPixels = screenWidthPixels;
    }
    
    @Nullable
    public Integer getScreenHeightPixels() {
        return this.screenHeightPixels;
    }
    
    public void setScreenHeightPixels(@Nullable final Integer screenHeightPixels) {
        this.screenHeightPixels = screenHeightPixels;
    }
    
    @Nullable
    public String getId() {
        return this.id;
    }
    
    public void setId(@Nullable final String id) {
        this.id = id;
    }
    
    @Nullable
    public String getLanguage() {
        return this.language;
    }
    
    public void setLanguage(@Nullable final String language) {
        this.language = language;
    }
    
    @Nullable
    public String getConnectionType() {
        return this.connectionType;
    }
    
    public void setConnectionType(@Nullable final String connectionType) {
        this.connectionType = connectionType;
    }
    
    @Nullable
    public Float getBatteryTemperature() {
        return this.batteryTemperature;
    }
    
    public void setBatteryTemperature(@Nullable final Float batteryTemperature) {
        this.batteryTemperature = batteryTemperature;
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
    
    public enum DeviceOrientation
    {
        PORTRAIT, 
        LANDSCAPE;
    }
}
