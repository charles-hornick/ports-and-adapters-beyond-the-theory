package be.charleshornick.supra.bootstrap;

import be.charleshornick.supra.chargen.fault.SupraCause;
import org.pragmatica.lang.Cause;
import org.pragmatica.lang.Result;
import org.pragmatica.lang.Unit;
import org.springframework.transaction.UnexpectedRollbackException;

import static org.assertj.core.api.Assertions.assertThat;

final class TransactionAssertion {

    private TransactionAssertion() {
    }

    /** The handler answered with a success, but the commit was refused, and the barrier converted the exception. */
    static void assertCancelledAtCommit(final Result<Unit> result) {
        final Cause cause = result.fold(failure -> failure, _ -> {
            throw new AssertionError("expected a failure, but the command succeeded");
        });

        assertThat(cause).isInstanceOfSatisfying(SupraCause.Technical.class, technical -> {
            assertThat(technical.code()).isEqualTo("handler.defect");
            assertThat(technical.origin()).isInstanceOf(UnexpectedRollbackException.class);
        });
    }
}
