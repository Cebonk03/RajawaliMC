/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper;

import com.google.common.base.Strings;
import io.papermc.paper.ServerBuildInfo;
import io.papermc.paper.util.JarManifests;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.jar.Manifest;
import net.kyori.adventure.key.Key;
import net.minecraft.SharedConstants;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.Main;
import org.jetbrains.annotations.NotNull;

public record ServerBuildInfoImpl(Key brandId, String brandName, String minecraftVersionId, String minecraftVersionName, OptionalInt buildNumber, Instant buildTime, Optional<String> gitBranch, Optional<String> gitCommit) implements ServerBuildInfo
{
    private static final String ATTRIBUTE_BRAND_ID = "Brand-Id";
    private static final String ATTRIBUTE_BRAND_NAME = "Brand-Name";
    private static final String ATTRIBUTE_BUILD_TIME = "Build-Time";
    private static final String ATTRIBUTE_BUILD_NUMBER = "Build-Number";
    private static final String ATTRIBUTE_GIT_BRANCH = "Git-Branch";
    private static final String ATTRIBUTE_GIT_COMMIT = "Git-Commit";
    private static final String BRAND_PAPER_NAME = "UniverseSpigot";
    private static final String BUILD_DEV = "DEV";
    private static transient /* synthetic */ String aXnaURuTAr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ServerBuildInfoImpl() {
        this(JarManifests.manifest(CraftServer.class));
    }

    private ServerBuildInfoImpl(Manifest manifest) {
        this(ServerBuildInfoImpl.getManifestAttribute(manifest, ATTRIBUTE_BRAND_ID).map(Key::key).orElse(BRAND_PAPER_ID), ServerBuildInfoImpl.getManifestAttribute(manifest, ATTRIBUTE_BRAND_NAME).orElse(BRAND_PAPER_NAME), SharedConstants.getCurrentVersion().id(), SharedConstants.getCurrentVersion().name(), ServerBuildInfoImpl.getManifestAttribute(manifest, ATTRIBUTE_BUILD_NUMBER).map(Integer::parseInt).map(OptionalInt::of).orElse(OptionalInt.empty()), ServerBuildInfoImpl.getManifestAttribute(manifest, ATTRIBUTE_BUILD_TIME).map(Instant::parse).orElse(Main.BOOT_TIME), ServerBuildInfoImpl.getManifestAttribute(manifest, ATTRIBUTE_GIT_BRANCH), ServerBuildInfoImpl.getManifestAttribute(manifest, ATTRIBUTE_GIT_COMMIT));
    }

    @Override
    public boolean isBrandCompatible(@NotNull Key brandId) {
        return brandId.equals(this.brandId);
    }

    @Override
    @NotNull
    public String asString(@NotNull ServerBuildInfo.StringRepresentation representation) {
        StringBuilder sb = new StringBuilder();
        sb.append(this.minecraftVersionId);
        boolean hasGitBranch = this.gitBranch.isPresent();
        boolean hasGitCommit = this.gitCommit.isPresent();
        if (hasGitBranch || hasGitCommit) {
            sb.append('-');
        }
        if (hasGitBranch && representation == ServerBuildInfo.StringRepresentation.VERSION_FULL) {
            sb.append(this.gitBranch.get());
            if (hasGitCommit) {
                sb.append('@');
            }
        }
        if (hasGitCommit) {
            sb.append(this.gitCommit.get());
        }
        if (representation == ServerBuildInfo.StringRepresentation.VERSION_FULL) {
            sb.append(' ');
            sb.append('(');
            sb.append(this.buildTime.truncatedTo(ChronoUnit.SECONDS));
            sb.append(')');
        }
        return sb.toString();
    }

    private static Optional<String> getManifestAttribute(Manifest manifest, String name) {
        String value = manifest != null ? manifest.getMainAttributes().getValue(name) : null;
        return Optional.ofNullable(Strings.emptyToNull(value));
    }
}

