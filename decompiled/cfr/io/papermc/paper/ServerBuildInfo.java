/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper;

import java.time.Instant;
import java.util.Optional;
import java.util.OptionalInt;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.util.Services;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface ServerBuildInfo {
    public static final Key BRAND_PAPER_ID = Key.key("papermc", "paper");

    public static ServerBuildInfo buildInfo() {
        final class Holder {
            static final Optional<ServerBuildInfo> INSTANCE = Services.service(ServerBuildInfo.class);
            private static transient /* synthetic */ String LhrdLHaYIa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            Holder() {
            }
        }
        return Holder.INSTANCE.orElseThrow();
    }

    public Key brandId();

    @ApiStatus.Experimental
    public boolean isBrandCompatible(Key var1);

    public String brandName();

    public String minecraftVersionId();

    public String minecraftVersionName();

    public OptionalInt buildNumber();

    public Instant buildTime();

    public Optional<String> gitBranch();

    public Optional<String> gitCommit();

    public String asString(StringRepresentation var1);

    public static enum StringRepresentation {
        VERSION_SIMPLE,
        VERSION_FULL;

    }
}

