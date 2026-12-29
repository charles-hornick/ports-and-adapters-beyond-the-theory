package be.charleshornick.supra.bootstrap;

import be.charleshornick.supra.chargen.create.CreateCharacter;
import be.charleshornick.supra.lib.cqs.core.Command;
import be.charleshornick.supra.lib.cqs.core.CommandHandler;
import org.pragmatica.lang.Result;
import org.pragmatica.lang.Unit;

import java.util.function.Supplier;

/** A command like the ones of the primary adapters: one character, one transaction. */
record CreateCharacterCommand(String characterName) implements Command {

    /** The port is resolved at the first call: the handler is registered before the port exists. */
    record Handler(Supplier<CreateCharacter> createCharacter) implements CommandHandler<CreateCharacterCommand> {

        @Override
        public Result<Unit> handle(final CreateCharacterCommand command) {
            return this.createCharacter.get().named(command.characterName()).mapToUnit();
        }

        @Override
        public Class<CreateCharacterCommand> commandType() {
            return CreateCharacterCommand.class;
        }
    }
}
