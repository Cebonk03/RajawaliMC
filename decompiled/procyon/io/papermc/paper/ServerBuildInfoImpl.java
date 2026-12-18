// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper;

import com.google.common.base.Strings;
import java.time.temporal.TemporalUnit;
import java.time.temporal.ChronoUnit;
import org.jetbrains.annotations.NotNull;
import org.bukkit.craftbukkit.Main;
import net.minecraft.SharedConstants;
import java.util.function.Function;
import java.util.jar.Manifest;
import io.papermc.paper.util.JarManifests;
import org.bukkit.craftbukkit.CraftServer;
import java.util.Optional;
import java.time.Instant;
import java.util.OptionalInt;
import net.kyori.adventure.key.Key;

record ServerBuildInfoImpl(Key brandId, String brandName, String minecraftVersionId, String minecraftVersionName, OptionalInt buildNumber, Instant buildTime, Optional<String> gitBranch, Optional<String> gitCommit) implements ServerBuildInfo {
    private static final String ATTRIBUTE_BRAND_ID = "Brand-Id";
    private static final String ATTRIBUTE_BRAND_NAME = "Brand-Name";
    private static final String ATTRIBUTE_BUILD_TIME = "Build-Time";
    private static final String ATTRIBUTE_BUILD_NUMBER = "Build-Number";
    private static final String ATTRIBUTE_GIT_BRANCH = "Git-Branch";
    private static final String ATTRIBUTE_GIT_COMMIT = "Git-Commit";
    private static final String BRAND_PAPER_NAME = "UniverseSpigot";
    private static final String BUILD_DEV = "DEV";
    
    public ServerBuildInfoImpl {
        this(JarManifests.manifest(CraftServer.class));
    }
    
    private ServerBuildInfoImpl(final Manifest manifest) {
        this(getManifestAttribute(manifest, "Brand-Id").map((Function<? super String, ? extends Key>)Key::key).orElse(ServerBuildInfoImpl.BRAND_PAPER_ID), getManifestAttribute(manifest, "Brand-Name").orElse("UniverseSpigot"), SharedConstants.getCurrentVersion().id(), SharedConstants.getCurrentVersion().name(), getManifestAttribute(manifest, "Build-Number").map((Function<? super String, ?>)Integer::parseInt).map((Function<? super Object, ? extends OptionalInt>)OptionalInt::of).orElse(OptionalInt.empty()), getManifestAttribute(manifest, "Build-Time").map((Function<? super String, ? extends Instant>)Instant::parse).orElse(Main.BOOT_TIME), getManifestAttribute(manifest, "Git-Branch"), getManifestAttribute(manifest, "Git-Commit"));
    }
    
    @Override
    public boolean isBrandCompatible(@NotNull final Key brandId) {
        return brandId.equals(this.brandId);
    }
    
    @NotNull
    @Override
    public String asString(@NotNull final StringRepresentation representation) {
        final StringBuilder sb = new StringBuilder();
        sb.append(this.minecraftVersionId);
        final boolean hasGitBranch = this.gitBranch.isPresent();
        final boolean hasGitCommit = this.gitCommit.isPresent();
        if (hasGitBranch || hasGitCommit) {
            sb.append('-');
        }
        if (hasGitBranch && representation == StringRepresentation.VERSION_FULL) {
            sb.append(this.gitBranch.get());
            if (hasGitCommit) {
                sb.append('@');
            }
        }
        if (hasGitCommit) {
            sb.append(this.gitCommit.get());
        }
        if (representation == StringRepresentation.VERSION_FULL) {
            sb.append(' ');
            sb.append('(');
            sb.append(this.buildTime.truncatedTo(ChronoUnit.SECONDS));
            sb.append(')');
        }
        return sb.toString();
    }
    
    private static Optional<String> getManifestAttribute(final Manifest manifest, final String name) {
        final String value = (manifest != null) ? manifest.getMainAttributes().getValue(name) : null;
        return Optional.ofNullable(Strings.emptyToNull(value));
    }
}
