/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.console;

import com.google.common.collect.Iterables;
import io.papermc.paper.console.BrigadierCommandCompleter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jline.reader.CompletingParsedLine;
import org.jline.reader.LineReader;
import org.jline.reader.impl.CompletionMatcherImpl;

public class BrigadierCompletionMatcher
extends CompletionMatcherImpl {
    private static transient /* synthetic */ String PAiHherCtY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    protected void defaultMatchers(Map<LineReader.Option, Boolean> options, boolean prefix, CompletingParsedLine line, boolean caseInsensitive, int errors, String originalGroupName) {
        super.defaultMatchers(options, prefix, line, caseInsensitive, errors, originalGroupName);
        this.matchers.addFirst(m -> {
            HashMap<String, List> candidates = new HashMap<String, List>();
            for (Map.Entry entry : m.entrySet()) {
                if (!Iterables.all((Iterable)entry.getValue(), BrigadierCommandCompleter.PaperCandidate.class::isInstance)) continue;
                candidates.put((String)entry.getKey(), (List)entry.getValue());
            }
            return candidates;
        });
    }
}

