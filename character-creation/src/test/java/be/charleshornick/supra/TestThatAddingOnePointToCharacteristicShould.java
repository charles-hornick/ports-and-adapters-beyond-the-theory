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

@DisplayName("Adding a point to primary characteristic should")
class TestThatAddingOnePointToCharacteristicShould {

    private final ForStoringSnapshot forStoringSnapshot = Result::success;

    @Test
    @DisplayName("Fail when no race is defined")
    void failWhenNoRaceIsDefined() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getDefaultOne()));

        final var result = new DefineCharacteristic(forLoadingSnapshot, forStoringSnapshot)
                .byAddingOnePoint()
                .toCharacteristicNamed(PrimaryCharacteristicName.COURAGE)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.RuleViolation("race.mandatory", "cannot.add.without.race"));
    }

    @Test
    @DisplayName("Succeed when no maximum is exceeded (non high race)")
    void succeedWhenNoMaximumIsExceeded() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(
                SnapshotFixture.getWithRaceAndInvestedPointIn(
                        RaceName.HUMAN,
                        Map.of(
                                PrimaryCharacteristicName.COURAGE, 4,
                                PrimaryCharacteristicName.WILLPOWER, 2,
                                PrimaryCharacteristicName.CHARISMA, 2
                        )
                )
        ));

        final var snapshot = assertSuccess(new DefineCharacteristic(forLoadingSnapshot, forStoringSnapshot)
                .byAddingOnePoint()
                .toCharacteristicNamed(PrimaryCharacteristicName.COURAGE)
                .toCharacterNamed(DefaultCharacterData.NAME));

        final var courageValue = snapshot.investedPoints().get(PrimaryCharacteristicName.COURAGE);

        assertThat(courageValue)
                .as("Courage should go from %d to %d", 4, 5)
                .isEqualTo(5);
    }

    @Test
    @DisplayName("Succeed when no maximum is exceeded (high race)")
    void succeedWhenNoMaximumIsExceededWithHighRace() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(
                SnapshotFixture.getWithRaceAndInvestedPointIn(
                        RaceName.HIGH_HUMAN,
                        Map.of(
                                PrimaryCharacteristicName.PERCEPTION, 6,
                                PrimaryCharacteristicName.DEXTERITY, 2,
                                PrimaryCharacteristicName.STRENGTH, 2
                        )
                )
        ));

        final var snapshot = assertSuccess(new DefineCharacteristic(forLoadingSnapshot, forStoringSnapshot)
                .byAddingOnePoint()
                .toCharacteristicNamed(PrimaryCharacteristicName.PERCEPTION)
                .toCharacterNamed(DefaultCharacterData.NAME));

        final var courageValue = snapshot.investedPoints().get(PrimaryCharacteristicName.PERCEPTION);

        assertThat(courageValue)
                .as("Courage should go from %d to %d", 6, 7)
                .isEqualTo(7);
    }

    @Test
    @DisplayName("Fail when max of 5 points is exceeded for specific characteristic (non high race)")
    void failWhenMaxOf5PointsIsReachedForSpecificCharacteristicWithNonHighRace() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(
                SnapshotFixture.getWithRaceAndInvestedPointIn(
                        RaceName.HUMAN,
                        Map.of(PrimaryCharacteristicName.COURAGE, 5)
                )
        ));

        final var result = new DefineCharacteristic(forLoadingSnapshot, forStoringSnapshot)
                .byAddingOnePoint()
                .toCharacteristicNamed(PrimaryCharacteristicName.COURAGE)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.RuleViolation("characteristic.points.maxed", "COURAGE"));
    }

    @Test
    @DisplayName("Fail when max of 9 points is exceeded for specific group of characteristics (non high race)")
    void failWhenMaxOf9PointsIsReachedForSpecificGroupOfCharacteristics() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(
                SnapshotFixture.getWithRaceAndInvestedPointIn(
                        RaceName.HUMAN,
                        Map.of(
                                PrimaryCharacteristicName.COURAGE, 5,
                                PrimaryCharacteristicName.WILLPOWER, 2,
                                PrimaryCharacteristicName.CHARISMA, 2
                        )
                )
        ));

        final var result = new DefineCharacteristic(forLoadingSnapshot, forStoringSnapshot)
                .byAddingOnePoint()
                .toCharacteristicNamed(PrimaryCharacteristicName.CHARISMA)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.RuleViolation("characteristic.points.maxed", "CHARISMA"));
    }

    @Test
    @DisplayName("Fail when max of 7 points is exceed for specific characteristic (high race)")
    void failWhenMaxOf7PointsIsReachedForSpecificCharacteristicWithHighRace() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(
                SnapshotFixture.getWithRaceAndInvestedPointIn(
                        RaceName.HIGH_HUMAN,
                        Map.of(PrimaryCharacteristicName.COURAGE, 7)
                )
        ));

        final var result = new DefineCharacteristic(forLoadingSnapshot, forStoringSnapshot)
                .byAddingOnePoint()
                .toCharacteristicNamed(PrimaryCharacteristicName.COURAGE)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.RuleViolation("characteristic.points.maxed", "COURAGE"));
    }

    @Test
    @DisplayName("Fail when max of 12 points is exceed for specific group of characteristics (high race)")
    void failWhenMaxOf12PointsIsReachedForSpecificGroupOfCharacteristicsWithHighRace() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(
                SnapshotFixture.getWithRaceAndInvestedPointIn(
                        RaceName.HIGH_HUMAN,
                        Map.of(
                                PrimaryCharacteristicName.COURAGE, 7,
                                PrimaryCharacteristicName.WILLPOWER, 3,
                                PrimaryCharacteristicName.CHARISMA, 2
                        )
                )
        ));

        final var result = new DefineCharacteristic(forLoadingSnapshot, forStoringSnapshot)
                .byAddingOnePoint()
                .toCharacteristicNamed(PrimaryCharacteristicName.CHARISMA)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.RuleViolation("characteristic.points.maxed", "CHARISMA"));
    }

    @Test
    @DisplayName("Fail when max of 27 points is exceeded for all characteristics (non-high race)")
    void failWhenMaxOf27PointsIsReachedForAllCharacteristicsWithNonHighRace() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(
                SnapshotFixture.getWithRaceAndInvestedPointIn(
                        RaceName.HUMAN,
                        Map.of(
                                PrimaryCharacteristicName.COURAGE, 5,
                                PrimaryCharacteristicName.WILLPOWER, 2,
                                PrimaryCharacteristicName.CHARISMA, 2,
                                PrimaryCharacteristicName.BEAUTY, 2,
                                PrimaryCharacteristicName.CONSTITUTION, 4,
                                PrimaryCharacteristicName.INTELLIGENCE, 2,
                                PrimaryCharacteristicName.PERCEPTION, 2,
                                PrimaryCharacteristicName.DEXTERITY, 4,
                                PrimaryCharacteristicName.STRENGTH, 4
                        )
                )
        ));

        final var result = new DefineCharacteristic(forLoadingSnapshot, forStoringSnapshot)
                .byAddingOnePoint()
                .toCharacteristicNamed(PrimaryCharacteristicName.BEAUTY)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.RuleViolation("characteristic.points.maxed", "BEAUTY"));
    }

    @Test
    @DisplayName("Fail when max of 30 points is exceed for all characteristics (high race)")
    void failWhenMaxOf30PointsIsReachedForAllCharacteristicsWithHighRace() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(
                SnapshotFixture.getWithRaceAndInvestedPointIn(
                        RaceName.HIGH_HUMAN,
                        Map.of(
                                PrimaryCharacteristicName.COURAGE, 7,
                                PrimaryCharacteristicName.WILLPOWER, 2,
                                PrimaryCharacteristicName.CHARISMA, 2,
                                PrimaryCharacteristicName.BEAUTY, 2,
                                PrimaryCharacteristicName.CONSTITUTION, 5,
                                PrimaryCharacteristicName.INTELLIGENCE, 2,
                                PrimaryCharacteristicName.PERCEPTION, 2,
                                PrimaryCharacteristicName.DEXTERITY, 2,
                                PrimaryCharacteristicName.STRENGTH, 6
                        )
                )
        ));

        final var result = new DefineCharacteristic(forLoadingSnapshot, forStoringSnapshot)
                .byAddingOnePoint()
                .toCharacteristicNamed(PrimaryCharacteristicName.BEAUTY)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.RuleViolation("characteristic.points.maxed", "BEAUTY"));
    }

    @ParameterizedTest(name = "{index} > \"{0}\" is unknown to the storage")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "Borgrim"})
    @DisplayName("Fail with NotFound when the storage has no snapshot for the requested name")
    void failWhenCharacterIsUnknownToStorage(final String characterName) {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.none());

        final var result = new DefineCharacteristic(forLoadingSnapshot, forStoringSnapshot)
                .byAddingOnePoint()
                .toCharacteristicNamed(PrimaryCharacteristicName.COURAGE)
                .toCharacterNamed(characterName);

        assertFailureCause(result, new SupraCause.NotFound("character", characterName));
    }
}
