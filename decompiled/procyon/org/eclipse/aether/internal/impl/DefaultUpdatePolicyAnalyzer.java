// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.slf4j.LoggerFactory;
import java.util.Calendar;
import java.util.Objects;
import org.eclipse.aether.RepositorySystemSession;
import org.slf4j.Logger;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.impl.UpdatePolicyAnalyzer;

@Singleton
@Named
public class DefaultUpdatePolicyAnalyzer implements UpdatePolicyAnalyzer
{
    private static final Logger LOGGER;
    
    @Override
    public String getEffectiveUpdatePolicy(final RepositorySystemSession session, final String policy1, final String policy2) {
        Objects.requireNonNull(session, "session cannot be null");
        return (this.ordinalOfUpdatePolicy(policy1) < this.ordinalOfUpdatePolicy(policy2)) ? policy1 : policy2;
    }
    
    private int ordinalOfUpdatePolicy(final String policy) {
        if ("daily".equals(policy)) {
            return 1440;
        }
        if ("always".equals(policy)) {
            return 0;
        }
        if (policy != null && policy.startsWith("interval")) {
            return this.getMinutes(policy);
        }
        return Integer.MAX_VALUE;
    }
    
    @Override
    public boolean isUpdatedRequired(final RepositorySystemSession session, final long lastModified, String policy) {
        Objects.requireNonNull(session, "session cannot be null");
        if (policy == null) {
            policy = "";
        }
        boolean checkForUpdates;
        if ("always".equals(policy)) {
            checkForUpdates = true;
        }
        else if ("daily".equals(policy)) {
            final Calendar cal = Calendar.getInstance();
            cal.set(11, 0);
            cal.set(12, 0);
            cal.set(13, 0);
            cal.set(14, 0);
            checkForUpdates = (cal.getTimeInMillis() > lastModified);
        }
        else if (policy.startsWith("interval")) {
            final int minutes = this.getMinutes(policy);
            final Calendar cal2 = Calendar.getInstance();
            cal2.add(12, -minutes);
            checkForUpdates = (cal2.getTimeInMillis() > lastModified);
        }
        else {
            checkForUpdates = false;
            if (!"never".equals(policy)) {
                DefaultUpdatePolicyAnalyzer.LOGGER.warn("Unknown repository update policy '{}', assuming '{}'", policy, "never");
            }
        }
        return checkForUpdates;
    }
    
    private int getMinutes(final String policy) {
        int minutes;
        try {
            final String s = policy.substring("interval".length() + 1);
            minutes = Integer.parseInt(s);
        }
        catch (final RuntimeException e) {
            minutes = 1440;
            DefaultUpdatePolicyAnalyzer.LOGGER.warn("Non-parseable repository update policy '{}', assuming '{}:1440'", policy, "interval");
        }
        return minutes;
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(DefaultUpdatePolicyAnalyzer.class);
    }
}
