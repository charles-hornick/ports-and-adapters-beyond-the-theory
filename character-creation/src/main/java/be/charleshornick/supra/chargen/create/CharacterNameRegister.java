package be.charleshornick.supra.chargen.create;

import be.charleshornick.supra.chargen.fault.SupraCause;
import org.pragmatica.lang.Result;
import org.pragmatica.lang.Verify;

class CharacterNameRegister {

    private final ForRegisteringName nameUnicityChecker;

    CharacterNameRegister(final ForRegisteringName nameUnicityChecker) {
        this.nameUnicityChecker = nameUnicityChecker;
    }

    Result<String> registering(final String name) {
        return Verify.ensure(name, Verify.Is::notBlank, new SupraCause.InvalidInput("character.name", "cannot.be.empty"))
                .flatMap(this.nameUnicityChecker::register)
                .map(_ -> name);
    }
}
