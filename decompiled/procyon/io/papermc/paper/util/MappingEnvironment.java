// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import net.minecraft.world.entity.MobCategory;
import java.util.jar.Manifest;
import java.util.Objects;
import java.io.InputStream;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class MappingEnvironment
{
    public static final boolean DISABLE_PLUGIN_REMAPPING;
    public static final String LEGACY_CB_VERSION = "v1_21_R7";
    private static final String MAPPINGS_HASH;
    private static final boolean REOBF;
    
    private MappingEnvironment() {
    }
    
    public static boolean reobf() {
        return MappingEnvironment.REOBF;
    }
    
    public static boolean hasMappings() {
        return MappingEnvironment.MAPPINGS_HASH != null;
    }
    
    public static InputStream mappingsStream() {
        return Objects.requireNonNull(mappingsStreamIfPresent(), "Missing mappings!");
    }
    
    public static InputStream mappingsStreamIfPresent() {
        return MappingEnvironment.class.getClassLoader().getResourceAsStream("META-INF/mappings/reobf.tiny");
    }
    
    public static String mappingsHash() {
        return Objects.requireNonNull(MappingEnvironment.MAPPINGS_HASH, "MAPPINGS_HASH");
    }
    
    private static String readMappingsHash() {
        final Manifest manifest = JarManifests.manifest(MappingEnvironment.class);
        if (manifest != null) {
            final Object hash = manifest.getMainAttributes().getValue("Included-Mappings-Hash");
            if (hash != null) {
                return hash.toString();
            }
        }
        final InputStream stream = mappingsStreamIfPresent();
        if (stream == null) {
            return null;
        }
        return Hashing.sha256(stream);
    }
    
    private static boolean checkReobf() {
        final Class<?> clazz = MobCategory.class;
        if (clazz.getSimpleName().equals("MobCategory")) {
            return false;
        }
        if (clazz.getSimpleName().equals("EnumCreatureType")) {
            return true;
        }
        throw new IllegalStateException();
    }
    
    static {
        DISABLE_PLUGIN_REMAPPING = Boolean.getBoolean("paper.disablePluginRemapping");
        MAPPINGS_HASH = readMappingsHash();
        REOBF = checkReobf();
    }
}
