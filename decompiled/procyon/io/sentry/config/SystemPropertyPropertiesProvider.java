// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.config;

final class SystemPropertyPropertiesProvider extends AbstractPropertiesProvider
{
    private static final String PREFIX = "sentry.";
    
    public SystemPropertyPropertiesProvider() {
        super("sentry.", System.getProperties());
    }
}
