// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.ban;

import org.bukkit.ban.ProfileBanList;
import org.bukkit.ban.IpBanList;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface BanListType<T>
{
    public static final BanListType<IpBanList> IP = new BanListTypeImpl<IpBanList>(IpBanList.class);
    public static final BanListType<ProfileBanList> PROFILE = new BanListTypeImpl<ProfileBanList>(ProfileBanList.class);
    
    Class<T> typeClass();
}
