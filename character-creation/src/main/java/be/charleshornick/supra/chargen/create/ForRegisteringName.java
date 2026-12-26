package be.charleshornick.supra.chargen.create;

import be.charleshornick.supra.chargen.fault.CharacterAlreadyExistsException;

public interface ForRegisteringName {

    /** @throws CharacterAlreadyExistsException when the name is already taken */
    void register(String name);
}
