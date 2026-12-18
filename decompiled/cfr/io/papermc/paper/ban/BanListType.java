/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.ban;

import io.papermc.paper.ban.BanListTypeImpl;
import org.bukkit.ban.IpBanList;
import org.bukkit.ban.ProfileBanList;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface BanListType<T> {
    public static final BanListType<IpBanList> IP = new BanListTypeImpl<IpBanList>(IpBanList.class);
    public static final BanListType<ProfileBanList> PROFILE = new BanListTypeImpl<ProfileBanList>(ProfileBanList.class);

    public Class<T> typeClass();
}

