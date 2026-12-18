// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements;

import net.minecraft.util.ExtraCodecs;
import java.util.Locale;
import java.time.ZoneId;
import java.time.temporal.TemporalAccessor;
import net.minecraft.util.Util;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import com.mojang.datafixers.kinds.Applicative;
import java.util.HashMap;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Comparator;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.function.Function;
import java.util.List;
import com.google.common.collect.Lists;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.FriendlyByteBuf;
import java.util.Iterator;
import java.util.Set;
import com.google.common.collect.Maps;
import java.util.Map;
import java.time.Instant;
import com.mojang.serialization.Codec;
import java.time.format.DateTimeFormatter;

public class AdvancementProgress implements Comparable<AdvancementProgress>
{
    private static final DateTimeFormatter OBTAINED_TIME_FORMAT;
    private static final Codec<Instant> OBTAINED_TIME_CODEC;
    private static final Codec<Map<String, CriterionProgress>> CRITERIA_CODEC;
    public static final Codec<AdvancementProgress> CODEC;
    private final Map<String, CriterionProgress> criteria;
    private AdvancementRequirements requirements;
    
    private AdvancementProgress(final Map<String, CriterionProgress> criteria) {
        this.requirements = AdvancementRequirements.EMPTY;
        this.criteria = criteria;
    }
    
    public AdvancementProgress() {
        this.requirements = AdvancementRequirements.EMPTY;
        this.criteria = (Map<String, CriterionProgress>)Maps.newHashMap();
    }
    
    public void update(final AdvancementRequirements requirements) {
        final Set<String> set = requirements.names();
        this.criteria.entrySet().removeIf(entry -> !set.contains(entry.getKey()));
        for (final String string : set) {
            this.criteria.putIfAbsent(string, new CriterionProgress());
        }
        this.requirements = requirements;
    }
    
    public boolean isDone() {
        return this.requirements.test(this::isCriterionDone);
    }
    
    public boolean hasProgress() {
        for (final CriterionProgress criterionProgress : this.criteria.values()) {
            if (criterionProgress.isDone()) {
                return true;
            }
        }
        return false;
    }
    
    public boolean grantProgress(final String criterionName) {
        final CriterionProgress criterionProgress = this.criteria.get(criterionName);
        if (criterionProgress != null && !criterionProgress.isDone()) {
            criterionProgress.grant();
            return true;
        }
        return false;
    }
    
    public boolean revokeProgress(final String criterionName) {
        final CriterionProgress criterionProgress = this.criteria.get(criterionName);
        if (criterionProgress != null && criterionProgress.isDone()) {
            criterionProgress.revoke();
            return true;
        }
        return false;
    }
    
    @Override
    public String toString() {
        return "AdvancementProgress{criteria=" + String.valueOf(this.criteria) + ", requirements=" + String.valueOf(this.requirements);
    }
    
    public void serializeToNetwork(final FriendlyByteBuf buffer) {
        buffer.writeMap(this.criteria, FriendlyByteBuf::writeUtf, (buffer1, value) -> value.serializeToNetwork(buffer1));
    }
    
    public static AdvancementProgress fromNetwork(final FriendlyByteBuf buffer) {
        final Map<String, CriterionProgress> map = buffer.readMap(FriendlyByteBuf::readUtf, CriterionProgress::fromNetwork);
        return new AdvancementProgress(map);
    }
    
    public CriterionProgress getCriterion(final String criterionName) {
        return this.criteria.get(criterionName);
    }
    
    private boolean isCriterionDone(final String criterionName) {
        final CriterionProgress criterion = this.getCriterion(criterionName);
        return criterion != null && criterion.isDone();
    }
    
    public float getPercent() {
        if (this.criteria.isEmpty()) {
            return 0.0f;
        }
        final float f = (float)this.requirements.size();
        final float f2 = (float)this.countCompletedRequirements();
        return f2 / f;
    }
    
    public Component getProgressText() {
        if (this.criteria.isEmpty()) {
            return null;
        }
        final int size = this.requirements.size();
        if (size <= 1) {
            return null;
        }
        final int i = this.countCompletedRequirements();
        return Component.translatable("advancements.progress", i, size);
    }
    
    private int countCompletedRequirements() {
        return this.requirements.count(this::isCriterionDone);
    }
    
    public Iterable<String> getRemainingCriteria() {
        final List<String> list = (List<String>)Lists.newArrayList();
        for (final Map.Entry<String, CriterionProgress> entry : this.criteria.entrySet()) {
            if (!entry.getValue().isDone()) {
                list.add(entry.getKey());
            }
        }
        return list;
    }
    
    public Iterable<String> getCompletedCriteria() {
        final List<String> list = (List<String>)Lists.newArrayList();
        for (final Map.Entry<String, CriterionProgress> entry : this.criteria.entrySet()) {
            if (entry.getValue().isDone()) {
                list.add(entry.getKey());
            }
        }
        return list;
    }
    
    public Instant getFirstProgressDate() {
        return this.criteria.values().stream().map((Function<? super CriterionProgress, ? extends Instant>)CriterionProgress::getObtained).filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(null);
    }
    
    @Override
    public int compareTo(final AdvancementProgress other) {
        final Instant firstProgressDate = this.getFirstProgressDate();
        final Instant firstProgressDate2 = other.getFirstProgressDate();
        if (firstProgressDate == null && firstProgressDate2 != null) {
            return 1;
        }
        if (firstProgressDate != null && firstProgressDate2 == null) {
            return -1;
        }
        return (firstProgressDate == null && firstProgressDate2 == null) ? 0 : firstProgressDate.compareTo(firstProgressDate2);
    }
    
    static {
        OBTAINED_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss Z", Locale.ROOT);
        OBTAINED_TIME_CODEC = ExtraCodecs.temporalCodec(AdvancementProgress.OBTAINED_TIME_FORMAT).xmap((Function<? super TemporalAccessor, ? extends Instant>)Instant::from, instant -> instant.atZone(ZoneId.systemDefault()));
        CRITERIA_CODEC = Codec.unboundedMap(Codec.STRING, AdvancementProgress.OBTAINED_TIME_CODEC).xmap(map -> Util.mapValues((Map<Object, Object>)map, (Function<? super Object, CriterionProgress>)CriterionProgress::new), map -> map.entrySet().stream().filter(entry -> entry.getValue().isDone()).collect(Collectors.toMap((Function<? super Object, ?>)Map.Entry::getKey, entry -> Objects.requireNonNull(entry.getValue().getObtained()))));
        CODEC = RecordCodecBuilder.create(instance -> instance.group(AdvancementProgress.CRITERIA_CODEC.optionalFieldOf("criteria", Map.of()).forGetter(advancementProgress -> advancementProgress.criteria), Codec.BOOL.fieldOf("done").orElse(true).forGetter(AdvancementProgress::isDone)).apply(instance, (map, _boolean) -> {
            new AdvancementProgress(new HashMap<String, CriterionProgress>(map));
            final AdvancementProgress advancementProgress2;
            return (Map<String, CriterionProgress>)advancementProgress2;
        }));
    }
}
