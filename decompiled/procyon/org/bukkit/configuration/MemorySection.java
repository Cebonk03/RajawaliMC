// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.configuration;

import java.util.Collections;
import org.bukkit.Location;
import org.bukkit.Color;
import org.bukkit.inventory.ItemStack;
import org.bukkit.OfflinePlayer;
import org.bukkit.util.Vector;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.util.NumberConversions;
import java.util.Iterator;
import org.jetbrains.annotations.Contract;
import com.google.common.base.Strings;
import org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import java.util.LinkedHashMap;
import java.util.Map;

public class MemorySection implements ConfigurationSection
{
    protected final Map<String, SectionPathData> map;
    private final Configuration root;
    private final ConfigurationSection parent;
    private final String path;
    private final String fullPath;
    
    protected MemorySection() {
        this.map = new LinkedHashMap<String, SectionPathData>();
        if (!(this instanceof Configuration)) {
            throw new IllegalStateException("Cannot construct a root MemorySection when not a Configuration");
        }
        this.path = "";
        this.fullPath = "";
        this.parent = null;
        this.root = (Configuration)this;
    }
    
    protected MemorySection(@NotNull final ConfigurationSection parent, @NotNull final String path) {
        this.map = new LinkedHashMap<String, SectionPathData>();
        Preconditions.checkArgument(parent != null, (Object)"Parent cannot be null");
        Preconditions.checkArgument(path != null, (Object)"Path cannot be null");
        this.path = path;
        this.parent = parent;
        this.root = parent.getRoot();
        Preconditions.checkArgument(this.root != null, (Object)"Path cannot be orphaned");
        this.fullPath = createPath(parent, path);
    }
    
    @NotNull
    @Override
    public Set<String> getKeys(final boolean deep) {
        final Set<String> result = new LinkedHashSet<String>();
        final Configuration root = this.getRoot();
        if (root != null && root.options().copyDefaults()) {
            final ConfigurationSection defaults = this.getDefaultSection();
            if (defaults != null) {
                result.addAll(defaults.getKeys(deep));
            }
        }
        this.mapChildrenKeys(result, this, deep);
        return result;
    }
    
    @NotNull
    @Override
    public Map<String, Object> getValues(final boolean deep) {
        final Map<String, Object> result = new LinkedHashMap<String, Object>();
        final Configuration root = this.getRoot();
        if (root != null && root.options().copyDefaults()) {
            final ConfigurationSection defaults = this.getDefaultSection();
            if (defaults != null) {
                result.putAll(defaults.getValues(deep));
            }
        }
        this.mapChildrenValues(result, this, deep);
        return result;
    }
    
    @Override
    public boolean contains(@NotNull final String path) {
        return this.contains(path, false);
    }
    
    @Override
    public boolean contains(@NotNull final String path, final boolean ignoreDefault) {
        return (ignoreDefault ? this.get(path, null) : this.get(path)) != null;
    }
    
    @Override
    public boolean isSet(@NotNull final String path) {
        final Configuration root = this.getRoot();
        if (root == null) {
            return false;
        }
        if (root.options().copyDefaults()) {
            return this.contains(path);
        }
        return this.get(path, null) != null;
    }
    
    @NotNull
    @Override
    public String getCurrentPath() {
        return this.fullPath;
    }
    
    @NotNull
    @Override
    public String getName() {
        return this.path;
    }
    
    @Nullable
    @Override
    public Configuration getRoot() {
        return this.root;
    }
    
    @Nullable
    @Override
    public ConfigurationSection getParent() {
        return this.parent;
    }
    
    @Override
    public void addDefault(@NotNull final String path, @Nullable final Object value) {
        Preconditions.checkArgument(path != null, (Object)"Path cannot be null");
        final Configuration root = this.getRoot();
        if (root == null) {
            throw new IllegalStateException("Cannot add default without root");
        }
        if (root == this) {
            throw new UnsupportedOperationException("Unsupported addDefault(String, Object) implementation");
        }
        root.addDefault(createPath(this, path), value);
    }
    
    @Nullable
    @Override
    public ConfigurationSection getDefaultSection() {
        final Configuration root = this.getRoot();
        final Configuration defaults = (root == null) ? null : root.getDefaults();
        if (defaults != null && defaults.isConfigurationSection(this.getCurrentPath())) {
            return defaults.getConfigurationSection(this.getCurrentPath());
        }
        return null;
    }
    
    @Override
    public void set(@NotNull final String path, @Nullable final Object value) {
        Preconditions.checkArgument(!Strings.isNullOrEmpty(path), (Object)"Cannot set to an empty path");
        final Configuration root = this.getRoot();
        if (root == null) {
            throw new IllegalStateException("Cannot use section without a root");
        }
        final char separator = root.options().pathSeparator();
        int i1 = -1;
        ConfigurationSection section = this;
        int i2;
        while ((i1 = path.indexOf(separator, i2 = i1 + 1)) != -1) {
            final String node = path.substring(i2, i1);
            final ConfigurationSection subSection = section.getConfigurationSection(node);
            if (subSection == null) {
                if (value == null) {
                    return;
                }
                section = section.createSection(node);
            }
            else {
                section = subSection;
            }
        }
        final String key = path.substring(i2);
        if (section == this) {
            if (value == null) {
                this.map.remove(key);
            }
            else {
                final SectionPathData entry = this.map.get(key);
                if (entry == null) {
                    this.map.put(key, new SectionPathData(value));
                }
                else {
                    entry.setData(value);
                }
            }
        }
        else {
            section.set(key, value);
        }
    }
    
    @Nullable
    @Override
    public Object get(@NotNull final String path) {
        return this.get(path, this.getDefault(path));
    }
    
    @Contract("_, !null -> !null")
    @Nullable
    @Override
    public Object get(@NotNull final String path, @Nullable final Object def) {
        Preconditions.checkArgument(path != null, (Object)"Path cannot be null");
        if (path.length() == 0) {
            return this;
        }
        final Configuration root = this.getRoot();
        if (root == null) {
            throw new IllegalStateException("Cannot access section without a root");
        }
        final char separator = root.options().pathSeparator();
        int i1 = -1;
        ConfigurationSection section = this;
        int i2;
        while ((i1 = path.indexOf(separator, i2 = i1 + 1)) != -1) {
            final String currentPath = path.substring(i2, i1);
            if (!section.contains(currentPath, true)) {
                return def;
            }
            section = section.getConfigurationSection(currentPath);
            if (section == null) {
                return def;
            }
        }
        final String key = path.substring(i2);
        if (section == this) {
            final SectionPathData result = this.map.get(key);
            return (result == null) ? def : result.getData();
        }
        return section.get(key, def);
    }
    
    @NotNull
    @Override
    public ConfigurationSection createSection(@NotNull final String path) {
        Preconditions.checkArgument(!Strings.isNullOrEmpty(path), (Object)"Cannot create section at empty path");
        final Configuration root = this.getRoot();
        if (root == null) {
            throw new IllegalStateException("Cannot create section without a root");
        }
        final char separator = root.options().pathSeparator();
        int i1 = -1;
        ConfigurationSection section = this;
        int i2;
        while ((i1 = path.indexOf(separator, i2 = i1 + 1)) != -1) {
            final String node = path.substring(i2, i1);
            final ConfigurationSection subSection = section.getConfigurationSection(node);
            if (subSection == null) {
                section = section.createSection(node);
            }
            else {
                section = subSection;
            }
        }
        final String key = path.substring(i2);
        if (section == this) {
            final ConfigurationSection result = new MemorySection(this, key);
            this.map.put(key, new SectionPathData(result));
            return result;
        }
        return section.createSection(key);
    }
    
    @NotNull
    @Override
    public ConfigurationSection createSection(@NotNull final String path, @NotNull final Map<?, ?> map) {
        final ConfigurationSection section = this.createSection(path);
        for (final Map.Entry<?, ?> entry : map.entrySet()) {
            if (entry.getValue() instanceof Map) {
                section.createSection(entry.getKey().toString(), (Map<?, ?>)entry.getValue());
            }
            else {
                section.set(entry.getKey().toString(), entry.getValue());
            }
        }
        return section;
    }
    
    @Nullable
    @Override
    public String getString(@NotNull final String path) {
        final Object def = this.getDefault(path);
        return this.getString(path, (def != null) ? def.toString() : null);
    }
    
    @Contract("_, !null -> !null")
    @Nullable
    @Override
    public String getString(@NotNull final String path, @Nullable final String def) {
        final Object val = this.get(path, def);
        return (val != null) ? val.toString() : def;
    }
    
    @Override
    public boolean isString(@NotNull final String path) {
        final Object val = this.get(path);
        return val instanceof String;
    }
    
    @Override
    public int getInt(@NotNull final String path) {
        final Object def = this.getDefault(path);
        return this.getInt(path, (def instanceof Number) ? NumberConversions.toInt(def) : 0);
    }
    
    @Override
    public int getInt(@NotNull final String path, final int def) {
        final Object val = this.get(path, def);
        return (val instanceof Number) ? NumberConversions.toInt(val) : def;
    }
    
    @Override
    public boolean isInt(@NotNull final String path) {
        final Object val = this.get(path);
        return val instanceof Integer;
    }
    
    @Override
    public boolean getBoolean(@NotNull final String path) {
        final Object def = this.getDefault(path);
        return this.getBoolean(path, def instanceof Boolean && (boolean)def);
    }
    
    @Override
    public boolean getBoolean(@NotNull final String path, final boolean def) {
        final Object val = this.get(path, def);
        return (boolean)((val instanceof Boolean) ? val : def);
    }
    
    @Override
    public boolean isBoolean(@NotNull final String path) {
        final Object val = this.get(path);
        return val instanceof Boolean;
    }
    
    @Override
    public double getDouble(@NotNull final String path) {
        final Object def = this.getDefault(path);
        return this.getDouble(path, (def instanceof Number) ? NumberConversions.toDouble(def) : 0.0);
    }
    
    @Override
    public double getDouble(@NotNull final String path, final double def) {
        final Object val = this.get(path, def);
        return (val instanceof Number) ? NumberConversions.toDouble(val) : def;
    }
    
    @Override
    public boolean isDouble(@NotNull final String path) {
        final Object val = this.get(path);
        return val instanceof Double;
    }
    
    @Override
    public long getLong(@NotNull final String path) {
        final Object def = this.getDefault(path);
        return this.getLong(path, (def instanceof Number) ? NumberConversions.toLong(def) : 0L);
    }
    
    @Override
    public long getLong(@NotNull final String path, final long def) {
        final Object val = this.get(path, def);
        return (val instanceof Number) ? NumberConversions.toLong(val) : def;
    }
    
    @Override
    public boolean isLong(@NotNull final String path) {
        final Object val = this.get(path);
        return val instanceof Long;
    }
    
    @Nullable
    @Override
    public List<?> getList(@NotNull final String path) {
        final Object def = this.getDefault(path);
        return this.getList(path, (def instanceof List) ? ((List)def) : null);
    }
    
    @Contract("_, !null -> !null")
    @Nullable
    @Override
    public List<?> getList(@NotNull final String path, @Nullable final List<?> def) {
        final Object val = this.get(path, def);
        return (List<?>)((val instanceof List) ? val : def);
    }
    
    @Override
    public boolean isList(@NotNull final String path) {
        final Object val = this.get(path);
        return val instanceof List;
    }
    
    @NotNull
    @Override
    public List<String> getStringList(@NotNull final String path) {
        final List<?> list = this.getList(path);
        if (list == null) {
            return new ArrayList<String>(0);
        }
        final List<String> result = new ArrayList<String>();
        for (final Object object : list) {
            if (object instanceof String || this.isPrimitiveWrapper(object)) {
                result.add(String.valueOf(object));
            }
        }
        return result;
    }
    
    @NotNull
    @Override
    public List<Integer> getIntegerList(@NotNull final String path) {
        final List<?> list = this.getList(path);
        if (list == null) {
            return new ArrayList<Integer>(0);
        }
        final List<Integer> result = new ArrayList<Integer>();
        for (final Object object : list) {
            if (object instanceof final Integer n) {
                result.add(n);
            }
            else if (object instanceof final String s) {
                try {
                    result.add(Integer.valueOf(s));
                }
                catch (final Exception ex) {}
            }
            else if (object instanceof Character) {
                result.add((int)(char)object);
            }
            else {
                if (!(object instanceof Number)) {
                    continue;
                }
                result.add(((Number)object).intValue());
            }
        }
        return result;
    }
    
    @NotNull
    @Override
    public List<Boolean> getBooleanList(@NotNull final String path) {
        final List<?> list = this.getList(path);
        if (list == null) {
            return new ArrayList<Boolean>(0);
        }
        final List<Boolean> result = new ArrayList<Boolean>();
        for (final Object object : list) {
            if (object instanceof final Boolean b) {
                result.add(b);
            }
            else {
                if (!(object instanceof String)) {
                    continue;
                }
                if (Boolean.TRUE.toString().equals(object)) {
                    result.add(true);
                }
                else {
                    if (!Boolean.FALSE.toString().equals(object)) {
                        continue;
                    }
                    result.add(false);
                }
            }
        }
        return result;
    }
    
    @NotNull
    @Override
    public List<Double> getDoubleList(@NotNull final String path) {
        final List<?> list = this.getList(path);
        if (list == null) {
            return new ArrayList<Double>(0);
        }
        final List<Double> result = new ArrayList<Double>();
        for (final Object object : list) {
            if (object instanceof final Double n) {
                result.add(n);
            }
            else if (object instanceof final String s) {
                try {
                    result.add(Double.valueOf(s));
                }
                catch (final Exception ex) {}
            }
            else if (object instanceof Character) {
                result.add((double)(char)object);
            }
            else {
                if (!(object instanceof Number)) {
                    continue;
                }
                result.add(((Number)object).doubleValue());
            }
        }
        return result;
    }
    
    @NotNull
    @Override
    public List<Float> getFloatList(@NotNull final String path) {
        final List<?> list = this.getList(path);
        if (list == null) {
            return new ArrayList<Float>(0);
        }
        final List<Float> result = new ArrayList<Float>();
        for (final Object object : list) {
            if (object instanceof final Float n) {
                result.add(n);
            }
            else if (object instanceof final String s) {
                try {
                    result.add(Float.valueOf(s));
                }
                catch (final Exception ex) {}
            }
            else if (object instanceof Character) {
                result.add((float)(char)object);
            }
            else {
                if (!(object instanceof Number)) {
                    continue;
                }
                result.add(((Number)object).floatValue());
            }
        }
        return result;
    }
    
    @NotNull
    @Override
    public List<Long> getLongList(@NotNull final String path) {
        final List<?> list = this.getList(path);
        if (list == null) {
            return new ArrayList<Long>(0);
        }
        final List<Long> result = new ArrayList<Long>();
        for (final Object object : list) {
            if (object instanceof final Long n) {
                result.add(n);
            }
            else if (object instanceof final String s) {
                try {
                    result.add(Long.valueOf(s));
                }
                catch (final Exception ex) {}
            }
            else if (object instanceof Character) {
                result.add((long)(char)object);
            }
            else {
                if (!(object instanceof Number)) {
                    continue;
                }
                result.add(((Number)object).longValue());
            }
        }
        return result;
    }
    
    @NotNull
    @Override
    public List<Byte> getByteList(@NotNull final String path) {
        final List<?> list = this.getList(path);
        if (list == null) {
            return new ArrayList<Byte>(0);
        }
        final List<Byte> result = new ArrayList<Byte>();
        for (final Object object : list) {
            if (object instanceof final Byte b) {
                result.add(b);
            }
            else if (object instanceof final String s) {
                try {
                    result.add(Byte.valueOf(s));
                }
                catch (final Exception ex) {}
            }
            else if (object instanceof Character) {
                result.add((byte)(char)object);
            }
            else {
                if (!(object instanceof Number)) {
                    continue;
                }
                result.add(((Number)object).byteValue());
            }
        }
        return result;
    }
    
    @NotNull
    @Override
    public List<Character> getCharacterList(@NotNull final String path) {
        final List<?> list = this.getList(path);
        if (list == null) {
            return new ArrayList<Character>(0);
        }
        final List<Character> result = new ArrayList<Character>();
        for (final Object object : list) {
            if (object instanceof final Character c) {
                result.add(c);
            }
            else if (object instanceof final String str) {
                if (str.length() != 1) {
                    continue;
                }
                result.add(str.charAt(0));
            }
            else {
                if (!(object instanceof Number)) {
                    continue;
                }
                result.add((char)((Number)object).intValue());
            }
        }
        return result;
    }
    
    @NotNull
    @Override
    public List<Short> getShortList(@NotNull final String path) {
        final List<?> list = this.getList(path);
        if (list == null) {
            return new ArrayList<Short>(0);
        }
        final List<Short> result = new ArrayList<Short>();
        for (final Object object : list) {
            if (object instanceof final Short n) {
                result.add(n);
            }
            else if (object instanceof final String s) {
                try {
                    result.add(Short.valueOf(s));
                }
                catch (final Exception ex) {}
            }
            else if (object instanceof Character) {
                result.add((short)(char)object);
            }
            else {
                if (!(object instanceof Number)) {
                    continue;
                }
                result.add(((Number)object).shortValue());
            }
        }
        return result;
    }
    
    @NotNull
    @Override
    public List<Map<?, ?>> getMapList(@NotNull final String path) {
        final List<?> list = this.getList(path);
        final List<Map<?, ?>> result = new ArrayList<Map<?, ?>>();
        if (list == null) {
            return result;
        }
        for (final Object object : list) {
            if (object instanceof final Map map) {
                result.add(map);
            }
        }
        return result;
    }
    
    @Nullable
    @Override
    public <T> T getObject(@NotNull final String path, @NotNull final Class<T> clazz) {
        Preconditions.checkArgument(clazz != null, (Object)"Class cannot be null");
        final Object def = this.getDefault(path);
        return this.getObject(path, clazz, (T)((def != null && clazz.isInstance(def)) ? clazz.cast(def) : null));
    }
    
    @Contract("_, _, !null -> !null")
    @Nullable
    @Override
    public <T> T getObject(@NotNull final String path, @NotNull final Class<T> clazz, @Nullable final T def) {
        Preconditions.checkArgument(clazz != null, (Object)"Class cannot be null");
        final Object val = this.get(path, def);
        return (val != null && clazz.isInstance(val)) ? clazz.cast(val) : def;
    }
    
    @Nullable
    @Override
    public <T extends ConfigurationSerializable> T getSerializable(@NotNull final String path, @NotNull final Class<T> clazz) {
        return this.getObject(path, clazz);
    }
    
    @Contract("_, _, !null -> !null")
    @Nullable
    @Override
    public <T extends ConfigurationSerializable> T getSerializable(@NotNull final String path, @NotNull final Class<T> clazz, @Nullable final T def) {
        return this.getObject(path, clazz, def);
    }
    
    @Nullable
    @Override
    public Vector getVector(@NotNull final String path) {
        return this.getSerializable(path, Vector.class);
    }
    
    @Contract("_, !null -> !null")
    @Nullable
    @Override
    public Vector getVector(@NotNull final String path, @Nullable final Vector def) {
        return this.getSerializable(path, Vector.class, def);
    }
    
    @Override
    public boolean isVector(@NotNull final String path) {
        return this.getSerializable(path, Vector.class) != null;
    }
    
    @Nullable
    @Override
    public OfflinePlayer getOfflinePlayer(@NotNull final String path) {
        return this.getSerializable(path, OfflinePlayer.class);
    }
    
    @Contract("_, !null -> !null")
    @Nullable
    @Override
    public OfflinePlayer getOfflinePlayer(@NotNull final String path, @Nullable final OfflinePlayer def) {
        return this.getSerializable(path, OfflinePlayer.class, def);
    }
    
    @Override
    public boolean isOfflinePlayer(@NotNull final String path) {
        return this.getSerializable(path, OfflinePlayer.class) != null;
    }
    
    @Nullable
    @Override
    public ItemStack getItemStack(@NotNull final String path) {
        return this.getSerializable(path, ItemStack.class);
    }
    
    @Contract("_, !null -> !null")
    @Nullable
    @Override
    public ItemStack getItemStack(@NotNull final String path, @Nullable final ItemStack def) {
        return this.getSerializable(path, ItemStack.class, def);
    }
    
    @Override
    public boolean isItemStack(@NotNull final String path) {
        return this.getSerializable(path, ItemStack.class) != null;
    }
    
    @Nullable
    @Override
    public Color getColor(@NotNull final String path) {
        return this.getSerializable(path, Color.class);
    }
    
    @Contract("_, !null -> !null")
    @Nullable
    @Override
    public Color getColor(@NotNull final String path, @Nullable final Color def) {
        return this.getSerializable(path, Color.class, def);
    }
    
    @Override
    public boolean isColor(@NotNull final String path) {
        return this.getSerializable(path, Color.class) != null;
    }
    
    @Nullable
    @Override
    public Location getLocation(@NotNull final String path) {
        return this.getSerializable(path, Location.class);
    }
    
    @Contract("_, !null -> !null")
    @Nullable
    @Override
    public Location getLocation(@NotNull final String path, @Nullable final Location def) {
        return this.getSerializable(path, Location.class, def);
    }
    
    @Override
    public boolean isLocation(@NotNull final String path) {
        return this.getSerializable(path, Location.class) != null;
    }
    
    @Nullable
    @Override
    public ConfigurationSection getConfigurationSection(@NotNull final String path) {
        Object val = this.get(path, null);
        if (val != null) {
            return (val instanceof ConfigurationSection) ? ((ConfigurationSection)val) : null;
        }
        val = this.get(path, this.getDefault(path));
        return (val instanceof ConfigurationSection) ? this.createSection(path) : null;
    }
    
    @Override
    public boolean isConfigurationSection(@NotNull final String path) {
        final Object val = this.get(path);
        return val instanceof ConfigurationSection;
    }
    
    protected boolean isPrimitiveWrapper(@Nullable final Object input) {
        return input instanceof Integer || input instanceof Boolean || input instanceof Character || input instanceof Byte || input instanceof Short || input instanceof Double || input instanceof Long || input instanceof Float;
    }
    
    @Nullable
    protected Object getDefault(@NotNull final String path) {
        Preconditions.checkArgument(path != null, (Object)"Path cannot be null");
        final Configuration root = this.getRoot();
        final Configuration defaults = (root == null) ? null : root.getDefaults();
        return (defaults == null) ? null : defaults.get(createPath(this, path));
    }
    
    protected void mapChildrenKeys(@NotNull final Set<String> output, @NotNull final ConfigurationSection section, final boolean deep) {
        if (section instanceof final MemorySection sec) {
            for (final Map.Entry<String, SectionPathData> entry : sec.map.entrySet()) {
                output.add(createPath(section, entry.getKey(), this));
                if (deep && entry.getValue().getData() instanceof ConfigurationSection) {
                    final ConfigurationSection subsection = (ConfigurationSection)entry.getValue().getData();
                    this.mapChildrenKeys(output, subsection, deep);
                }
            }
        }
        else {
            final Set<String> keys = section.getKeys(deep);
            for (final String key : keys) {
                output.add(createPath(section, key, this));
            }
        }
    }
    
    protected void mapChildrenValues(@NotNull final Map<String, Object> output, @NotNull final ConfigurationSection section, final boolean deep) {
        if (section instanceof final MemorySection sec) {
            for (final Map.Entry<String, SectionPathData> entry : sec.map.entrySet()) {
                final String childPath = createPath(section, entry.getKey(), this);
                output.remove(childPath);
                output.put(childPath, entry.getValue().getData());
                if (entry.getValue().getData() instanceof ConfigurationSection && deep) {
                    this.mapChildrenValues(output, (ConfigurationSection)entry.getValue().getData(), deep);
                }
            }
        }
        else {
            final Map<String, Object> values = section.getValues(deep);
            for (final Map.Entry<String, Object> entry2 : values.entrySet()) {
                output.put(createPath(section, entry2.getKey(), this), entry2.getValue());
            }
        }
    }
    
    @NotNull
    public static String createPath(@NotNull final ConfigurationSection section, @Nullable final String key) {
        return createPath(section, key, (section == null) ? null : section.getRoot());
    }
    
    @NotNull
    public static String createPath(@NotNull final ConfigurationSection section, @Nullable final String key, @Nullable final ConfigurationSection relativeTo) {
        Preconditions.checkArgument(section != null, (Object)"Cannot create path without a section");
        final Configuration root = section.getRoot();
        if (root == null) {
            throw new IllegalStateException("Cannot create path without a root");
        }
        final char separator = root.options().pathSeparator();
        final StringBuilder builder = new StringBuilder();
        for (ConfigurationSection parent = section; parent != null && parent != relativeTo; parent = parent.getParent()) {
            if (builder.length() > 0) {
                builder.insert(0, separator);
            }
            builder.insert(0, parent.getName());
        }
        if (key != null && key.length() > 0) {
            if (builder.length() > 0) {
                builder.append(separator);
            }
            builder.append(key);
        }
        return builder.toString();
    }
    
    @NotNull
    @Override
    public List<String> getComments(@NotNull final String path) {
        final SectionPathData pathData = this.getSectionPathData(path);
        return (pathData == null) ? Collections.emptyList() : pathData.getComments();
    }
    
    @NotNull
    @Override
    public List<String> getInlineComments(@NotNull final String path) {
        final SectionPathData pathData = this.getSectionPathData(path);
        return (pathData == null) ? Collections.emptyList() : pathData.getInlineComments();
    }
    
    @Override
    public void setComments(@NotNull final String path, @Nullable final List<String> comments) {
        final SectionPathData pathData = this.getSectionPathData(path);
        if (pathData != null) {
            pathData.setComments(comments);
        }
    }
    
    @Override
    public void setInlineComments(@NotNull final String path, @Nullable final List<String> comments) {
        final SectionPathData pathData = this.getSectionPathData(path);
        if (pathData != null) {
            pathData.setInlineComments(comments);
        }
    }
    
    @Nullable
    private SectionPathData getSectionPathData(@NotNull final String path) {
        Preconditions.checkArgument(path != null, (Object)"Path cannot be null");
        final Configuration root = this.getRoot();
        if (root == null) {
            throw new IllegalStateException("Cannot access section without a root");
        }
        final char separator = root.options().pathSeparator();
        int i1 = -1;
        ConfigurationSection section = this;
        int i2;
        while ((i1 = path.indexOf(separator, i2 = i1 + 1)) != -1) {
            section = section.getConfigurationSection(path.substring(i2, i1));
            if (section == null) {
                return null;
            }
        }
        final String key = path.substring(i2);
        if (section == this) {
            final SectionPathData entry = this.map.get(key);
            if (entry != null) {
                return entry;
            }
        }
        else if (section instanceof final MemorySection memorySection) {
            return memorySection.getSectionPathData(key);
        }
        return null;
    }
    
    @Override
    public String toString() {
        final Configuration root = this.getRoot();
        return this.getClass().getSimpleName() + "[path='" + this.getCurrentPath() + "', root='" + ((root == null) ? null : root.getClass().getSimpleName()) + "']";
    }
}
