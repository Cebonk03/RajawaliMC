// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.logging.LogUtils;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Comparator;
import net.minecraft.CrashReportCategory;
import java.nio.charset.StandardCharsets;
import com.sun.jna.ptr.PointerByReference;
import java.util.Locale;
import java.util.OptionalInt;
import com.sun.jna.Pointer;
import com.sun.jna.Memory;
import com.sun.jna.platform.win32.Win32Exception;
import com.sun.jna.Native;
import com.sun.jna.platform.win32.Version;
import com.sun.jna.ptr.IntByReference;
import java.util.Optional;
import java.util.Iterator;
import com.sun.jna.platform.win32.Tlhelp32;
import com.sun.jna.platform.win32.Kernel32Util;
import com.sun.jna.platform.win32.Kernel32;
import com.google.common.collect.ImmutableList;
import com.sun.jna.Platform;
import java.util.List;
import org.slf4j.Logger;

public class NativeModuleLister
{
    private static final Logger LOGGER;
    private static final int LANG_MASK = 65535;
    private static final int DEFAULT_LANG = 1033;
    private static final int CODEPAGE_MASK = -65536;
    private static final int DEFAULT_CODEPAGE = 78643200;
    
    public static List<NativeModuleInfo> listModules() {
        if (!Platform.isWindows()) {
            return (List<NativeModuleInfo>)ImmutableList.of();
        }
        final int i = Kernel32.INSTANCE.GetCurrentProcessId();
        final ImmutableList.Builder<NativeModuleInfo> builder = ImmutableList.builder();
        for (final Tlhelp32.MODULEENTRY32W moduleentry32w : Kernel32Util.getModules(i)) {
            final String string = moduleentry32w.szModule();
            final Optional<NativeModuleVersion> optional = tryGetVersion(moduleentry32w.szExePath());
            builder.add(new NativeModuleInfo(string, optional));
        }
        return builder.build();
    }
    
    private static Optional<NativeModuleVersion> tryGetVersion(final String filename) {
        try {
            final IntByReference intByReference = new IntByReference();
            final int i = Version.INSTANCE.GetFileVersionInfoSize(filename, intByReference);
            if (i == 0) {
                final int lastError = Native.getLastError();
                if (lastError != 1813 && lastError != 1812) {
                    throw new Win32Exception(lastError);
                }
                return Optional.empty();
            }
            else {
                final Pointer pointer = (Pointer)new Memory((long)i);
                if (!Version.INSTANCE.GetFileVersionInfo(filename, 0, i, pointer)) {
                    throw new Win32Exception(Native.getLastError());
                }
                final IntByReference intByReference2 = new IntByReference();
                final Pointer pointer2 = queryVersionValue(pointer, "\\VarFileInfo\\Translation", intByReference2);
                final int[] intArray = pointer2.getIntArray(0L, intByReference2.getValue() / 4);
                final OptionalInt optionalInt = findLangAndCodepage(intArray);
                if (optionalInt.isEmpty()) {
                    return Optional.empty();
                }
                final int asInt = optionalInt.getAsInt();
                final int i2 = asInt & 0xFFFF;
                final int i3 = (asInt & 0xFFFF0000) >> 16;
                final String string = queryVersionString(pointer, langTableKey("FileDescription", i2, i3), intByReference2);
                final String string2 = queryVersionString(pointer, langTableKey("CompanyName", i2, i3), intByReference2);
                final String string3 = queryVersionString(pointer, langTableKey("FileVersion", i2, i3), intByReference2);
                return Optional.of(new NativeModuleVersion(string, string3, string2));
            }
        }
        catch (final Exception var14) {
            NativeModuleLister.LOGGER.info("Failed to find module info for {}", filename, var14);
            return Optional.empty();
        }
    }
    
    private static String langTableKey(final String key, final int lang, final int codepage) {
        return String.format(Locale.ROOT, "\\StringFileInfo\\%04x%04x\\%s", lang, codepage, key);
    }
    
    private static OptionalInt findLangAndCodepage(final int[] versionValue) {
        OptionalInt optionalInt = OptionalInt.empty();
        for (final int i : versionValue) {
            if ((i & 0xFFFF0000) == 0x4B00000 && (i & 0xFFFF) == 0x409) {
                return OptionalInt.of(i);
            }
            optionalInt = OptionalInt.of(i);
        }
        return optionalInt;
    }
    
    private static Pointer queryVersionValue(final Pointer block, final String subBlock, final IntByReference size) {
        final PointerByReference pointerByReference = new PointerByReference();
        if (!Version.INSTANCE.VerQueryValue(block, subBlock, pointerByReference, size)) {
            throw new UnsupportedOperationException("Can't get version value " + subBlock);
        }
        return pointerByReference.getValue();
    }
    
    private static String queryVersionString(final Pointer block, final String subBlock, final IntByReference size) {
        try {
            final Pointer pointer = queryVersionValue(block, subBlock, size);
            final byte[] byteArray = pointer.getByteArray(0L, (size.getValue() - 1) * 2);
            return new String(byteArray, StandardCharsets.UTF_16LE);
        }
        catch (final Exception var5) {
            return "";
        }
    }
    
    public static void addCrashSection(final CrashReportCategory crashSection) {
        crashSection.setDetail("Modules", () -> listModules().stream().sorted(Comparator.comparing(nativeModuleInfo -> nativeModuleInfo.name)).map(nativeModuleInfo -> "\n\t\t" + String.valueOf(nativeModuleInfo)).collect((Collector<? super Object, ?, String>)Collectors.joining()));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public static class NativeModuleInfo
    {
        public final String name;
        public final Optional<NativeModuleVersion> version;
        
        public NativeModuleInfo(final String name, final Optional<NativeModuleVersion> version) {
            this.name = name;
            this.version = version;
        }
        
        @Override
        public String toString() {
            return this.version.map(nativeModuleVersion -> this.name + ":" + String.valueOf(nativeModuleVersion)).orElse(this.name);
        }
    }
    
    public static class NativeModuleVersion
    {
        public final String description;
        public final String version;
        public final String company;
        
        public NativeModuleVersion(final String description, final String version, final String company) {
            this.description = description;
            this.version = version;
            this.company = company;
        }
        
        @Override
        public String toString() {
            return this.description + ":" + this.version + ":" + this.company;
        }
    }
}
