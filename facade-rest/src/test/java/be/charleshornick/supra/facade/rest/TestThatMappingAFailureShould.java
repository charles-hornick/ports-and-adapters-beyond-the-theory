package be.charleshornick.supra.facade.rest;

import be.charleshornick.supra.chargen.fault.SupraCause;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.pragmatica.lang.Cause;
import org.pragmatica.lang.Result;
import org.pragmatica.lang.utils.Causes;
import org.springframework.http.HttpStatus;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Mapping a failure to an HTTP response should")
class TestThatMappingAFailureShould {

    private static final Cause NOT_FOUND = new SupraCause.NotFound("character", "Borgrim");
    private static final Cause INVALID = new SupraCause.InvalidInput("race", "does.not.exist");
    private static final Cause CONFLICT = new SupraCause.Conflict("character.name", "already.taken");
    private static final Cause RULE = new SupraCause.RuleViolation("characteristic.points.maxed", "COURAGE");
    private static final Cause DEFECT = new SupraCause.Technical("snapshot.store.unexpected.error", new IllegalStateException("disk full"));

    private static Stream<Arguments> causesAndExpectedStatus() {
        return Stream.of(
                Arguments.of(NOT_FOUND, HttpStatus.NOT_FOUND),
                Arguments.of(INVALID, HttpStatus.BAD_REQUEST),
                Arguments.of(CONFLICT, HttpStatus.CONFLICT),
                Arguments.of(RULE, HttpStatus.UNPROCESSABLE_CONTENT)
        );
    }

    @ParameterizedTest(name = "{index} > {0} gives {1}")
    @MethodSource("causesAndExpectedStatus")
    @DisplayName("Translate a single cause")
    void translateASingleCause(final Cause cause, final HttpStatus expected) {
        final var response = ResultResponseMapper.toError(cause);

        assertThat(response.getStatusCode()).isEqualTo(expected);
        assertThat(response.getBody()).isEqualTo(cause.message());
    }

    @ParameterizedTest(name = "{index} > composite of {0} gives {1}")
    @MethodSource("causesAndExpectedStatus")
    @DisplayName("Translate a cause wrapped by Result.all the same way")
    void translateACauseWrappedInAComposite(final Cause cause, final HttpStatus expected) {
        final var response = ResultResponseMapper.toError(Causes.composite(Result.failure(cause)));

        assertThat(response.getStatusCode()).isEqualTo(expected);
        assertThat(response.getBody()).isEqualTo(cause.message());
    }

    private static Stream<Arguments> causesByPriority() {
        return Stream.of(
                Arguments.of(NOT_FOUND, INVALID, HttpStatus.NOT_FOUND),
                Arguments.of(INVALID, CONFLICT, HttpStatus.BAD_REQUEST),
                Arguments.of(CONFLICT, RULE, HttpStatus.CONFLICT)
        );
    }

    @ParameterizedTest(name = "{index} > {0} comes before {1}")
    @MethodSource("causesByPriority")
    @DisplayName("Use the status of the most relevant cause, whatever their order, and report every message")
    void useTheStatusOfTheMostRelevantCause(final Cause first, final Cause second, final HttpStatus expected) {
        final var response = ResultResponseMapper.toError(Causes.composite(Result.failure(first), Result.failure(second)));
        final var reversed = ResultResponseMapper.toError(Causes.composite(Result.failure(second), Result.failure(first)));

        assertThat(response.getStatusCode()).isEqualTo(expected);
        assertThat(response.getBody()).isEqualTo(first.message() + ", " + second.message());
        assertThat(reversed.getStatusCode()).isEqualTo(expected);
        assertThat(reversed.getBody()).isEqualTo(second.message() + ", " + first.message());
    }

    @Test
    @DisplayName("Hide everything behind an internal error when one of the causes is technical")
    void hideEverythingWhenOneCauseIsTechnical() {
        final var response = ResultResponseMapper.toError(Causes.composite(Result.failure(NOT_FOUND), Result.failure(DEFECT)));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isEqualTo("internal.error");
    }

    @Test
    @DisplayName("Answer an internal error for a cause the application does not declare")
    void answerAnInternalErrorForAnUnknownCause() {
        final var response = ResultResponseMapper.toError(Causes.cause("unknown"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isEqualTo("internal.error");
    }
}
