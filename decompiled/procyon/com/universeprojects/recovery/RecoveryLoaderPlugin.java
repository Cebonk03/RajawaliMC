// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.recovery;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import java.util.Iterator;
import java.util.List;
import io.papermc.paper.pluginremap.reflect.PaperReflectionHolder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Locale;
import java.io.InputStream;
import java.io.IOException;
import java.io.Reader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import org.bukkit.plugin.Plugin;
import org.bukkit.Bukkit;
import java.util.Set;
import org.bukkit.command.CommandExecutor;
import org.bukkit.plugin.java.JavaPlugin;

public final class RecoveryLoaderPlugin extends JavaPlugin implements CommandExecutor
{
    private static final String RESOURCE_LIST = "force-load-classes.txt";
    private static final int REPORT_PREVIEW_LIMIT = 20;
    private static final int LOG_PREVIEW_LIMIT = 120;
    private Set<String> configuredTargets;
    
    public RecoveryLoaderPlugin() {
        this.configuredTargets = Set.of();
    }
    
    @Override
    public void onEnable() {
        this.configuredTargets = this.loadTargetClasses();
        if (this.configuredTargets.isEmpty()) {
            this.getLogger().warning("No target classes found to force-load.");
        }
        else {
            Bukkit.getScheduler().runTaskLater(this, () -> this.forceLoadAndLog(this.configuredTargets), 40L);
            Bukkit.getScheduler().runTaskLater(this, () -> this.forceLoadAndLog(this.configuredTargets), 200L);
        }
        if (this.getCommand("recovery") != null) {
            this.getCommand("recovery").setExecutor(this);
        }
    }
    
    private Set<String> loadTargetClasses() {
        final LinkedHashSet set = new LinkedHashSet();
        final InputStream resource = this.getResource("force-load-classes.txt");
        if (resource == null) {
            return set;
        }
        try (final BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(resource, StandardCharsets.UTF_8))) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                final String trim = line.trim();
                if (!trim.isEmpty()) {
                    if (trim.startsWith("#")) {
                        continue;
                    }
                    final String normalizeClassName = this.normalizeClassName(trim);
                    if (normalizeClassName.isEmpty()) {
                        continue;
                    }
                    set.add(normalizeClassName);
                }
            }
        }
        catch (final IOException ex) {
            this.getLogger().warning("Failed reading force-load-classes.txt: " + ex.getMessage());
        }
        return set;
    }
    
    private String normalizeClassName(final String s) {
        String substring = s;
        if (substring.endsWith(".class")) {
            substring = substring.substring(0, substring.length() - ".class".length());
        }
        final String trim = substring.replace('/', '.').replace('\\', '.').trim();
        if (trim.isEmpty()) {
            return "";
        }
        final String lowerCase = trim.toLowerCase(Locale.ROOT);
        if (lowerCase.startsWith("java.") || lowerCase.startsWith("javax.") || lowerCase.startsWith("jdk.") || lowerCase.startsWith("sun.") || lowerCase.startsWith("com.sun.")) {
            return "";
        }
        if (!trim.contains(".")) {
            return "";
        }
        if (trim.contains(" ") || trim.contains(";") || trim.startsWith("[") || trim.endsWith(".")) {
            return "";
        }
        return trim;
    }
    
    private void forceLoadAndLog(final Set<String> set) {
        this.logResult(this.forceLoad(set));
    }
    
    private LoadResult forceLoad(final Collection<String> collection) {
        final List<ClassLoader> collectCandidateClassLoaders = this.collectCandidateClassLoaders();
        int n = 0;
        int n2 = 0;
        int n3 = 0;
        final ArrayList list = new ArrayList();
        final ArrayList list2 = new ArrayList();
        for (String name : collection) {
            final LoadAttempt tryLoadAcrossClassLoaders = this.tryLoadAcrossClassLoaders(name, collectCandidateClassLoaders);
            int loaded = tryLoadAcrossClassLoaders.loaded ? 1 : 0;
            boolean observedError = tryLoadAcrossClassLoaders.observedError;
            Throwable t = tryLoadAcrossClassLoaders.lastError;
            if (loaded == 0 && name.contains("$")) {
                final LoadAttempt tryLoadAcrossClassLoaders2 = this.tryLoadAcrossClassLoaders(name.substring(0, name.indexOf(36)), collectCandidateClassLoaders);
                if (tryLoadAcrossClassLoaders2.loaded && tryLoadAcrossClassLoaders2.loadedClassLoader != null) {
                    try {
                        Class.forName(name, false, tryLoadAcrossClassLoaders2.loadedClassLoader);
                        loaded = 1;
                    }
                    catch (final ClassNotFoundException ex) {}
                    catch (final Throwable t2) {
                        observedError = true;
                        t = t2;
                    }
                }
                else if (tryLoadAcrossClassLoaders2.observedError) {
                    observedError = true;
                    t = tryLoadAcrossClassLoaders2.lastError;
                }
            }
            if (loaded == 0) {
                try {
                    PaperReflectionHolder.forName(name);
                    loaded = 1;
                }
                catch (final ClassNotFoundException ex2) {}
                catch (final Throwable t3) {
                    observedError = true;
                    t = t3;
                }
            }
            if (loaded != 0) {
                ++n;
            }
            else if (observedError) {
                ++n3;
                if (t == null) {
                    list2.add(name + " -> unknown failure");
                }
                else {
                    list2.add(name + " -> " + t.getClass().getSimpleName() + ": " + t.getMessage());
                }
            }
            else {
                ++n2;
                list.add(name);
            }
        }
        return new LoadResult(collection.size(), n, n2, n3, list, list2);
    }
    
    private List<ClassLoader> collectCandidateClassLoaders() {
        final LinkedHashSet set = new LinkedHashSet();
        final ClassLoader classLoader = Bukkit.getServer().getClass().getClassLoader();
        final ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
        final ClassLoader classLoader2 = this.getClass().getClassLoader();
        final ClassLoader classLoader3 = Bukkit.class.getClassLoader();
        final ClassLoader systemClassLoader = ClassLoader.getSystemClassLoader();
        set.add(classLoader);
        set.add(contextClassLoader);
        set.add(classLoader2);
        set.add(classLoader3);
        set.add(systemClassLoader);
        try {
            for (final Thread thread : Thread.getAllStackTraces().keySet()) {
                if (thread == null) {
                    continue;
                }
                final ClassLoader contextClassLoader2 = thread.getContextClassLoader();
                if (contextClassLoader2 == null) {
                    continue;
                }
                set.add(contextClassLoader2);
            }
        }
        catch (final Throwable t) {}
        final ArrayList list = new ArrayList();
        for (final ClassLoader classLoader4 : set) {
            if (classLoader4 != null) {
                list.add(classLoader4);
            }
        }
        return list;
    }
    
    private LoadAttempt tryLoadAcrossClassLoaders(final String name, final List<ClassLoader> list) {
        boolean b = false;
        Throwable t = null;
        for (final ClassLoader loader : list) {
            try {
                return new LoadAttempt(true, b, t, Class.forName(name, false, loader).getClassLoader());
            }
            catch (final ClassNotFoundException ex) {}
            catch (final Throwable t2) {
                b = true;
                t = t2;
            }
        }
        return new LoadAttempt(false, b, t, null);
    }
    
    private void logResult(final LoadResult loadResult) {
        this.getLogger().info("Force-load summary: targets=" + loadResult.targets + " loaded=" + loadResult.loaded + " missing=" + loadResult.missing + " failed=" + loadResult.failed);
        this.logPreviewToServerLog("MISSING", loadResult.missingNames, false);
        this.logPreviewToServerLog("FAILED", loadResult.failedNames, true);
    }
    
    private void logPreviewToServerLog(final String s, final List<String> list, final boolean b) {
        if (list.isEmpty()) {
            return;
        }
        final int min = Math.min(list.size(), 120);
        for (int i = 0; i < min; ++i) {
            if (b) {
                this.getLogger().warning(s + ": " + (String)list.get(i));
            }
            else {
                this.getLogger().info(s + ": " + (String)list.get(i));
            }
        }
        if (list.size() > min) {
            final String s2 = s + " additional=" + (list.size() - min) + " (suppressed)";
            if (b) {
                this.getLogger().warning(s2);
            }
            else {
                this.getLogger().info(s2);
            }
        }
    }
    
    @Override
    public boolean onCommand(final CommandSender commandSender, final Command command, final String s, final String[] array) {
        if (array.length == 0 || "report".equalsIgnoreCase(array[0])) {
            final LoadResult forceLoad = this.forceLoad(this.configuredTargets);
            this.logResult(forceLoad);
            commandSender.sendMessage("[recovery] targets=" + forceLoad.targets + " loaded=" + forceLoad.loaded + " missing=" + forceLoad.missing + " failed=" + forceLoad.failed);
            this.sendPreview(commandSender, "missing", forceLoad.missingNames);
            this.sendPreview(commandSender, "failed", forceLoad.failedNames);
            return true;
        }
        if (!"load".equalsIgnoreCase(array[0])) {
            commandSender.sendMessage("[recovery] usage: /recovery [report|load <class1> <class2> ...]");
            return true;
        }
        if (array.length < 2) {
            commandSender.sendMessage("[recovery] usage: /recovery load <class1> <class2> ...");
            return true;
        }
        final LinkedHashSet set = new LinkedHashSet();
        for (int i = 1; i < array.length; ++i) {
            final String normalizeClassName = this.normalizeClassName(array[i]);
            if (!normalizeClassName.isEmpty()) {
                set.add(normalizeClassName);
            }
        }
        if (set.isEmpty()) {
            commandSender.sendMessage("[recovery] no valid class names provided.");
            return true;
        }
        final LoadResult forceLoad2 = this.forceLoad(set);
        this.logResult(forceLoad2);
        commandSender.sendMessage("[recovery] ad-hoc targets=" + forceLoad2.targets + " loaded=" + forceLoad2.loaded + " missing=" + forceLoad2.missing + " failed=" + forceLoad2.failed);
        this.sendPreview(commandSender, "missing", forceLoad2.missingNames);
        this.sendPreview(commandSender, "failed", forceLoad2.failedNames);
        return true;
    }
    
    private void sendPreview(final CommandSender commandSender, final String s, final List<String> list) {
        if (list.isEmpty()) {
            return;
        }
        final int min = Math.min(list.size(), 20);
        for (int i = 0; i < min; ++i) {
            commandSender.sendMessage("[recovery] " + s + ": " + (String)list.get(i));
        }
        if (list.size() > min) {
            commandSender.sendMessage("[recovery] " + s + " additional=" + (list.size() - min));
        }
    }
    
    private static final class LoadResult
    {
        private final int targets;
        private final int loaded;
        private final int missing;
        private final int failed;
        private final List<String> missingNames;
        private final List<String> failedNames;
        
        private LoadResult(final int targets, final int loaded, final int missing, final int failed, final List<String> missingNames, final List<String> failedNames) {
            this.targets = targets;
            this.loaded = loaded;
            this.missing = missing;
            this.failed = failed;
            this.missingNames = missingNames;
            this.failedNames = failedNames;
        }
    }
    
    private static final class LoadAttempt
    {
        private final boolean loaded;
        private final boolean observedError;
        private final Throwable lastError;
        private final ClassLoader loadedClassLoader;
        
        private LoadAttempt(final boolean loaded, final boolean observedError, final Throwable lastError, final ClassLoader loadedClassLoader) {
            this.loaded = loaded;
            this.observedError = observedError;
            this.lastError = lastError;
            this.loadedClassLoader = loadedClassLoader;
        }
    }
}
