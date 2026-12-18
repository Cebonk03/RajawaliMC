// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.block.bed;

import net.kyori.adventure.text.Component;

record BedEnterActionImpl(BedRuleResult canSleep, BedRuleResult canSetSpawn, BedEnterProblem problem, Component errorMessage) implements BedEnterAction {}
