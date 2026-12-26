package be.charleshornick.supra;

import be.charleshornick.supra.chargen.ForStoringSnapshot;
import be.charleshornick.supra.chargen.define.ForLoadingSnapshot;
import be.charleshornick.supra.chargen.define.characteristic.DefineCharacteristic;
import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.fixture.DefaultCharacterData;
import be.charleshornick.supra.fixture.SnapshotFixture;
import be.charleshornick.supra.chargen.characteristic.PrimaryCharacteristicName;
import be.charleshornick.supra.chargen.race.RaceName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.pragmatica.lang.Option;
import org.pragmatica.lang.Result;

import java.util.Map;

import static be.charleshornick.supra.assertion.ResultAssertion.*;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Removing a point to primary characteristic should")
class TestThatRemovingOnePointToCharacteristicShould {

    private final ForStoringSnapshot forStoringSnapshot = Result::success;

    @Test
    @DisplayName("Fail when no race is defined")
    void failWhenNoRaceIsDefined() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getDefaultOne()));

        final var result = new DefineCharacteristic(forLoadingSnapshot, forStoringSnapshot)
                .byRemovingOnePoint()
                .toCharacteristicNamed(PrimaryCharacteristicName.COURAGE)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.RuleViolation("race.mandatory", "cannot.remove.without.race"));
    }

    @Test
    @DisplayName("Fail when the number of invested points in characteristic is 0")
    void failWhenNumberOfInvestedPointsOnCharacteristicIsZero() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getHighHuman()));

        final var result = new DefineCharacteristic(forLoadingSnapshot, forStoringSnapshot)
                .byRemovingOnePoint()
                .toCharacteristicNamed(PrimaryCharacteristicName.COURAGE)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.RuleViolation("characteristic.points.floored", "COURAGE"));
    }

    @Test
    @DisplayName("Succeed when the number of invested points in characteristic is higher than 0")
    void succeedWhenNumberOfInvestedPointsInCharacteristicIsHigherThanZero() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(
                SnapshotFixture.getWithRaceAndInvestedPointIn(
                        RaceName.HUMAN,
                        Map.of(PrimaryCharacteristicName.COURAGE, 1)
                )
        ));

        final var snapshot = assertSuccess(new DefineCharacteristic(forLoadingSnapshot, forStoringSnapshot)
                .byRemovingOnePoint()
                .toCharacteristicNamed(PrimaryCharacteristicName.COURAGE)
                .toCharacterNamed(DefaultCharacterData.NAME));

        final var courageValue = snapshot.investedPoints().get(PrimaryCharacteristicName.COURAGE);

        assertThat(courageValue)
                .as("Courage should go from %d to %d", 1, 0)
                .isEqualTo(0);
    }

    @ParameterizedTest(name = "{index} > \"{0}\" is unknown to the storage")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "Borgrim"})
    @DisplayName("Fail with NotFound when the storage has no snapshot for the requested name")
    void failWhenCharacterIsUnknownToStorage(final String characterName) {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.none());

        final var result = new DefineCharacteristic(forLoadingSnapshot, forStoringSnapshot)
                .byRemovingOnePoint()
                .toCharacteristicNamed(PrimaryCharacteristicName.COURAGE)
                .toCharacterNamed(characterName);

        assertFailureCause(result, new SupraCause.NotFound("character", characterName));
    }
}
