package be.charleshornick.supra;

import be.charleshornick.supra.chargen.create.CreateCharacter;
import be.charleshornick.supra.chargen.create.ForRegisteringName;
import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.fixture.DefaultCharacterData;
import be.charleshornick.supra.fixture.SnapshotFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.pragmatica.lang.Result;

import static be.charleshornick.supra.assertion.ResultAssertion.assertFailureCause;
import static be.charleshornick.supra.assertion.ResultAssertion.assertSuccess;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Creating a new character should")
public class TestThatCreatingNewCharacterShould {

    @Test
    @DisplayName("Succeed when the name is available")
    void succeedWhenNameIsFreeToUse() {
        final var snapshot = assertSuccess(
                new CreateCharacter(_ -> Result.unitResult(), Result::success).named(DefaultCharacterData.NAME)
        );

        assertThat(snapshot).isEqualTo(SnapshotFixture.getDefaultOne());
    }

    @Test
    @DisplayName("Failed when the name is already taken")
    void failedWhenNameIsAlreadyTaken() {
        final ForRegisteringName forRegisteringName = _ -> Result.failure(new SupraCause.Conflict("character.name", "already.taken"));

        assertFailureCause(
                new CreateCharacter(forRegisteringName, Result::success).named(DefaultCharacterData.NAME),
                new SupraCause.Conflict("character.name", "already.taken")
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   " })
    @DisplayName("Failed when name is empty")
    void failWhenNameIsEmpty(final String name) {
        assertFailureCause(
                new CreateCharacter(_ -> Result.unitResult(), Result::success).named(name),
                new SupraCause.InvalidInput("character.name", "cannot.be.empty")
        );
    }
}
