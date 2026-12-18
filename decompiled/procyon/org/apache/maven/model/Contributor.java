// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.util.LinkedHashMap;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Map;
import java.util.Properties;
import java.util.List;
import java.io.Serializable;

public class Contributor implements Serializable, Cloneable, InputLocationTracker
{
    private String name;
    private String email;
    private String url;
    private String organization;
    private String organizationUrl;
    private List<String> roles;
    private String timezone;
    private Properties properties;
    private Map<Object, InputLocation> locations;
    private InputLocation location;
    private InputLocation nameLocation;
    private InputLocation emailLocation;
    private InputLocation urlLocation;
    private InputLocation organizationLocation;
    private InputLocation organizationUrlLocation;
    private InputLocation rolesLocation;
    private InputLocation timezoneLocation;
    private InputLocation propertiesLocation;
    
    public void addProperty(final String key, final String value) {
        this.getProperties().put(key, value);
    }
    
    public void addRole(final String string) {
        this.getRoles().add(string);
    }
    
    public Contributor clone() {
        try {
            final Contributor copy = (Contributor)super.clone();
            if (this.roles != null) {
                (copy.roles = new ArrayList<String>()).addAll(this.roles);
            }
            if (this.properties != null) {
                copy.properties = (Properties)this.properties.clone();
            }
            if (copy.locations != null) {
                copy.locations = new LinkedHashMap<Object, InputLocation>(copy.locations);
            }
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public String getEmail() {
        return this.email;
    }
    
    @Override
    public InputLocation getLocation(final Object key) {
        if (!(key instanceof String)) {
            return this.getOtherLocation(key);
        }
        final String s = (String)key;
        switch (s) {
            case "": {
                return this.location;
            }
            case "name": {
                return this.nameLocation;
            }
            case "email": {
                return this.emailLocation;
            }
            case "url": {
                return this.urlLocation;
            }
            case "organization": {
                return this.organizationLocation;
            }
            case "organizationUrl": {
                return this.organizationUrlLocation;
            }
            case "roles": {
                return this.rolesLocation;
            }
            case "timezone": {
                return this.timezoneLocation;
            }
            case "properties": {
                return this.propertiesLocation;
            }
            default: {
                return this.getOtherLocation(key);
            }
        }
    }
    
    public String getName() {
        return this.name;
    }
    
    public String getOrganization() {
        return this.organization;
    }
    
    public String getOrganizationUrl() {
        return this.organizationUrl;
    }
    
    @Override
    public void setLocation(final Object key, final InputLocation location) {
        if (!(key instanceof String)) {
            this.setOtherLocation(key, location);
            return;
        }
        final String s = (String)key;
        switch (s) {
            case "": {
                this.location = location;
                return;
            }
            case "name": {
                this.nameLocation = location;
                return;
            }
            case "email": {
                this.emailLocation = location;
                return;
            }
            case "url": {
                this.urlLocation = location;
                return;
            }
            case "organization": {
                this.organizationLocation = location;
                return;
            }
            case "organizationUrl": {
                this.organizationUrlLocation = location;
                return;
            }
            case "roles": {
                this.rolesLocation = location;
                return;
            }
            case "timezone": {
                this.timezoneLocation = location;
                return;
            }
            case "properties": {
                this.propertiesLocation = location;
                return;
            }
            default: {
                this.setOtherLocation(key, location);
            }
        }
    }
    
    public void setOtherLocation(final Object key, final InputLocation location) {
        if (location != null) {
            if (this.locations == null) {
                this.locations = new LinkedHashMap<Object, InputLocation>();
            }
            this.locations.put(key, location);
        }
    }
    
    private InputLocation getOtherLocation(final Object key) {
        return (this.locations != null) ? this.locations.get(key) : null;
    }
    
    public Properties getProperties() {
        if (this.properties == null) {
            this.properties = new Properties();
        }
        return this.properties;
    }
    
    public List<String> getRoles() {
        if (this.roles == null) {
            this.roles = new ArrayList<String>();
        }
        return this.roles;
    }
    
    public String getTimezone() {
        return this.timezone;
    }
    
    public String getUrl() {
        return this.url;
    }
    
    public void removeRole(final String string) {
        this.getRoles().remove(string);
    }
    
    public void setEmail(final String email) {
        this.email = email;
    }
    
    public void setName(final String name) {
        this.name = name;
    }
    
    public void setOrganization(final String organization) {
        this.organization = organization;
    }
    
    public void setOrganizationUrl(final String organizationUrl) {
        this.organizationUrl = organizationUrl;
    }
    
    public void setProperties(final Properties properties) {
        this.properties = properties;
    }
    
    public void setRoles(final List<String> roles) {
        this.roles = roles;
    }
    
    public void setTimezone(final String timezone) {
        this.timezone = timezone;
    }
    
    public void setUrl(final String url) {
        this.url = url;
    }
    
    @Override
    public String toString() {
        return "Contributor {name=" + this.name + ", email=" + this.email + "}";
    }
}
