// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.building;

import org.apache.maven.model.resolution.WorkspaceModelResolver;
import org.apache.maven.model.resolution.ModelResolver;
import java.util.Date;
import java.util.Properties;
import org.apache.maven.model.Profile;
import java.util.List;
import java.io.File;
import org.apache.maven.model.Model;

public interface ModelBuildingRequest
{
    public static final int VALIDATION_LEVEL_MINIMAL = 0;
    public static final int VALIDATION_LEVEL_MAVEN_2_0 = 20;
    public static final int VALIDATION_LEVEL_MAVEN_3_0 = 30;
    public static final int VALIDATION_LEVEL_MAVEN_3_1 = 31;
    public static final int VALIDATION_LEVEL_STRICT = 30;
    
    Model getRawModel();
    
    ModelBuildingRequest setRawModel(final Model p0);
    
    ModelSource getModelSource();
    
    ModelBuildingRequest setModelSource(final ModelSource p0);
    
    File getPomFile();
    
    ModelBuildingRequest setPomFile(final File p0);
    
    int getValidationLevel();
    
    ModelBuildingRequest setValidationLevel(final int p0);
    
    boolean isProcessPlugins();
    
    ModelBuildingRequest setProcessPlugins(final boolean p0);
    
    boolean isTwoPhaseBuilding();
    
    ModelBuildingRequest setTwoPhaseBuilding(final boolean p0);
    
    boolean isLocationTracking();
    
    ModelBuildingRequest setLocationTracking(final boolean p0);
    
    List<Profile> getProfiles();
    
    ModelBuildingRequest setProfiles(final List<Profile> p0);
    
    List<String> getActiveProfileIds();
    
    ModelBuildingRequest setActiveProfileIds(final List<String> p0);
    
    List<String> getInactiveProfileIds();
    
    ModelBuildingRequest setInactiveProfileIds(final List<String> p0);
    
    Properties getSystemProperties();
    
    ModelBuildingRequest setSystemProperties(final Properties p0);
    
    Properties getUserProperties();
    
    ModelBuildingRequest setUserProperties(final Properties p0);
    
    Date getBuildStartTime();
    
    ModelBuildingRequest setBuildStartTime(final Date p0);
    
    ModelResolver getModelResolver();
    
    ModelBuildingRequest setModelResolver(final ModelResolver p0);
    
    ModelBuildingListener getModelBuildingListener();
    
    ModelBuildingRequest setModelBuildingListener(final ModelBuildingListener p0);
    
    ModelCache getModelCache();
    
    ModelBuildingRequest setModelCache(final ModelCache p0);
    
    WorkspaceModelResolver getWorkspaceModelResolver();
    
    ModelBuildingRequest setWorkspaceModelResolver(final WorkspaceModelResolver p0);
}
