package be.charleshornick.supra.facade.rest;

import be.charleshornick.supra.chargen.fault.SupraCause;
import org.pragmatica.lang.Cause;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class ResultResponseMapper {
    private static final Logger log = LoggerFactory.getLogger(ResultResponseMapper.class);

    /**
     * A response has only one status. RFC 9457 (section 3) recommends the most relevant or urgent problem, without
     * giving an order. This one follows the questions a request raises: does the target exist, can the input be read,
     * does it collide with another resource, does the state of the character allow it?
     */
    private static final List<HttpStatus> PRIORITY = List.of(
            HttpStatus.NOT_FOUND,
            HttpStatus.BAD_REQUEST,
            HttpStatus.CONFLICT,
            HttpStatus.UNPROCESSABLE_CONTENT
    );

    private ResultResponseMapper() {
    }

    /**
     * {@code Result.all} wraps its failures in a composite, even when there is only one: the causes are unwrapped first.
     * A defect hides all the others.
     */
    public static ResponseEntity<String> toError(final Cause cause) {
        final var causes = cause.stream().toList();
        causes.forEach(ResultResponseMapper::logDefect);

        final var statuses = causes.stream().map(ResultResponseMapper::toStatus).toList();
        if (statuses.contains(HttpStatus.INTERNAL_SERVER_ERROR)) {
            return ResponseEntity.internalServerError().body("internal.error");
        }

        return ResponseEntity
                .status(Collections.min(statuses, Comparator.comparingInt(PRIORITY::indexOf)))
                .body(causes.stream().map(Cause::message).collect(Collectors.joining(", ")));
    }

    private static HttpStatus toStatus(final Cause cause) {
        return (cause instanceof final SupraCause supraCause) ? toStatus(supraCause) : HttpStatus.INTERNAL_SERVER_ERROR;
    }

    private static HttpStatus toStatus(final SupraCause cause) {
        return switch (cause) {
            case SupraCause.RuleViolation _ -> HttpStatus.UNPROCESSABLE_CONTENT;
            case SupraCause.InvalidInput _  -> HttpStatus.BAD_REQUEST;
            case SupraCause.NotFound _      -> HttpStatus.NOT_FOUND;
            case SupraCause.Conflict _      -> HttpStatus.CONFLICT;
            case SupraCause.Technical _     -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

    private static void logDefect(final Cause cause) {
        if (cause instanceof final SupraCause.Technical defect) {
            log.error("Technical failure: {}", defect.message(), defect.origin());
        } else if (!(cause instanceof SupraCause)) {
            log.error("Undeclared cause: {}", cause.message());
        }
    }
}
