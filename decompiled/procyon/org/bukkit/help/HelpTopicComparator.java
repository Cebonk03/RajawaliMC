// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.help;

import org.jetbrains.annotations.NotNull;
import java.util.Comparator;

public final class HelpTopicComparator implements Comparator<HelpTopic>
{
    private static final TopicNameComparator tnc;
    private static final HelpTopicComparator htc;
    
    @NotNull
    public static TopicNameComparator topicNameComparatorInstance() {
        return HelpTopicComparator.tnc;
    }
    
    @NotNull
    public static HelpTopicComparator helpTopicComparatorInstance() {
        return HelpTopicComparator.htc;
    }
    
    private HelpTopicComparator() {
    }
    
    @Override
    public int compare(@NotNull final HelpTopic lhs, @NotNull final HelpTopic rhs) {
        return HelpTopicComparator.tnc.compare(lhs.getName(), rhs.getName());
    }
    
    static {
        tnc = new TopicNameComparator();
        htc = new HelpTopicComparator();
    }
    
    public static final class TopicNameComparator implements Comparator<String>
    {
        private TopicNameComparator() {
        }
        
        @Override
        public int compare(@NotNull final String lhs, @NotNull final String rhs) {
            final boolean lhsStartSlash = lhs.startsWith("/");
            final boolean rhsStartSlash = rhs.startsWith("/");
            if (lhsStartSlash && !rhsStartSlash) {
                return 1;
            }
            if (!lhsStartSlash && rhsStartSlash) {
                return -1;
            }
            return lhs.compareToIgnoreCase(rhs);
        }
    }
}
