// 
// Decompiled by Procyon v0.6.0
// 

package oshi.util;

import java.util.concurrent.TimeUnit;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import com.sun.jna.Platform;
import java.util.Map;
import java.util.function.Supplier;
import oshi.annotation.concurrent.ThreadSafe;

@ThreadSafe
public final class UserGroupInfo
{
    private static final Supplier<Map<String, String>> USERS_ID_MAP;
    private static final Supplier<Map<String, String>> GROUPS_ID_MAP;
    private static final boolean ELEVATED;
    
    private UserGroupInfo() {
    }
    
    public static boolean isElevated() {
        return UserGroupInfo.ELEVATED;
    }
    
    public static String getUser(final String userId) {
        return (String)UserGroupInfo.USERS_ID_MAP.get().getOrDefault((Object)userId, (Object)getentPasswd(userId));
    }
    
    public static String getGroupName(final String groupId) {
        return (String)UserGroupInfo.GROUPS_ID_MAP.get().getOrDefault((Object)groupId, (Object)getentGroup(groupId));
    }
    
    private static Map<String, String> getUserMap() {
        return parsePasswd(FileUtil.readFile("/etc/passwd"));
    }
    
    private static String getentPasswd(final String userId) {
        if (Platform.isAIX()) {
            return "unknown";
        }
        final Map<String, String> newUsers = parsePasswd(ExecutingCommand.runNative("getent passwd " + userId));
        UserGroupInfo.USERS_ID_MAP.get().putAll(newUsers);
        return newUsers.getOrDefault(userId, "unknown");
    }
    
    private static Map<String, String> parsePasswd(final List<String> passwd) {
        final Map<String, String> userMap = new ConcurrentHashMap<String, String>();
        for (final String entry : passwd) {
            final String[] split = entry.split(":");
            if (split.length > 2) {
                final String userName = split[0];
                final String uid = split[2];
                userMap.putIfAbsent(uid, userName);
            }
        }
        return userMap;
    }
    
    private static Map<String, String> getGroupMap() {
        return parseGroup(FileUtil.readFile("/etc/group"));
    }
    
    private static String getentGroup(final String groupId) {
        if (Platform.isAIX()) {
            return "unknown";
        }
        final Map<String, String> newGroups = parseGroup(ExecutingCommand.runNative("getent group " + groupId));
        UserGroupInfo.GROUPS_ID_MAP.get().putAll(newGroups);
        return newGroups.getOrDefault(groupId, "unknown");
    }
    
    private static Map<String, String> parseGroup(final List<String> group) {
        final Map<String, String> groupMap = new ConcurrentHashMap<String, String>();
        for (final String entry : group) {
            final String[] split = entry.split(":");
            if (split.length > 2) {
                final String groupName = split[0];
                final String gid = split[2];
                groupMap.putIfAbsent(gid, groupName);
            }
        }
        return groupMap;
    }
    
    static {
        USERS_ID_MAP = Memoizer.memoize(UserGroupInfo::getUserMap, TimeUnit.MINUTES.toNanos(5L));
        GROUPS_ID_MAP = Memoizer.memoize(UserGroupInfo::getGroupMap, TimeUnit.MINUTES.toNanos(5L));
        ELEVATED = (0 == ParseUtil.parseIntOrDefault(ExecutingCommand.getFirstAnswer("id -u"), -1));
    }
}
