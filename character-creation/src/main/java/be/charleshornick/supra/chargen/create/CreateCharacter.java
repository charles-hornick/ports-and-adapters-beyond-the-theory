package be.charleshornick.supra.chargen.create;

import be.charleshornick.supra.chargen.ForStoringSnapshot;
import be.charleshornick.supra.chargen.state.snapshot.Snapshot;

public final class CreateCharacter {

    private final ForRegisteringName forRegisteringName;
    private final ForStoringSnapshot forStoringSnapshot;

    public CreateCharacter(final ForRegisteringName forRegisteringName, final ForStoringSnapshot forStoringSnapshot) {
        this.forRegisteringName = forRegisteringName;
        this.forStoringSnapshot = forStoringSnapshot;
    }

    /**
     * @throws be.charleshornick.supra.chargen.fault.InvalidCharacterNameException when the name is empty
     * @throws be.charleshornick.supra.chargen.fault.CharacterAlreadyExistsException when the name is already taken
     */
    public Snapshot named(final String characterName) {
        final var name = new CharacterNameRegister(this.forRegisteringName).registering(characterName);

        return this.forStoringSnapshot
                .store(Character.withName(name).doSnapshot())
                .fold(
                        cause -> { throw new IllegalStateException(cause.message()); },
                        snapshot -> snapshot
                );
    }
}
