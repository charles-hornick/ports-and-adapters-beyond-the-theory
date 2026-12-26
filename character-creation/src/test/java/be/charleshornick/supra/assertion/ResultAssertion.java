package be.charleshornick.supra.assertion;

import be.charleshornick.supra.chargen.fault.SupraCause;
import org.pragmatica.lang.Cause;
import org.pragmatica.lang.Result;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public final class ResultAssertion {

    private ResultAssertion() {}

    public static <T> T assertSuccess(final Result<T> result) {
        return result.fold(
                cause -> { throw new AssertionError("expected success but failed with: " + cause.message()) ; },
                value -> value
        );
    }

    public static Cause assertFailure(final Result<?> result) {
        final var cause = result.fold(
                c -> c,
                value -> { throw new AssertionError("expected failure but succeeded with: " + value); }
        );
        denyUnexpectedDefect(cause);
        return cause;
    }

    private static void denyUnexpectedDefect(final Cause cause) {
        cause.stream()
                .filter(SupraCause.Technical.class::isInstance)
                .findFirst()
                .ifPresent(defect -> {
                    throw new AssertionError("unexpected technical failure: " + defect.message());
                });
    }

    public static SupraCause.Technical assertTechnicalFailure(final Result<?> result) {
        return result.fold(
                ResultAssertion::mustFindTechnicalFailure,
                value -> { throw new AssertionError("expected failure but succeeded with: " + value); }
        );
    }

    private static SupraCause.Technical mustFindTechnicalFailure(final Cause cause) {
        return cause.stream()
                .filter(SupraCause.Technical.class::isInstance)
                .map(SupraCause.Technical.class::cast)
                .findFirst()
                .orElseThrow(() -> new AssertionError("expected a technical failure but got: " + cause.message()));
    }

    /** The failure carries exactly the expected cause, and nothing else. */
    public static void assertFailureCause(final Result<?> result, final Cause expected) {
        assertThat(assertFailureOfType(result, expected.getClass())).isEqualTo(expected);
    }

    /** The failure carries exactly one cause, of the expected type. */
    public static <C extends Cause> C assertFailureOfType(final Result<?> result, final Class<C> type) {
        final var causes = assertFailure(result).stream().toList();

        if (causes.size() != 1 || !type.isInstance(causes.getFirst())) {
            throw new AssertionError("expected only one %s but got: %s".formatted(type.getSimpleName(), causes));
        }
        return type.cast(causes.getFirst());
    }

    /** The failure carries the expected cause, possibly among others. */
    public static void assertFailureContaining(final Result<?> result, final Cause expected) {
        assertThat(assertFailure(result).stream().toList().contains(expected))
                .as("failure containing %s", expected)
                .isTrue();
    }
}
