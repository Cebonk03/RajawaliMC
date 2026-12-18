// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.profile;

import java.io.File;
import java.util.Map;
import java.util.List;

public interface ProfileActivationContext
{
    public static final String PROPERTY_NAME_PACKAGING = "packaging";
    
    List<String> getActiveProfileIds();
    
    List<String> getInactiveProfileIds();
    
    Map<String, String> getSystemProperties();
    
    Map<String, String> getUserProperties();
    
    File getProjectDirectory();
    
    Map<String, String> getProjectProperties();
}
