package be.charleshornick.supra;

import be.charleshornick.supra.chargen.create.CreateCharacter;
import be.charleshornick.supra.chargen.create.ForRegisteringName;
import be.charleshornick.supra.chargen.fault.CharacterAlreadyExistsException;
import be.charleshornick.supra.chargen.fault.InvalidCharacterNameException;
import be.charleshornick.supra.fixture.DefaultCharacterData;
import be.charleshornick.supra.fixture.SnapshotFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.pragmatica.lang.Result;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Creating a new character should")
public class TestThatCreatingNewCharacterShould {

    private static final ForRegisteringName EVERY_NAME_IS_FREE = _ -> {};

    @Test
    @DisplayName("Succeed when the name is available")
    void succeedWhenNameIsFreeToUse() {
        final var snapshot = new CreateCharacter(EVERY_NAME_IS_FREE, Result::success).named(DefaultCharacterData.NAME);

        assertThat(snapshot).isEqualTo(SnapshotFixture.getDefaultOne());
    }

    @Test
    @DisplayName("Failed when the name is already taken")
    void failedWhenNameIsAlreadyTaken() {
        final ForRegisteringName forRegisteringName = name -> { throw new CharacterAlreadyExistsException(name, null); };

        assertThatThrownBy(() -> new CreateCharacter(forRegisteringName, Result::success).named(DefaultCharacterData.NAME))
                .isInstanceOf(CharacterAlreadyExistsException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   " })
    @DisplayName("Failed when name is empty")
    void failWhenNameIsEmpty(final String name) {
        assertThatThrownBy(() -> new CreateCharacter(EVERY_NAME_IS_FREE, Result::success).named(name))
                .isInstanceOf(InvalidCharacterNameException.class);
    }
}
