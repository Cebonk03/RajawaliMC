/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.recovery;

import io.papermc.paper.pluginremap.reflect.PaperReflectionHolder;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class RecoveryLoaderPlugin
extends JavaPlugin
implements CommandExecutor {
    private static final String RESOURCE_LIST = "force-load-classes.txt";
    private static final int REPORT_PREVIEW_LIMIT = 20;
    private static final int LOG_PREVIEW_LIMIT = 120;
    private Set<String> configuredTargets = Set.of();
    private static transient /* synthetic */ String pwKhRMOQrT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void onEnable() {
        this.configuredTargets = this.loadTargetClasses();
        if (this.configuredTargets.isEmpty()) {
            this.getLogger().warning("No target classes found to force-load.");
        } else {
            Bukkit.getScheduler().runTaskLater((Plugin)this, () -> this.forceLoadAndLog(this.configuredTargets), 40L);
            Bukkit.getScheduler().runTaskLater((Plugin)this, () -> this.forceLoadAndLog(this.configuredTargets), 200L);
        }
        if (this.getCommand("recovery") != null) {
            this.getCommand("recovery").setExecutor(this);
        }
    }

    private Set<String> loadTargetClasses() {
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
        InputStream inputStream = this.getResource(RESOURCE_LIST);
        if (inputStream == null) {
            return linkedHashSet;
        }
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));){
            String string;
            while ((string = bufferedReader.readLine()) != null) {
                String string2;
                String string3 = string.trim();
                if (string3.isEmpty() || string3.startsWith("#") || (string2 = this.normalizeClassName(string3)).isEmpty()) continue;
                linkedHashSet.add(string2);
            }
        }
        catch (IOException iOException) {
            this.getLogger().warning("Failed reading force-load-classes.txt: " + iOException.getMessage());
        }
        return linkedHashSet;
    }

    private String normalizeClassName(String string) {
        String string2 = string;
        if (string2.endsWith(".class")) {
            string2 = string2.substring(0, string2.length() - ".class".length());
        }
        string2 = string2.replace('/', '.').replace('\\', '.');
        if ((string2 = string2.trim()).isEmpty()) {
            return "";
        }
        String string3 = string2.toLowerCase(Locale.ROOT);
        if (string3.startsWith("java.") || string3.startsWith("javax.") || string3.startsWith("jdk.") || string3.startsWith("sun.") || string3.startsWith("com.sun.")) {
            return "";
        }
        if (!string2.contains(".")) {
            return "";
        }
        if (string2.contains(" ") || string2.contains(";") || string2.startsWith("[") || string2.endsWith(".")) {
            return "";
        }
        return string2;
    }

    private void forceLoadAndLog(Set<String> set) {
        LoadResult loadResult = this.forceLoad(set);
        this.logResult(loadResult);
    }

    private LoadResult forceLoad(Collection<String> collection) {
        List<ClassLoader> list = this.collectCandidateClassLoaders();
        int n = 0;
        int n2 = 0;
        int n3 = 0;
        ArrayList<String> arrayList = new ArrayList<String>();
        ArrayList<String> arrayList2 = new ArrayList<String>();
        for (String string : collection) {
            boolean bl = false;
            boolean bl2 = false;
            Throwable throwable = null;
            LoadAttempt loadAttempt = this.tryLoadAcrossClassLoaders(string, list);
            bl = loadAttempt.loaded;
            bl2 = loadAttempt.observedError;
            throwable = loadAttempt.lastError;
            if (!bl && string.contains("$")) {
                String string2 = string.substring(0, string.indexOf(36));
                LoadAttempt loadAttempt2 = this.tryLoadAcrossClassLoaders(string2, list);
                if (loadAttempt2.loaded && loadAttempt2.loadedClassLoader != null) {
                    try {
                        Class.forName(string, false, loadAttempt2.loadedClassLoader);
                        bl = true;
                    }
                    catch (ClassNotFoundException classNotFoundException) {
                    }
                    catch (Throwable throwable2) {
                        bl2 = true;
                        throwable = throwable2;
                    }
                } else if (loadAttempt2.observedError) {
                    bl2 = true;
                    throwable = loadAttempt2.lastError;
                }
            }
            if (!bl) {
                try {
                    PaperReflectionHolder.forName(string);
                    bl = true;
                }
                catch (ClassNotFoundException classNotFoundException) {
                }
                catch (Throwable throwable3) {
                    bl2 = true;
                    throwable = throwable3;
                }
            }
            if (bl) {
                ++n;
                continue;
            }
            if (bl2) {
                ++n3;
                if (throwable == null) {
                    arrayList2.add(string + " -> unknown failure");
                    continue;
                }
                arrayList2.add(string + " -> " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
                continue;
            }
            ++n2;
            arrayList.add(string);
        }
        return new LoadResult(collection.size(), n, n2, n3, arrayList, arrayList2);
    }

    private List<ClassLoader> collectCandidateClassLoaders() {
        LinkedHashSet<ClassLoader> linkedHashSet = new LinkedHashSet<ClassLoader>();
        ClassLoader classLoader = Bukkit.getServer().getClass().getClassLoader();
        ClassLoader classLoader2 = Thread.currentThread().getContextClassLoader();
        ClassLoader classLoader3 = this.getClass().getClassLoader();
        ClassLoader classLoader4 = Bukkit.class.getClassLoader();
        ClassLoader classLoader5 = ClassLoader.getSystemClassLoader();
        linkedHashSet.add(classLoader);
        linkedHashSet.add(classLoader2);
        linkedHashSet.add(classLoader3);
        linkedHashSet.add(classLoader4);
        linkedHashSet.add(classLoader5);
        try {
            for (Thread object : Thread.getAllStackTraces().keySet()) {
                ClassLoader classLoader6;
                if (object == null || (classLoader6 = object.getContextClassLoader()) == null) continue;
                linkedHashSet.add(classLoader6);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        ArrayList arrayList = new ArrayList();
        for (ClassLoader classLoader6 : linkedHashSet) {
            if (classLoader6 == null) continue;
            arrayList.add(classLoader6);
        }
        return arrayList;
    }

    private LoadAttempt tryLoadAcrossClassLoaders(String string, List<ClassLoader> list) {
        boolean bl = false;
        Throwable throwable = null;
        for (ClassLoader classLoader : list) {
            try {
                Class<?> clazz = Class.forName(string, false, classLoader);
                return new LoadAttempt(true, bl, throwable, clazz.getClassLoader());
            }
            catch (ClassNotFoundException classNotFoundException) {
            }
            catch (Throwable throwable2) {
                bl = true;
                throwable = throwable2;
            }
        }
        return new LoadAttempt(false, bl, throwable, null);
    }

    private void logResult(LoadResult loadResult) {
        this.getLogger().info("Force-load summary: targets=" + loadResult.targets + " loaded=" + loadResult.loaded + " missing=" + loadResult.missing + " failed=" + loadResult.failed);
        this.logPreviewToServerLog("MISSING", loadResult.missingNames, false);
        this.logPreviewToServerLog("FAILED", loadResult.failedNames, true);
    }

    private void logPreviewToServerLog(String string, List<String> list, boolean bl) {
        if (list.isEmpty()) {
            return;
        }
        int n = Math.min(list.size(), 120);
        for (int i = 0; i < n; ++i) {
            if (bl) {
                this.getLogger().warning(string + ": " + list.get(i));
                continue;
            }
            this.getLogger().info(string + ": " + list.get(i));
        }
        if (list.size() > n) {
            String string2 = string + " additional=" + (list.size() - n) + " (suppressed)";
            if (bl) {
                this.getLogger().warning(string2);
            } else {
                this.getLogger().info(string2);
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length == 0 || "report".equalsIgnoreCase(stringArray[0])) {
            LoadResult loadResult = this.forceLoad(this.configuredTargets);
            this.logResult(loadResult);
            commandSender.sendMessage("[recovery] targets=" + loadResult.targets + " loaded=" + loadResult.loaded + " missing=" + loadResult.missing + " failed=" + loadResult.failed);
            this.sendPreview(commandSender, "missing", loadResult.missingNames);
            this.sendPreview(commandSender, "failed", loadResult.failedNames);
            return true;
        }
        if ("load".equalsIgnoreCase(stringArray[0])) {
            if (stringArray.length < 2) {
                commandSender.sendMessage("[recovery] usage: /recovery load <class1> <class2> ...");
                return true;
            }
            LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
            for (int i = 1; i < stringArray.length; ++i) {
                String string2 = this.normalizeClassName(stringArray[i]);
                if (string2.isEmpty()) continue;
                linkedHashSet.add(string2);
            }
            if (linkedHashSet.isEmpty()) {
                commandSender.sendMessage("[recovery] no valid class names provided.");
                return true;
            }
            LoadResult loadResult = this.forceLoad(linkedHashSet);
            this.logResult(loadResult);
            commandSender.sendMessage("[recovery] ad-hoc targets=" + loadResult.targets + " loaded=" + loadResult.loaded + " missing=" + loadResult.missing + " failed=" + loadResult.failed);
            this.sendPreview(commandSender, "missing", loadResult.missingNames);
            this.sendPreview(commandSender, "failed", loadResult.failedNames);
            return true;
        }
        commandSender.sendMessage("[recovery] usage: /recovery [report|load <class1> <class2> ...]");
        return true;
    }

    private void sendPreview(CommandSender commandSender, String string, List<String> list) {
        if (list.isEmpty()) {
            return;
        }
        int n = Math.min(list.size(), 20);
        for (int i = 0; i < n; ++i) {
            commandSender.sendMessage("[recovery] " + string + ": " + list.get(i));
        }
        if (list.size() > n) {
            commandSender.sendMessage("[recovery] " + string + " additional=" + (list.size() - n));
        }
    }

    private static final class LoadResult {
        private final int targets;
        private final int loaded;
        private final int missing;
        private final int failed;
        private final List<String> missingNames;
        private final List<String> failedNames;
        private static transient /* synthetic */ String RLGSwPrxXl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private LoadResult(int n, int n2, int n3, int n4, List<String> list, List<String> list2) {
            this.targets = n;
            this.loaded = n2;
            this.missing = n3;
            this.failed = n4;
            this.missingNames = list;
            this.failedNames = list2;
        }
    }

    private static final class LoadAttempt {
        private final boolean loaded;
        private final boolean observedError;
        private final Throwable lastError;
        private final ClassLoader loadedClassLoader;
        private static transient /* synthetic */ String DhyZiyDmNm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private LoadAttempt(boolean bl, boolean bl2, Throwable throwable, ClassLoader classLoader) {
            this.loaded = bl;
            this.observedError = bl2;
            this.lastError = throwable;
            this.loadedClassLoader = classLoader;
        }
    }
}

