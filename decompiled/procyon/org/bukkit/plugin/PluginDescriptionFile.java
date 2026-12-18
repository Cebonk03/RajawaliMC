// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin;

import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.constructor.BaseConstructor;
import org.yaml.snakeyaml.representer.Representer;
import org.yaml.snakeyaml.nodes.Tag;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.constructor.AbstractConstruct;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.DumperOptions;
import java.util.HashMap;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Locale;
import java.io.Writer;
import java.util.Collection;
import java.io.Reader;
import java.io.InputStream;
import org.jetbrains.annotations.NotNull;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableList;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import java.util.Set;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.permissions.Permission;
import java.util.Map;
import java.util.List;
import org.yaml.snakeyaml.Yaml;
import java.util.regex.Pattern;
import io.papermc.paper.plugin.configuration.PluginMeta;

public final class PluginDescriptionFile implements PluginMeta
{
    private static final Pattern VALID_NAME;
    private static final ThreadLocal<Yaml> YAML;
    String rawName;
    private String name;
    private List<String> provides;
    private String main;
    private String classLoaderOf;
    private List<String> depend;
    private List<String> softDepend;
    private List<String> loadBefore;
    private String version;
    private Map<String, Map<String, Object>> commands;
    private String description;
    private List<String> authors;
    private List<String> contributors;
    private String website;
    private String prefix;
    private PluginLoadOrder order;
    private List<Permission> permissions;
    private Map<?, ?> lazyPermissions;
    private PermissionDefault defaultPerm;
    private Set<PluginAwareness> awareness;
    private String apiVersion;
    private List<String> libraries;
    private String paperPluginLoader;
    
    @ApiStatus.Internal
    @Nullable
    public String getPaperPluginLoader() {
        return this.paperPluginLoader;
    }
    
    @ApiStatus.Internal
    public PluginDescriptionFile(final String rawName, final String name, final List<String> provides, final String main, final String classLoaderOf, final List<String> depend, final List<String> softDepend, final List<String> loadBefore, final String version, final Map<String, Map<String, Object>> commands, final String description, final List<String> authors, final List<String> contributors, final String website, final String prefix, final PluginLoadOrder order, final List<Permission> permissions, final PermissionDefault defaultPerm, final Set<PluginAwareness> awareness, final String apiVersion, final List<String> libraries) {
        this.rawName = null;
        this.name = null;
        this.provides = (List<String>)ImmutableList.of();
        this.main = null;
        this.classLoaderOf = null;
        this.depend = (List<String>)ImmutableList.of();
        this.softDepend = (List<String>)ImmutableList.of();
        this.loadBefore = (List<String>)ImmutableList.of();
        this.version = null;
        this.commands = (Map<String, Map<String, Object>>)ImmutableMap.of();
        this.description = null;
        this.authors = null;
        this.contributors = null;
        this.website = null;
        this.prefix = null;
        this.order = PluginLoadOrder.POSTWORLD;
        this.permissions = null;
        this.lazyPermissions = null;
        this.defaultPerm = PermissionDefault.OP;
        this.awareness = (Set<PluginAwareness>)ImmutableSet.of();
        this.apiVersion = null;
        this.libraries = (List<String>)ImmutableList.of();
        this.rawName = rawName;
        this.name = name;
        this.provides = provides;
        this.main = main;
        this.classLoaderOf = classLoaderOf;
        this.depend = depend;
        this.softDepend = softDepend;
        this.loadBefore = loadBefore;
        this.version = version;
        this.commands = commands;
        this.description = description;
        this.authors = authors;
        this.contributors = contributors;
        this.website = website;
        this.prefix = prefix;
        this.order = order;
        this.permissions = permissions;
        this.defaultPerm = defaultPerm;
        this.awareness = awareness;
        this.apiVersion = apiVersion;
        this.libraries = libraries;
    }
    
    @NotNull
    @Override
    public String getMainClass() {
        return this.main;
    }
    
    @NotNull
    @Override
    public PluginLoadOrder getLoadOrder() {
        return this.order;
    }
    
    @Nullable
    @Override
    public String getLoggerPrefix() {
        return this.prefix;
    }
    
    @NotNull
    @Override
    public List<String> getPluginDependencies() {
        return this.depend;
    }
    
    @NotNull
    @Override
    public List<String> getPluginSoftDependencies() {
        return this.softDepend;
    }
    
    @NotNull
    @Override
    public List<String> getLoadBeforePlugins() {
        return this.loadBefore;
    }
    
    @NotNull
    @Override
    public List<String> getProvidedPlugins() {
        return this.provides;
    }
    
    public PluginDescriptionFile(@NotNull final InputStream stream) throws InvalidDescriptionException {
        this.rawName = null;
        this.name = null;
        this.provides = (List<String>)ImmutableList.of();
        this.main = null;
        this.classLoaderOf = null;
        this.depend = (List<String>)ImmutableList.of();
        this.softDepend = (List<String>)ImmutableList.of();
        this.loadBefore = (List<String>)ImmutableList.of();
        this.version = null;
        this.commands = (Map<String, Map<String, Object>>)ImmutableMap.of();
        this.description = null;
        this.authors = null;
        this.contributors = null;
        this.website = null;
        this.prefix = null;
        this.order = PluginLoadOrder.POSTWORLD;
        this.permissions = null;
        this.lazyPermissions = null;
        this.defaultPerm = PermissionDefault.OP;
        this.awareness = (Set<PluginAwareness>)ImmutableSet.of();
        this.apiVersion = null;
        this.libraries = (List<String>)ImmutableList.of();
        this.loadMap(this.asMap(PluginDescriptionFile.YAML.get().load(stream)));
    }
    
    public PluginDescriptionFile(@NotNull final Reader reader) throws InvalidDescriptionException {
        this.rawName = null;
        this.name = null;
        this.provides = (List<String>)ImmutableList.of();
        this.main = null;
        this.classLoaderOf = null;
        this.depend = (List<String>)ImmutableList.of();
        this.softDepend = (List<String>)ImmutableList.of();
        this.loadBefore = (List<String>)ImmutableList.of();
        this.version = null;
        this.commands = (Map<String, Map<String, Object>>)ImmutableMap.of();
        this.description = null;
        this.authors = null;
        this.contributors = null;
        this.website = null;
        this.prefix = null;
        this.order = PluginLoadOrder.POSTWORLD;
        this.permissions = null;
        this.lazyPermissions = null;
        this.defaultPerm = PermissionDefault.OP;
        this.awareness = (Set<PluginAwareness>)ImmutableSet.of();
        this.apiVersion = null;
        this.libraries = (List<String>)ImmutableList.of();
        this.loadMap(this.asMap(PluginDescriptionFile.YAML.get().load(reader)));
    }
    
    public PluginDescriptionFile(@NotNull final String pluginName, @NotNull final String pluginVersion, @NotNull final String mainClass) {
        this.rawName = null;
        this.name = null;
        this.provides = (List<String>)ImmutableList.of();
        this.main = null;
        this.classLoaderOf = null;
        this.depend = (List<String>)ImmutableList.of();
        this.softDepend = (List<String>)ImmutableList.of();
        this.loadBefore = (List<String>)ImmutableList.of();
        this.version = null;
        this.commands = (Map<String, Map<String, Object>>)ImmutableMap.of();
        this.description = null;
        this.authors = null;
        this.contributors = null;
        this.website = null;
        this.prefix = null;
        this.order = PluginLoadOrder.POSTWORLD;
        this.permissions = null;
        this.lazyPermissions = null;
        this.defaultPerm = PermissionDefault.OP;
        this.awareness = (Set<PluginAwareness>)ImmutableSet.of();
        this.apiVersion = null;
        this.libraries = (List<String>)ImmutableList.of();
        this.rawName = pluginName;
        this.name = pluginName;
        if (!PluginDescriptionFile.VALID_NAME.matcher(this.name).matches()) {
            throw new IllegalArgumentException("name '" + this.name + "' contains invalid characters.");
        }
        this.name = this.name.replace(' ', '_');
        this.version = pluginVersion;
        this.main = mainClass;
    }
    
    @NotNull
    @Override
    public String getName() {
        return this.name;
    }
    
    @NotNull
    public List<String> getProvides() {
        return this.provides;
    }
    
    @NotNull
    @Override
    public String getVersion() {
        return this.version;
    }
    
    @NotNull
    public String getMain() {
        return this.main;
    }
    
    @Nullable
    @Override
    public String getDescription() {
        return this.description;
    }
    
    @NotNull
    public PluginLoadOrder getLoad() {
        return this.order;
    }
    
    @NotNull
    @Override
    public List<String> getAuthors() {
        return this.authors;
    }
    
    @NotNull
    @Override
    public List<String> getContributors() {
        return this.contributors;
    }
    
    @Nullable
    @Override
    public String getWebsite() {
        return this.website;
    }
    
    @NotNull
    public List<String> getDepend() {
        return this.depend;
    }
    
    @NotNull
    public List<String> getSoftDepend() {
        return this.softDepend;
    }
    
    @NotNull
    public List<String> getLoadBefore() {
        return this.loadBefore;
    }
    
    @Nullable
    public String getPrefix() {
        return this.prefix;
    }
    
    @NotNull
    public Map<String, Map<String, Object>> getCommands() {
        return this.commands;
    }
    
    @NotNull
    @Override
    public List<Permission> getPermissions() {
        if (this.permissions == null) {
            if (this.lazyPermissions == null) {
                this.permissions = (List<Permission>)ImmutableList.of();
            }
            else {
                this.permissions = (List<Permission>)ImmutableList.copyOf((Collection<?>)Permission.loadPermissions(this.lazyPermissions, "Permission node '%s' in plugin description file for " + this.getFullName() + " is invalid", this.defaultPerm));
                this.lazyPermissions = null;
            }
        }
        return this.permissions;
    }
    
    @NotNull
    @Override
    public PermissionDefault getPermissionDefault() {
        return this.defaultPerm;
    }
    
    @NotNull
    public Set<PluginAwareness> getAwareness() {
        return this.awareness;
    }
    
    @NotNull
    public String getFullName() {
        return this.name + " v" + this.version;
    }
    
    @Nullable
    @Override
    public String getAPIVersion() {
        return this.apiVersion;
    }
    
    @NotNull
    public List<String> getLibraries() {
        return this.libraries;
    }
    
    @Deprecated(since = "1.7.2", forRemoval = true)
    @Nullable
    public String getClassLoaderOf() {
        return this.classLoaderOf;
    }
    
    public void save(@NotNull final Writer writer) {
        PluginDescriptionFile.YAML.get().dump((Object)this.saveMap(), writer);
    }
    
    private void loadMap(@NotNull final Map<?, ?> map) throws InvalidDescriptionException {
        try {
            final String string = map.get("name").toString();
            this.rawName = string;
            this.name = string;
            if (!PluginDescriptionFile.VALID_NAME.matcher(this.name).matches()) {
                throw new InvalidDescriptionException("name '" + this.name + "' contains invalid characters.");
            }
            this.name = this.name.replace(' ', '_');
        }
        catch (final NullPointerException ex) {
            throw new InvalidDescriptionException(ex, "name is not defined");
        }
        catch (final ClassCastException ex2) {
            throw new InvalidDescriptionException(ex2, "name is of wrong type");
        }
        this.provides = makePluginNameList(map, "provides");
        try {
            this.version = map.get("version").toString();
        }
        catch (final NullPointerException ex) {
            throw new InvalidDescriptionException(ex, "version is not defined");
        }
        catch (final ClassCastException ex2) {
            throw new InvalidDescriptionException(ex2, "version is of wrong type");
        }
        try {
            this.main = map.get("main").toString();
            if (this.main.startsWith("org.bukkit.")) {
                throw new InvalidDescriptionException("main may not be within the org.bukkit namespace");
            }
        }
        catch (final NullPointerException ex) {
            throw new InvalidDescriptionException(ex, "main is not defined");
        }
        catch (final ClassCastException ex2) {
            throw new InvalidDescriptionException(ex2, "main is of wrong type");
        }
        if (map.get("commands") != null) {
            final ImmutableMap.Builder<String, Map<String, Object>> commandsBuilder = ImmutableMap.builder();
            try {
                for (final Map.Entry<?, ?> command : ((Map)map.get("commands")).entrySet()) {
                    final ImmutableMap.Builder<String, Object> commandBuilder = ImmutableMap.builder();
                    if (command.getValue() != null) {
                        for (final Map.Entry<?, ?> commandEntry : ((Map)command.getValue()).entrySet()) {
                            if (commandEntry.getValue() instanceof Iterable) {
                                final ImmutableList.Builder<Object> commandSubList = ImmutableList.builder();
                                for (final Object commandSubListItem : (Iterable)commandEntry.getValue()) {
                                    if (commandSubListItem != null) {
                                        commandSubList.add(commandSubListItem);
                                    }
                                }
                                commandBuilder.put(commandEntry.getKey().toString(), commandSubList.build());
                            }
                            else {
                                if (commandEntry.getValue() == null) {
                                    continue;
                                }
                                commandBuilder.put(commandEntry.getKey().toString(), commandEntry.getValue());
                            }
                        }
                    }
                    commandsBuilder.put(command.getKey().toString(), commandBuilder.build());
                }
            }
            catch (final ClassCastException ex3) {
                throw new InvalidDescriptionException(ex3, "commands are of wrong type");
            }
            this.commands = commandsBuilder.build();
        }
        if (map.get("class-loader-of") != null) {
            this.classLoaderOf = map.get("class-loader-of").toString();
        }
        this.depend = makePluginNameList(map, "depend");
        this.softDepend = makePluginNameList(map, "softdepend");
        this.loadBefore = makePluginNameList(map, "loadbefore");
        if (map.get("website") != null) {
            this.website = map.get("website").toString();
        }
        if (map.get("description") != null) {
            this.description = map.get("description").toString();
        }
        if (map.get("load") != null) {
            try {
                this.order = PluginLoadOrder.valueOf(((String)map.get("load")).toUpperCase(Locale.ROOT).replaceAll("\\W", ""));
            }
            catch (final ClassCastException ex2) {
                throw new InvalidDescriptionException(ex2, "load is of wrong type");
            }
            catch (final IllegalArgumentException ex4) {
                throw new InvalidDescriptionException(ex4, "load is not a valid choice");
            }
        }
        if (map.get("authors") != null) {
            final ImmutableList.Builder<String> authorsBuilder = ImmutableList.builder();
            if (map.get("author") != null) {
                authorsBuilder.add(map.get("author").toString());
            }
            try {
                for (final Object o : (Iterable)map.get("authors")) {
                    authorsBuilder.add(o.toString());
                }
            }
            catch (final ClassCastException ex3) {
                throw new InvalidDescriptionException(ex3, "authors are of wrong type");
            }
            catch (final NullPointerException ex5) {
                throw new InvalidDescriptionException(ex5, "authors are improperly defined");
            }
            this.authors = authorsBuilder.build();
        }
        else if (map.get("author") != null) {
            this.authors = ImmutableList.of(map.get("author").toString());
        }
        else {
            this.authors = (List<String>)ImmutableList.of();
        }
        if (map.get("contributors") != null) {
            final ImmutableList.Builder<String> contributorsBuilder = ImmutableList.builder();
            try {
                for (final Object o : (Iterable)map.get("contributors")) {
                    contributorsBuilder.add(o.toString());
                }
            }
            catch (final ClassCastException ex3) {
                throw new InvalidDescriptionException(ex3, "contributors are of wrong type");
            }
            this.contributors = contributorsBuilder.build();
        }
        else {
            this.contributors = (List<String>)ImmutableList.of();
        }
        if (map.get("default-permission") != null) {
            try {
                this.defaultPerm = PermissionDefault.getByName(map.get("default-permission").toString());
            }
            catch (final ClassCastException ex2) {
                throw new InvalidDescriptionException(ex2, "default-permission is of wrong type");
            }
            catch (final IllegalArgumentException ex4) {
                throw new InvalidDescriptionException(ex4, "default-permission is not a valid choice");
            }
        }
        if (map.get("awareness") instanceof Iterable) {
            final Set<PluginAwareness> awareness = new HashSet<PluginAwareness>();
            try {
                for (final Object o : (Iterable)map.get("awareness")) {
                    awareness.add((PluginAwareness)o);
                }
            }
            catch (final ClassCastException ex3) {
                throw new InvalidDescriptionException(ex3, "awareness has wrong type");
            }
            this.awareness = (Set<PluginAwareness>)ImmutableSet.copyOf((Collection<?>)awareness);
        }
        if (map.get("api-version") != null) {
            this.apiVersion = map.get("api-version").toString();
        }
        if (map.get("libraries") != null) {
            final ImmutableList.Builder<String> contributorsBuilder = ImmutableList.builder();
            try {
                for (final Object o : (Iterable)map.get("libraries")) {
                    contributorsBuilder.add(o.toString());
                }
            }
            catch (final ClassCastException ex3) {
                throw new InvalidDescriptionException(ex3, "libraries are of wrong type");
            }
            this.libraries = contributorsBuilder.build();
        }
        else {
            this.libraries = (List<String>)ImmutableList.of();
        }
        if (map.containsKey("paper-plugin-loader")) {
            this.paperPluginLoader = map.get("paper-plugin-loader").toString();
        }
        if (map.containsKey("paper-skip-libraries")) {
            final String skip = map.get("paper-skip-libraries").toString();
            if (skip.equalsIgnoreCase("true")) {
                this.libraries = (List<String>)ImmutableList.of();
            }
        }
        try {
            this.lazyPermissions = (Map)map.get("permissions");
        }
        catch (final ClassCastException ex2) {
            throw new InvalidDescriptionException(ex2, "permissions are of the wrong type");
        }
        if (map.get("prefix") != null) {
            this.prefix = map.get("prefix").toString();
        }
    }
    
    @NotNull
    private static List<String> makePluginNameList(@NotNull final Map<?, ?> map, @NotNull final String key) throws InvalidDescriptionException {
        final Object value = map.get(key);
        if (value == null) {
            return (List<String>)ImmutableList.of();
        }
        final ImmutableList.Builder<String> builder = ImmutableList.builder();
        try {
            for (final Object entry : (Iterable)value) {
                builder.add(entry.toString().replace(' ', '_'));
            }
        }
        catch (final ClassCastException ex) {
            throw new InvalidDescriptionException((Throwable)ex, key + " is of wrong type");
        }
        catch (final NullPointerException ex2) {
            throw new InvalidDescriptionException((Throwable)ex2, "invalid " + key + " format");
        }
        return builder.build();
    }
    
    @NotNull
    private Map<String, Object> saveMap() {
        final Map<String, Object> map = new HashMap<String, Object>();
        map.put("name", this.name);
        if (this.provides != null) {
            map.put("provides", this.provides);
        }
        map.put("main", this.main);
        map.put("version", this.version);
        map.put("order", this.order.toString());
        map.put("default-permission", this.defaultPerm.toString());
        if (this.commands != null) {
            map.put("command", this.commands);
        }
        if (this.depend != null) {
            map.put("depend", this.depend);
        }
        if (this.softDepend != null) {
            map.put("softdepend", this.softDepend);
        }
        if (this.website != null) {
            map.put("website", this.website);
        }
        if (this.description != null) {
            map.put("description", this.description);
        }
        if (this.authors.size() == 1) {
            map.put("author", this.authors.get(0));
        }
        else if (this.authors.size() > 1) {
            map.put("authors", this.authors);
        }
        if (this.contributors != null) {
            map.put("contributors", this.contributors);
        }
        if (this.apiVersion != null) {
            map.put("api-version", this.apiVersion);
        }
        if (this.libraries != null) {
            map.put("libraries", this.libraries);
        }
        if (this.classLoaderOf != null) {
            map.put("class-loader-of", this.classLoaderOf);
        }
        if (this.prefix != null) {
            map.put("prefix", this.prefix);
        }
        return map;
    }
    
    @NotNull
    private Map<?, ?> asMap(@NotNull final Object object) throws InvalidDescriptionException {
        if (object instanceof final Map map) {
            return map;
        }
        throw new InvalidDescriptionException("Plugin description file is empty or not properly structured. Is " + String.valueOf(object) + "but should be a map.");
    }
    
    @ApiStatus.Internal
    @NotNull
    public String getRawName() {
        return this.rawName;
    }
    
    static {
        VALID_NAME = Pattern.compile("^[A-Za-z0-9 _.-]+$");
        YAML = new ThreadLocal<Yaml>() {
            @NotNull
            @Override
            protected Yaml initialValue() {
                final DumperOptions dumperOptions = new DumperOptions();
                return new Yaml((BaseConstructor)new SafeConstructor(this) {
                    {
                        this.yamlConstructors.put(null, new AbstractConstruct() {
                            @NotNull
                            public Object construct(@NotNull final Node node) {
                                if (!node.getTag().startsWith("!@")) {
                                    return SafeConstructor.undefinedConstructor.construct(node);
                                }
                                return new PluginAwareness(this) {
                                    @Override
                                    public String toString() {
                                        return node.toString();
                                    }
                                };
                            }
                        });
                        final PluginAwareness.Flags[] values = PluginAwareness.Flags.values();
                        for (int length = values.length, i = 0; i < length; ++i) {
                            final PluginAwareness.Flags flag = values[i];
                            this.yamlConstructors.put(new Tag("!@" + flag.name()), new AbstractConstruct() {
                                final /* synthetic */ PluginAwareness.Flags val$flag = new LoaderOptions();
                                
                                @NotNull
                                public PluginAwareness.Flags construct(@NotNull final Node node) {
                                    return this.val$flag;
                                }
                            });
                        }
                    }
                }, new Representer(dumperOptions), dumperOptions, (Resolver)new PluginDescriptionResolver());
            }
        };
    }
}
