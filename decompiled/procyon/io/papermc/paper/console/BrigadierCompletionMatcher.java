// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.console;

import java.util.Iterator;
import com.google.common.base.Predicate;
import com.google.common.collect.Iterables;
import java.util.Objects;
import org.jline.reader.Candidate;
import java.util.List;
import java.util.HashMap;
import org.jline.reader.CompletingParsedLine;
import org.jline.reader.LineReader;
import java.util.Map;
import org.jline.reader.impl.CompletionMatcherImpl;

public class BrigadierCompletionMatcher extends CompletionMatcherImpl
{
    @Override
    protected void defaultMatchers(final Map<LineReader.Option, Boolean> options, final boolean prefix, final CompletingParsedLine line, final boolean caseInsensitive, final int errors, final String originalGroupName) {
        super.defaultMatchers(options, prefix, line, caseInsensitive, errors, originalGroupName);
        this.matchers.addFirst(m -> {
            final Map<String, List<Candidate>> candidates = new HashMap<String, List<Candidate>>();
            m.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Map.Entry<String, List<Candidate>> entry = iterator.next();
                final Iterable iterable = entry.getValue();
                final Class obj;
                Objects.requireNonNull(obj);
                if (Iterables.all((Iterable<Object>)iterable, obj::isInstance)) {
                    candidates.put(entry.getKey(), entry.getValue());
                }
            }
            return candidates;
        });
    }
}
