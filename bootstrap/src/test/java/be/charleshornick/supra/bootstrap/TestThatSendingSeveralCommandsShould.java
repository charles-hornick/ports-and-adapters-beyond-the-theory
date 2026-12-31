package be.charleshornick.supra.bootstrap;

import be.charleshornick.supra.chargen.create.CreateCharacter;
import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.lib.cqs.core.Bus;
import be.charleshornick.supra.lib.cqs.core.Command;
import be.charleshornick.supra.lib.cqs.core.CommandHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.pragmatica.lang.Result;
import org.pragmatica.lang.Unit;
import org.springframework.context.support.GenericApplicationContext;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static be.charleshornick.supra.bootstrap.TransactionAssertion.assertCancelledAtCommit;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Same four commands, same tolerance for the duplicate. Only the sender changes.
 */
@DisplayName("Sending several commands should")
class TestThatSendingSeveralCommandsShould {

    private static final List<String> NAMES = List.of("Astrid", "Brom", "Astrid", "Cedany");

    private static final Result<Unit> CREATED = Result.unitResult();
    private static final Result<Unit> DUPLICATE = Result.failure(new SupraCause.Conflict("character", "name.already.exists"));

    @Test
    @DisplayName("Keep every success when they are sent one after the other, in front of the bus")
    void keepEverySuccessWhenTheyAreSentInFrontOfTheBus() {
        try (var application = ApplicationFixture.start("sqlite", TestThatSendingSeveralCommandsShould::addCreation)) {
            final var bus = application.getBean(Bus.class);

            final var results = NAMES.stream().map(name -> bus.executeCommand(new CreateCharacterCommand(name))).toList();

            assertThat(results).containsExactly(CREATED, CREATED, DUPLICATE, CREATED);
            assertThat(StoredCharacters.among(application, "Astrid", "Brom", "Cedany"))
                    .containsExactly("Astrid", "Brom", "Cedany");
        }
    }

    @Test
    @DisplayName("Lose everything, even what returned a success, when a handler sends them")
    void loseEverythingWhenAHandlerSendsThem() {
        final var results = new ArrayList<Result<Unit>>();

        try (var application = ApplicationFixture.start("sqlite", context -> {
            addCreation(context);
            context.registerBean(CreatePartyHandler.class, () -> new CreatePartyHandler(() -> context.getBean(Bus.class), results));
        })) {
            final var party = application.getBean(Bus.class).executeCommand(new CreatePartyCommand(NAMES));

            assertThat(results).containsExactly(CREATED, CREATED, DUPLICATE, CREATED);
            assertThat(StoredCharacters.among(application, "Astrid", "Brom", "Cedany")).isEmpty();
            assertCancelledAtCommit(party);
        }
    }

    private static void addCreation(final GenericApplicationContext context) {
        context.registerBean(CreateCharacterCommand.Handler.class,
                () -> new CreateCharacterCommand.Handler(() -> context.getBean(CreateCharacter.class)));
    }

    private record CreatePartyCommand(List<String> characterNames) implements Command {
    }

    /** DO NOT COPY. A handler that calls the bus: each inner command joins the transaction of this one. */
    private record CreatePartyHandler(Supplier<Bus> bus, List<Result<Unit>> results) implements CommandHandler<CreatePartyCommand> {

        @Override
        public Result<Unit> handle(final CreatePartyCommand command) {
            command.characterNames().stream()
                    .map(CreateCharacterCommand::new)
                    .map(this.bus.get()::executeCommand)
                    .forEach(this.results::add);

            return Result.unitResult();
        }

        @Override
        public Class<CreatePartyCommand> commandType() {
            return CreatePartyCommand.class;
        }
    }
}
