package be.charleshornick.supra.bootstrap;

import be.charleshornick.supra.chargen.create.CreateCharacter;
import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.lib.cqs.core.Bus;
import be.charleshornick.supra.lib.cqs.core.Command;
import be.charleshornick.supra.lib.cqs.core.CommandHandler;
import be.charleshornick.supra.lib.cqs.core.DefectBarrierCommandDecorator;
import be.charleshornick.supra.lib.cqs.spring.SpringBus;
import be.charleshornick.supra.lib.cqs.spring.TransactionalCommandDecorator;
import be.charleshornick.supra.lib.cqs.spring.WriteTransaction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.pragmatica.lang.Result;
import org.pragmatica.lang.Unit;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.PayloadApplicationEvent;

import java.util.List;

import static be.charleshornick.supra.bootstrap.TransactionAssertion.assertCancelledAtCommit;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * The first command creates a character and publishes an event. A listener reacts with a second command, which fails:
 * the companion already exists. Same handlers, same decorators, only their order changes.
 */
@DisplayName("Publishing an event should")
class TestThatPublishingAnEventShould {

    private static final String CHARACTER = "Astrid";
    private static final String COMPANION = "Brom";

    @Test
    @DisplayName("Keep the first command when the publication surrounds the transaction")
    void keepTheFirstCommandWhenThePublicationSurroundsTheTransaction() {
        try (var application = ApplicationFixture.start("sqlite", _ -> { })) {
            final var composition = new Composition(application);

            final var result = composition.execute(
                    composition.publishing(composition.transactional(composition.creation()))
            );

            assertThat(result).isEqualTo(Result.unitResult());
            assertThat(StoredCharacters.among(application, CHARACTER)).containsExactly(CHARACTER);
        }
    }

    @Test
    @DisplayName("Cancel the first command too when the transaction surrounds the publication")
    void cancelTheFirstCommandTooWhenTheTransactionSurroundsThePublication() {
        try (var application = ApplicationFixture.start("sqlite", _ -> { })) {
            final var composition = new Composition(application);

            final var result = composition.execute(
                    composition.transactional(composition.publishing(composition.creation()))
            );

            assertCancelledAtCommit(result);
            assertThat(StoredCharacters.among(application, CHARACTER)).isEmpty();
        }
    }

    private record CharacterCreated(String characterName) {
    }

    private record AddCompanionCommand(String companionName) implements Command {
    }

    private record AddCompanionHandler(CreateCharacter createCharacter) implements CommandHandler<AddCompanionCommand> {

        @Override
        public Result<Unit> handle(final AddCompanionCommand command) {
            return this.createCharacter.named(command.companionName()).mapToUnit();
        }

        @Override
        public Class<AddCompanionCommand> commandType() {
            return AddCompanionCommand.class;
        }
    }

    /** A primary adapter: it receives an event, adapts it and calls the application through the bus. */
    private record CharacterCreatedListener(Bus bus) implements ApplicationListener<PayloadApplicationEvent<CharacterCreated>> {

        @Override
        public void onApplicationEvent(final PayloadApplicationEvent<CharacterCreated> event) {
            this.bus.executeCommand(new AddCompanionCommand(COMPANION));
        }
    }

    /** Stacks the decorators by hand, so that their order can be read in each test. */
    private record Composition(ConfigurableApplicationContext application) {

        CommandHandler<CreateCharacterCommand> creation() {
            return new CreateCharacterCommand.Handler(() -> this.application.getBean(CreateCharacter.class));
        }

        <C extends Command> CommandHandler<C> transactional(final CommandHandler<C> handler) {
            return new TransactionalCommandDecorator<>(handler, this.application.getBean(WriteTransaction.class).template());
        }

        CommandHandler<CreateCharacterCommand> publishing(final CommandHandler<CreateCharacterCommand> handler) {
            return new PublishingCommandDecorator<>(handler, this.application, command -> new CharacterCreated(command.characterName()));
        }

        Result<Unit> execute(final CommandHandler<CreateCharacterCommand> creation) {
            final var createCharacter = this.application.getBean(CreateCharacter.class);
            createCharacter.named(COMPANION);

            final var bus = new SpringBus(
                    List.of(behindBarrier(creation), behindBarrier(this.transactional(new AddCompanionHandler(createCharacter)))),
                    List.of()
            );
            this.application.addApplicationListener(new CharacterCreatedListener(bus));

            return bus.executeCommand(new CreateCharacterCommand(CHARACTER));
        }

        private static <C extends Command> CommandHandler<C> behindBarrier(final CommandHandler<C> handler) {
            return new DefectBarrierCommandDecorator<>(handler, defect -> new SupraCause.Technical("handler.defect", defect));
        }
    }
}
