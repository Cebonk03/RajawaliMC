// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.minecraft;

import java.util.Map;
import java.util.Set;
import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import com.mojang.authlib.yggdrasil.request.AbuseReportRequest;
import javax.annotation.Nullable;
import com.mojang.authlib.yggdrasil.response.KeyPairResponse;
import java.util.concurrent.Executor;
import java.util.UUID;
import com.mojang.authlib.exceptions.AuthenticationException;

public interface UserApiService
{
    public static final UserApiService.UserProperties OFFLINE_PROPERTIES = new UserApiService.UserProperties((Set)Set.of(UserApiService.UserFlag.CHAT_ALLOWED, UserApiService.UserFlag.REALMS_ALLOWED, UserApiService.UserFlag.SERVERS_ALLOWED), (Map)Map.of());
    public static final UserApiService OFFLINE = new UserApiService.UserApiService$1();
    
    UserApiService.UserProperties fetchProperties() throws AuthenticationException;
    
    boolean isBlockedPlayer(final UUID p0);
    
    void refreshBlockList();
    
    TelemetrySession newTelemetrySession(final Executor p0);
    
    @Nullable
    KeyPairResponse getKeyPair();
    
    void reportAbuse(final AbuseReportRequest p0);
    
    boolean canSendReports();
    
    AbuseReportLimits getAbuseReportLimits();
}
