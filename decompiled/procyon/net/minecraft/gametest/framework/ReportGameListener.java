// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import java.util.Optional;
import com.google.common.base.MoreObjects;
import org.apache.commons.lang3.exception.ExceptionUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.ChatFormatting;
import java.util.Locale;

class ReportGameListener implements GameTestListener
{
    private int attempts;
    private int successes;
    
    public ReportGameListener() {
        this.attempts = 0;
        this.successes = 0;
    }
    
    @Override
    public void testStructureLoaded(final GameTestInfo testInfo) {
        ++this.attempts;
    }
    
    private void handleRetry(final GameTestInfo testInfo, final GameTestRunner runner, final boolean passed) {
        final RetryOptions retryOptions = testInfo.retryOptions();
        String string = String.format(Locale.ROOT, "[Run: %4d, Ok: %4d, Fail: %4d", this.attempts, this.successes, this.attempts - this.successes);
        if (!retryOptions.unlimitedTries()) {
            string += String.format(Locale.ROOT, ", Left: %4d", retryOptions.numberOfTries() - this.attempts);
        }
        string = string;
        final String string2 = String.valueOf(testInfo.id()) + " " + (passed ? "passed" : "failed") + "! " + testInfo.getRunTime() + "ms";
        final String string3 = String.format(Locale.ROOT, "%-53s%s", string, string2);
        if (passed) {
            reportPassed(testInfo, string3);
        }
        else {
            say(testInfo.getLevel(), ChatFormatting.RED, string3);
        }
        if (retryOptions.hasTriesLeft(this.attempts, this.successes)) {
            runner.rerunTest(testInfo);
        }
    }
    
    @Override
    public void testPassed(final GameTestInfo test, final GameTestRunner runner) {
        ++this.successes;
        if (test.retryOptions().hasRetries()) {
            this.handleRetry(test, runner, true);
        }
        else if (!test.isFlaky()) {
            reportPassed(test, String.valueOf(test.id()) + " passed! (" + test.getRunTime() + "ms / " + test.getTick() + "gameticks)");
        }
        else if (this.successes >= test.requiredSuccesses()) {
            reportPassed(test, String.valueOf(test) + " passed " + this.successes + " times of " + this.attempts + " attempts.");
        }
        else {
            say(test.getLevel(), ChatFormatting.GREEN, "Flaky test " + String.valueOf(test) + " succeeded, attempt: " + this.attempts + " successes: " + this.successes);
            runner.rerunTest(test);
        }
    }
    
    @Override
    public void testFailed(final GameTestInfo test, final GameTestRunner runner) {
        if (!test.isFlaky()) {
            reportFailure(test, test.getError());
            if (test.retryOptions().hasRetries()) {
                this.handleRetry(test, runner, false);
            }
        }
        else {
            final GameTestInstance test2 = test.getTest();
            String string = "Flaky test " + String.valueOf(test) + " failed, attempt: " + this.attempts + "/" + test2.maxAttempts();
            if (test2.requiredSuccesses() > 1) {
                string = string + ", successes: " + this.successes + " (" + test2.requiredSuccesses() + " required)";
            }
            say(test.getLevel(), ChatFormatting.YELLOW, string);
            if (test.maxAttempts() - this.attempts + this.successes >= test.requiredSuccesses()) {
                runner.rerunTest(test);
            }
            else {
                reportFailure(test, new ExhaustedAttemptsException(this.attempts, this.successes, test));
            }
        }
    }
    
    @Override
    public void testAddedForRerun(final GameTestInfo oldTest, final GameTestInfo newTest, final GameTestRunner runner) {
        newTest.addListener(this);
    }
    
    public static void reportPassed(final GameTestInfo testInfo, final String message) {
        getTestInstanceBlockEntity(testInfo).ifPresent(blockEntity -> blockEntity.setSuccess());
        visualizePassedTest(testInfo, message);
    }
    
    private static void visualizePassedTest(final GameTestInfo testInfo, final String message) {
        say(testInfo.getLevel(), ChatFormatting.GREEN, message);
        GlobalTestReporter.onTestSuccess(testInfo);
    }
    
    protected static void reportFailure(final GameTestInfo testInfo, final Throwable error) {
        Component description;
        if (error instanceof final GameTestAssertException gameTestAssertException) {
            description = gameTestAssertException.getDescription();
        }
        else {
            description = Component.literal(Util.describeError(error));
        }
        getTestInstanceBlockEntity(testInfo).ifPresent(blockEntity -> blockEntity.setErrorMessage(description));
        visualizeFailedTest(testInfo, error);
    }
    
    protected static void visualizeFailedTest(final GameTestInfo testInfo, final Throwable error) {
        final String string = error.getMessage() + ((error.getCause() == null) ? "" : (" cause: " + Util.describeError(error.getCause())));
        final String string2 = (testInfo.isRequired() ? "" : "(optional) ") + String.valueOf(testInfo.id()) + " failed! " + string;
        say(testInfo.getLevel(), testInfo.isRequired() ? ChatFormatting.RED : ChatFormatting.YELLOW, string2);
        final Throwable throwable = MoreObjects.firstNonNull(ExceptionUtils.getRootCause(error), error);
        if (throwable instanceof final GameTestAssertPosException gameTestAssertPosException) {
            testInfo.getTestInstanceBlockEntity().markError(gameTestAssertPosException.getAbsolutePos(), gameTestAssertPosException.getMessageToShowAtBlock());
        }
        GlobalTestReporter.onTestFailed(testInfo);
    }
    
    private static Optional<TestInstanceBlockEntity> getTestInstanceBlockEntity(final GameTestInfo testInfo) {
        final ServerLevel level = testInfo.getLevel();
        final Optional<BlockPos> optional = Optional.ofNullable(testInfo.getTestBlockPos());
        return optional.flatMap(pos -> level.getBlockEntity(pos, BlockEntityType.TEST_INSTANCE_BLOCK));
    }
    
    protected static void say(final ServerLevel level, final ChatFormatting formatting, final String message) {
        level.getPlayers(player -> true).forEach(player -> player.sendSystemMessage(Component.literal(message).withStyle(formatting)));
    }
}
