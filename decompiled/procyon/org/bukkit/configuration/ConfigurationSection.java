// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.configuration;

import java.util.Objects;
import net.kyori.adventure.text.serializer.ComponentEncoder;
import net.kyori.adventure.text.serializer.ComponentDecoder;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Color;
import org.bukkit.inventory.ItemStack;
import org.bukkit.OfflinePlayer;
import org.bukkit.util.Vector;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import java.util.List;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import java.util.Set;

public interface ConfigurationSection
{
    @NotNull
    Set<String> getKeys(final boolean p0);
    
    @NotNull
    Map<String, Object> getValues(final boolean p0);
    
    boolean contains(@NotNull final String p0);
    
    boolean contains(@NotNull final String p0, final boolean p1);
    
    boolean isSet(@NotNull final String p0);
    
    @Nullable
    String getCurrentPath();
    
    @NotNull
    String getName();
    
    @Nullable
    Configuration getRoot();
    
    @Nullable
    ConfigurationSection getParent();
    
    @Nullable
    Object get(@NotNull final String p0);
    
    @Contract("_, !null -> !null")
    @Nullable
    Object get(@NotNull final String p0, @Nullable final Object p1);
    
    void set(@NotNull final String p0, @Nullable final Object p1);
    
    @NotNull
    ConfigurationSection createSection(@NotNull final String p0);
    
    @NotNull
    ConfigurationSection createSection(@NotNull final String p0, @NotNull final Map<?, ?> p1);
    
    @Nullable
    String getString(@NotNull final String p0);
    
    @Contract("_, !null -> !null")
    @Nullable
    String getString(@NotNull final String p0, @Nullable final String p1);
    
    boolean isString(@NotNull final String p0);
    
    int getInt(@NotNull final String p0);
    
    int getInt(@NotNull final String p0, final int p1);
    
    boolean isInt(@NotNull final String p0);
    
    boolean getBoolean(@NotNull final String p0);
    
    boolean getBoolean(@NotNull final String p0, final boolean p1);
    
    boolean isBoolean(@NotNull final String p0);
    
    double getDouble(@NotNull final String p0);
    
    double getDouble(@NotNull final String p0, final double p1);
    
    boolean isDouble(@NotNull final String p0);
    
    long getLong(@NotNull final String p0);
    
    long getLong(@NotNull final String p0, final long p1);
    
    boolean isLong(@NotNull final String p0);
    
    @Nullable
    List<?> getList(@NotNull final String p0);
    
    @Contract("_, !null -> !null")
    @Nullable
    List<?> getList(@NotNull final String p0, @Nullable final List<?> p1);
    
    boolean isList(@NotNull final String p0);
    
    @NotNull
    List<String> getStringList(@NotNull final String p0);
    
    @NotNull
    List<Integer> getIntegerList(@NotNull final String p0);
    
    @NotNull
    List<Boolean> getBooleanList(@NotNull final String p0);
    
    @NotNull
    List<Double> getDoubleList(@NotNull final String p0);
    
    @NotNull
    List<Float> getFloatList(@NotNull final String p0);
    
    @NotNull
    List<Long> getLongList(@NotNull final String p0);
    
    @NotNull
    List<Byte> getByteList(@NotNull final String p0);
    
    @NotNull
    List<Character> getCharacterList(@NotNull final String p0);
    
    @NotNull
    List<Short> getShortList(@NotNull final String p0);
    
    @NotNull
    List<Map<?, ?>> getMapList(@NotNull final String p0);
    
    @Nullable
     <T> T getObject(@NotNull final String p0, @NotNull final Class<T> p1);
    
    @Contract("_, _, !null -> !null")
    @Nullable
     <T> T getObject(@NotNull final String p0, @NotNull final Class<T> p1, @Nullable final T p2);
    
    @Nullable
     <T extends ConfigurationSerializable> T getSerializable(@NotNull final String p0, @NotNull final Class<T> p1);
    
    @Contract("_, _, !null -> !null")
    @Nullable
     <T extends ConfigurationSerializable> T getSerializable(@NotNull final String p0, @NotNull final Class<T> p1, @Nullable final T p2);
    
    @Nullable
    Vector getVector(@NotNull final String p0);
    
    @Contract("_, !null -> !null")
    @Nullable
    Vector getVector(@NotNull final String p0, @Nullable final Vector p1);
    
    boolean isVector(@NotNull final String p0);
    
    @Nullable
    OfflinePlayer getOfflinePlayer(@NotNull final String p0);
    
    @Contract("_, !null -> !null")
    @Nullable
    OfflinePlayer getOfflinePlayer(@NotNull final String p0, @Nullable final OfflinePlayer p1);
    
    boolean isOfflinePlayer(@NotNull final String p0);
    
    @Nullable
    ItemStack getItemStack(@NotNull final String p0);
    
    @Contract("_, !null -> !null")
    @Nullable
    ItemStack getItemStack(@NotNull final String p0, @Nullable final ItemStack p1);
    
    boolean isItemStack(@NotNull final String p0);
    
    @Nullable
    Color getColor(@NotNull final String p0);
    
    @Contract("_, !null -> !null")
    @Nullable
    Color getColor(@NotNull final String p0, @Nullable final Color p1);
    
    boolean isColor(@NotNull final String p0);
    
    @Nullable
    Location getLocation(@NotNull final String p0);
    
    @Contract("_, !null -> !null")
    @Nullable
    Location getLocation(@NotNull final String p0, @Nullable final Location p1);
    
    boolean isLocation(@NotNull final String p0);
    
    @Nullable
    ConfigurationSection getConfigurationSection(@NotNull final String p0);
    
    boolean isConfigurationSection(@NotNull final String p0);
    
    @Nullable
    ConfigurationSection getDefaultSection();
    
    void addDefault(@NotNull final String p0, @Nullable final Object p1);
    
    @NotNull
    List<String> getComments(@NotNull final String p0);
    
    @NotNull
    List<String> getInlineComments(@NotNull final String p0);
    
    void setComments(@NotNull final String p0, @Nullable final List<String> p1);
    
    void setInlineComments(@NotNull final String p0, @Nullable final List<String> p1);
    
    default Component getRichMessage(@NotNull final String path) {
        return this.getRichMessage(path, null);
    }
    
    @Contract("_, !null -> !null")
    default Component getRichMessage(@NotNull final String path, final Component fallback) {
        return this.getComponent(path, MiniMessage.miniMessage(), fallback);
    }
    
    default void setRichMessage(@NotNull final String path, final Component value) {
        this.setComponent(path, MiniMessage.miniMessage(), value);
    }
    
    @Nullable
    default <C extends Component> C getComponent(@NotNull final String path, final ComponentDecoder<? super String, C> decoder) {
        return this.getComponent(path, decoder, (C)null);
    }
    
    @Contract("_, _, !null -> !null")
    @Nullable
    default <C extends Component> C getComponent(@NotNull final String path, final ComponentDecoder<? super String, C> decoder, @Nullable final C fallback) {
        Objects.requireNonNull(decoder, "decoder");
        final String value = this.getString(path);
        return decoder.deserializeOr(value, fallback);
    }
    
    default <C extends Component> void setComponent(@NotNull final String path, final ComponentEncoder<C, String> encoder, @Nullable final C value) {
        Objects.requireNonNull(encoder, "encoder");
        this.set(path, encoder.serializeOrNull(value));
    }
}
