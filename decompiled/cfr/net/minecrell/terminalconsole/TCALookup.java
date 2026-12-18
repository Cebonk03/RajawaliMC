/*
 * Decompiled with CFR 0.152.
 */
package net.minecrell.terminalconsole;

import net.minecrell.terminalconsole.TerminalConsoleAppender;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.lookup.AbstractLookup;
import org.checkerframework.checker.nullness.qual.Nullable;

@Plugin(name="tca", category="Lookup")
public final class TCALookup
extends AbstractLookup {
    public static final String KEY_DISABLE_ANSI = "disableAnsi";
    private static transient /* synthetic */ String ObcITXHWxE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public @Nullable String lookup(LogEvent event, String key) {
        if (KEY_DISABLE_ANSI.equals(key)) {
            return String.valueOf(!TerminalConsoleAppender.isAnsiSupported());
        }
        return null;
    }
}

