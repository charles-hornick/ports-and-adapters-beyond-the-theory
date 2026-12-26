package be.charleshornick.supra.chargen.fault;

public class CharacterAlreadyExistsException extends RuntimeException {

    public CharacterAlreadyExistsException(final String characterName, final Throwable origin) {
        super("Character '" + characterName + "' already exists", origin);
    }
}
