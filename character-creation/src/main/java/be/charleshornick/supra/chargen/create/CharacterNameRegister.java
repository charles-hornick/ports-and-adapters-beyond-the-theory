package be.charleshornick.supra.chargen.create;

import be.charleshornick.supra.chargen.fault.InvalidCharacterNameException;

class CharacterNameRegister {

    private final ForRegisteringName nameUnicityChecker;

    CharacterNameRegister(final ForRegisteringName nameUnicityChecker) {
        this.nameUnicityChecker = nameUnicityChecker;
    }

    String registering(final String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidCharacterNameException();
        }

        this.nameUnicityChecker.register(name);
        return name;
    }
}
