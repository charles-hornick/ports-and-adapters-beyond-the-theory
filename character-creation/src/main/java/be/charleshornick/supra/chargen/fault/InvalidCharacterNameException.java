package be.charleshornick.supra.chargen.fault;

public class InvalidCharacterNameException extends RuntimeException {

    public InvalidCharacterNameException() {
        super("Character name cannot be empty");
    }
}
