// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.util.UndashedUuid;
import java.util.UUID;
import java.net.URI;

public class CommonLinks
{
    public static final URI GDPR;
    public static final URI EULA;
    public static final URI PRIVACY_STATEMENT;
    public static final URI ATTRIBUTION;
    public static final URI LICENSES;
    public static final URI BUY_MINECRAFT_JAVA;
    public static final URI ACCOUNT_SETTINGS;
    public static final URI SNAPSHOT_FEEDBACK;
    public static final URI RELEASE_FEEDBACK;
    public static final URI SNAPSHOT_BUGS_FEEDBACK;
    public static final URI GENERAL_HELP;
    public static final URI ACCESSIBILITY_HELP;
    public static final URI REPORTING_HELP;
    public static final URI SUSPENSION_HELP;
    public static final URI BLOCKING_HELP;
    public static final URI SYMLINK_HELP;
    public static final URI START_REALMS_TRIAL;
    public static final URI BUY_REALMS;
    public static final URI REALMS_TERMS;
    public static final URI REALMS_CONTENT_CREATION;
    public static final String EXTEND_REALMS_LINK = "https://aka.ms/ExtendJavaRealms";
    public static final String INTENTIONAL_GAME_DESIGN_BUG_ID = "MCPE-28723";
    public static final URI INTENTIONAL_GAME_DESIGN_BUG;
    
    public static String extendRealms(final String subscriptionId, final UUID profileId, final boolean isTrial) {
        return (subscriptionId == null) ? "https://aka.ms/ExtendJavaRealms" : (extendRealms(subscriptionId, profileId) + "&ref=" + (isTrial ? "expiredTrial" : "expiredRealm"));
    }
    
    public static String extendRealms(final String subscriptionId, final UUID profileId) {
        return (subscriptionId == null) ? "https://aka.ms/ExtendJavaRealms" : ("https://aka.ms/ExtendJavaRealms?subscriptionId=" + subscriptionId + "&profileId=" + UndashedUuid.toString(profileId));
    }
    
    static {
        GDPR = URI.create("https://aka.ms/MinecraftGDPR");
        EULA = URI.create("https://aka.ms/MinecraftEULA");
        PRIVACY_STATEMENT = URI.create("http://go.microsoft.com/fwlink/?LinkId=521839");
        ATTRIBUTION = URI.create("https://aka.ms/MinecraftJavaAttribution");
        LICENSES = URI.create("https://aka.ms/MinecraftJavaLicenses");
        BUY_MINECRAFT_JAVA = URI.create("https://aka.ms/BuyMinecraftJava");
        ACCOUNT_SETTINGS = URI.create("https://aka.ms/JavaAccountSettings");
        SNAPSHOT_FEEDBACK = URI.create("https://aka.ms/snapshotfeedback?ref=game");
        RELEASE_FEEDBACK = URI.create("https://aka.ms/javafeedback?ref=game");
        SNAPSHOT_BUGS_FEEDBACK = URI.create("https://aka.ms/snapshotbugs?ref=game");
        GENERAL_HELP = URI.create("https://aka.ms/Minecraft-Support");
        ACCESSIBILITY_HELP = URI.create("https://aka.ms/MinecraftJavaAccessibility");
        REPORTING_HELP = URI.create("https://aka.ms/aboutjavareporting");
        SUSPENSION_HELP = URI.create("https://aka.ms/mcjavamoderation");
        BLOCKING_HELP = URI.create("https://aka.ms/javablocking");
        SYMLINK_HELP = URI.create("https://aka.ms/MinecraftSymLinks");
        START_REALMS_TRIAL = URI.create("https://aka.ms/startjavarealmstrial");
        BUY_REALMS = URI.create("https://aka.ms/BuyJavaRealms");
        REALMS_TERMS = URI.create("https://aka.ms/MinecraftRealmsTerms");
        REALMS_CONTENT_CREATION = URI.create("https://aka.ms/MinecraftRealmsContentCreator");
        INTENTIONAL_GAME_DESIGN_BUG = URI.create("https://bugs.mojang.com/browse/MCPE-28723");
    }
}
