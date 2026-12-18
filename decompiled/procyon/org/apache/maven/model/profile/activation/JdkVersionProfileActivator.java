// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.profile.activation;

import java.util.Collection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.apache.maven.model.Activation;
import org.apache.maven.model.building.ModelProblemCollectorRequest;
import org.apache.maven.model.building.ModelProblem;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.profile.ProfileActivationContext;
import org.apache.maven.model.Profile;
import java.util.regex.Pattern;
import javax.inject.Singleton;
import javax.inject.Named;

@Named("jdk-version")
@Singleton
public class JdkVersionProfileActivator implements ProfileActivator
{
    private static final Pattern FILTER_1;
    private static final Pattern FILTER_2;
    private static final Pattern FILTER_3;
    
    @Override
    public boolean isActive(final Profile profile, final ProfileActivationContext context, final ModelProblemCollector problems) {
        final Activation activation = profile.getActivation();
        if (activation == null) {
            return false;
        }
        final String jdk = activation.getJdk();
        if (jdk == null) {
            return false;
        }
        final String version = context.getSystemProperties().get("java.version");
        if (version == null || version.length() <= 0) {
            problems.add(new ModelProblemCollectorRequest(ModelProblem.Severity.ERROR, ModelProblem.Version.BASE).setMessage("Failed to determine Java version for profile " + profile.getId()).setLocation(activation.getLocation((Object)"jdk")));
            return false;
        }
        if (jdk.startsWith("!")) {
            return !version.startsWith(jdk.substring(1));
        }
        if (isRange(jdk)) {
            return isInRange(version, getRange(jdk));
        }
        return version.startsWith(jdk);
    }
    
    @Override
    public boolean presentInConfig(final Profile profile, final ProfileActivationContext context, final ModelProblemCollector problems) {
        final Activation activation = profile.getActivation();
        if (activation == null) {
            return false;
        }
        final String jdk = activation.getJdk();
        return jdk != null;
    }
    
    private static boolean isInRange(final String value, final List<JdkVersionProfileActivator.RangeValue> range) {
        final int leftRelation = getRelationOrder(value, range.get(0), true);
        return leftRelation == 0 || (leftRelation >= 0 && getRelationOrder(value, range.get(1), false) <= 0);
    }
    
    private static int getRelationOrder(String value, final JdkVersionProfileActivator.RangeValue rangeValue, final boolean isLeft) {
        if (JdkVersionProfileActivator.RangeValue.access$000(rangeValue).length() <= 0) {
            return isLeft ? 1 : -1;
        }
        value = JdkVersionProfileActivator.FILTER_1.matcher(value).replaceAll("");
        final List<String> valueTokens = new ArrayList<String>(Arrays.asList(JdkVersionProfileActivator.FILTER_2.split(value)));
        final List<String> rangeValueTokens = new ArrayList<String>(Arrays.asList(JdkVersionProfileActivator.FILTER_3.split(JdkVersionProfileActivator.RangeValue.access$000(rangeValue))));
        addZeroTokens(valueTokens, 3);
        addZeroTokens(rangeValueTokens, 3);
        for (int i = 0; i < 3; ++i) {
            final int x = Integer.parseInt(valueTokens.get(i));
            final int y = Integer.parseInt(rangeValueTokens.get(i));
            if (x < y) {
                return -1;
            }
            if (x > y) {
                return 1;
            }
        }
        if (!JdkVersionProfileActivator.RangeValue.access$100(rangeValue)) {
            return isLeft ? -1 : 1;
        }
        return 0;
    }
    
    private static void addZeroTokens(final List<String> tokens, final int max) {
        while (tokens.size() < max) {
            tokens.add("0");
        }
    }
    
    private static boolean isRange(final String value) {
        return value.startsWith("[") || value.startsWith("(");
    }
    
    private static List<JdkVersionProfileActivator.RangeValue> getRange(final String range) {
        final List<JdkVersionProfileActivator.RangeValue> ranges = new ArrayList<JdkVersionProfileActivator.RangeValue>();
        for (final String token : range.split(",")) {
            if (token.startsWith("[")) {
                ranges.add(new JdkVersionProfileActivator.RangeValue(token.replace("[", ""), true));
            }
            else if (token.startsWith("(")) {
                ranges.add(new JdkVersionProfileActivator.RangeValue(token.replace("(", ""), false));
            }
            else if (token.endsWith("]")) {
                ranges.add(new JdkVersionProfileActivator.RangeValue(token.replace("]", ""), true));
            }
            else if (token.endsWith(")")) {
                ranges.add(new JdkVersionProfileActivator.RangeValue(token.replace(")", ""), false));
            }
            else if (token.length() <= 0) {
                ranges.add(new JdkVersionProfileActivator.RangeValue("", false));
            }
        }
        if (ranges.size() < 2) {
            ranges.add(new JdkVersionProfileActivator.RangeValue("99999999", false));
        }
        return ranges;
    }
    
    static {
        FILTER_1 = Pattern.compile("[^\\d._-]");
        FILTER_2 = Pattern.compile("[._-]");
        FILTER_3 = Pattern.compile("\\.");
    }
}
