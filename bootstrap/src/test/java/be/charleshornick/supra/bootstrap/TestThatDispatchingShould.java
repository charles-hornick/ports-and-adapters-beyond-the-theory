package be.charleshornick.supra.bootstrap;

import be.charleshornick.supra.chargen.create.CreateCharacter;
import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.chargen.retrieve.snapshot.GetLatestSnapshot;
import be.charleshornick.supra.lib.cqs.core.Bus;
import be.charleshornick.supra.lib.cqs.core.Command;
import be.charleshornick.supra.lib.cqs.core.CommandHandler;
import be.charleshornick.supra.lib.cqs.core.NonTransactional;
import be.charleshornick.supra.lib.cqs.core.Query;
import be.charleshornick.supra.lib.cqs.core.QueryHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.pragmatica.lang.Result;
import org.pragmatica.lang.Unit;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Dispatching a command or a query should")
class TestThatDispatchingShould {

    private static final String NAME = "Borgrim";

    @Test
    @DisplayName("Return a technical failure and roll back when a command handler has a bug")
    void returnATechnicalFailureAndRollBackWhenACommandHandlerHasABug() {
        final var bug = new IllegalStateException("bug");

        try (var application = ApplicationFixture.start("sqlite", context -> addCommandWithBugAfterCreation(context, bug))) {
            assertThat(application.getBean(Bus.class).executeCommand(new ACommand())).isEqualTo(defect(bug));

            assertThat(application.getBean(GetLatestSnapshot.class).forCharacterNamed(NAME))
                    .isEqualTo(Result.failure(new SupraCause.NotFound("character", NAME)));
        }
    }

    @Test
    @DisplayName("Return a technical failure when a query handler has a bug")
    void returnATechnicalFailureWhenAQueryHandlerHasABug() {
        final var bug = new IllegalStateException("bug");
        final var handler = new AQueryHandler(() -> { throw bug; });

        try (var application = ApplicationFixture.start("sqlite", context -> addQuery(context, handler))) {
            assertThat(application.getBean(Bus.class).executeQuery(new AQuery())).isEqualTo(defect(bug));
        }
    }

    @Test
    @DisplayName("Return a technical failure when a non transactional handler has a bug")
    void returnATechnicalFailureWhenANonTransactionalHandlerHasABug() {
        final var bug = new IllegalStateException("bug");
        final var handler = new ANonTransactionalQueryHandler(() -> { throw bug; });

        try (var application = ApplicationFixture.start("sqlite", context -> addQuery(context, handler))) {
            assertThat(application.getBean(Bus.class).executeQuery(new AQuery())).isEqualTo(defect(bug));
        }
    }

    @Test
    @DisplayName("Return a technical failure when the transaction cannot start")
    void returnATechnicalFailureWhenTheTransactionCannotStart() {
        final var noConnection = new CannotCreateTransactionException("no connection");
        final var handler = new AQueryHandler(() -> Result.success(true));

        try (var application = ApplicationFixture.start("sqlite", context -> {
            context.registerBean(PlatformTransactionManager.class, () -> new UnreachableDatabase(noConnection));
            addQuery(context, handler);
        })) {
            assertThat(application.getBean(Bus.class).executeQuery(new AQuery())).isEqualTo(defect(noConnection));
        }
    }

    @Test
    @DisplayName("Run a non transactional handler without transaction")
    void runANonTransactionalHandlerWithoutTransaction() {
        final var handler = new ANonTransactionalQueryHandler(
                () -> Result.success(TransactionSynchronizationManager.isActualTransactionActive())
        );

        try (var application = ApplicationFixture.start("sqlite", context -> addQuery(context, handler))) {
            assertThat(application.getBean(Bus.class).executeQuery(new AQuery())).isEqualTo(Result.success(false));
        }
    }

    private static Result<?> defect(final Exception origin) {
        return Result.failure(new SupraCause.Technical("handler.defect", origin));
    }

    private static void addCommandWithBugAfterCreation(final GenericApplicationContext context, final RuntimeException bug) {
        context.registerBean(ACommandHandler.class, () -> new ACommandHandler(() -> {
            context.getBean(CreateCharacter.class).named(NAME);
            throw bug;
        }));
    }

    private static void addQuery(final GenericApplicationContext context, final QueryHandler<Boolean, AQuery> handler) {
        context.registerBean(QueryHandler.class, () -> handler);
    }

    private record ACommand() implements Command {
    }

    private record AQuery() implements Query<Boolean> {
    }

    private record ACommandHandler(Supplier<Result<Unit>> behaviour) implements CommandHandler<ACommand> {

        @Override
        public Result<Unit> handle(final ACommand command) {
            return this.behaviour.get();
        }

        @Override
        public Class<ACommand> commandType() {
            return ACommand.class;
        }
    }

    private record AQueryHandler(Supplier<Result<Boolean>> behaviour) implements QueryHandler<Boolean, AQuery> {

        @Override
        public Result<Boolean> handle(final AQuery query) {
            return this.behaviour.get();
        }

        @Override
        public Class<AQuery> queryType() {
            return AQuery.class;
        }
    }

    private record ANonTransactionalQueryHandler(Supplier<Result<Boolean>> behaviour)
            implements QueryHandler<Boolean, AQuery>, NonTransactional {

        @Override
        public Result<Boolean> handle(final AQuery query) {
            return this.behaviour.get();
        }

        @Override
        public Class<AQuery> queryType() {
            return AQuery.class;
        }
    }

    private record UnreachableDatabase(CannotCreateTransactionException reason) implements PlatformTransactionManager {

        @Override
        public TransactionStatus getTransaction(final TransactionDefinition definition) {
            throw this.reason;
        }

        @Override
        public void commit(final TransactionStatus status) {
            throw new IllegalStateException("no transaction was started");
        }

        @Override
        public void rollback(final TransactionStatus status) {
            throw new IllegalStateException("no transaction was started");
        }
    }
}
