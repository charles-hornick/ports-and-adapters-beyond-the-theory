package be.charleshornick.supra.assertion;

import be.charleshornick.supra.chargen.fault.SupraCause;
import org.jspecify.annotations.NonNull;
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

    public static void assertFailureCause(final Result<?> result, final Cause expected) {
        final var cause = assertFailureOfType(result, expected.getClass());
        assertThat(cause.message()).contains(expected.message());
    }

    public static <C extends Cause> C assertFailureOfType(final Result<?> result, final Class<C> type) {
        final var cause = assertFailure(result);

        return cause.stream()
                .filter(type::isInstance)
                .map(type::cast)
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "expected failure containing %s but got: %s".formatted(
                                type.getSimpleName(),
                                cause.message()
                        )
                ));
    }
}
