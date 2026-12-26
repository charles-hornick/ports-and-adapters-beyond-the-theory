package be.charleshornick.supra;

import be.charleshornick.supra.chargen.ForStoringSnapshot;
import be.charleshornick.supra.chargen.define.race.DefineRace;
import be.charleshornick.supra.chargen.define.race.ForLoadingRace;
import be.charleshornick.supra.chargen.define.ForLoadingSnapshot;
import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.fixture.DefaultCharacterData;
import be.charleshornick.supra.fixture.RaceFixture;
import be.charleshornick.supra.fixture.SnapshotFixture;
import be.charleshornick.supra.chargen.state.snapshot.Action;
import be.charleshornick.supra.chargen.state.SnapshotBuilder;
import be.charleshornick.supra.chargen.profession.ProfessionName;
import be.charleshornick.supra.chargen.race.RaceName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.pragmatica.lang.Option;
import org.pragmatica.lang.Result;

import java.util.stream.Stream;

import static be.charleshornick.supra.assertion.ResultAssertion.*;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

/**
 * Defining a race should
 * <ul>
 *     <li>failed when the character does not exist -> SupraCause.NotFound</li>
 *     <li>failed when the race does not exist -> SupraCause.InvalidInput</li>
 *     <li>failed when saving the snapshot fails -> SupraCause.Technical</li>
 * </ul>
 * <ul>
 *     <li>keep the character snapshot unchanged when the same race is already set</li>
 *     <li>succeeded when no profession is already defined</li>
 *     <li>succeeded replacing the race by another one</li>
 *     <li>succeeded setting race as undefined when given race is undefined</li>
 *     <li>keep profession when prerequisites are fulfilled</li>
 *     <li>remove profession when prerequisites are not fulfilled (race)</li>
 *     <li>remove profession when prerequisites are not fulfilled (characteristics)</li>
 *     <li>consume the correct amount of creation points</li>
 * </ul>
 */
@DisplayName("Defining a race should")
class TestThatDefiningRaceShould {

    private final ForStoringSnapshot forStoringSnapshot = Result::success;
    private final ForLoadingRace forLoadingRace = name -> Option.option(RaceFixture.get(name));

    @Test
    @DisplayName("Succeed when no profession is defined")
    void succeedWhenNoProfessionIsDefined() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getDefaultOne()));

        final var result = new DefineRace(forLoadingSnapshot, this.forStoringSnapshot, this.forLoadingRace)
                .named(RaceName.ELF)
                .toCharacterNamed(DefaultCharacterData.NAME);

        final var snapshot = assertSuccess(result);

        assertThat(snapshot).isEqualTo(SnapshotFixture.getWithRace(RaceName.ELF));
    }

    @Test
    @DisplayName("Keep the already defined profession when race is not forbidden")
    void keepAlreadyDefinedProfessionWhenRaceIsNotForbidden() {
        final var baseSnapshot = SnapshotFixture.getWithProfession(ProfessionName.ADVENTURER);
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(baseSnapshot));

        final var result = new DefineRace(forLoadingSnapshot, this.forStoringSnapshot, this.forLoadingRace)
                .named(RaceName.ELF)
                .toCharacterNamed(DefaultCharacterData.NAME);

        final var snapshot = assertSuccess(result);

        final var expected = SnapshotBuilder
                .basedOnPreviousSnapshot(baseSnapshot)
                .updateRaceWith(RaceFixture.elf())
                .getForAction(Action.DEFINE_RACE);

        assertThat(snapshot).isEqualTo(expected);
    }

    @Test
    @DisplayName("Reset the already defined profession when race is forbidden")
    void resetAlreadyDefinedProfessionWhenRaceIsForbidden() {
        final var baseSnapshot = SnapshotFixture.getWithProfession(ProfessionName.ELF_ADVENTURER);
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(baseSnapshot));

        final var result = new DefineRace(forLoadingSnapshot, this.forStoringSnapshot, this.forLoadingRace)
                .named(RaceName.DWARF)
                .toCharacterNamed(DefaultCharacterData.NAME);

        final var snapshot = assertSuccess(result);

        final var expected = SnapshotBuilder
                .basedOnPreviousSnapshot(SnapshotFixture.getWithProfession(ProfessionName.UNDEFINED))
                .updateRaceWith(RaceFixture.dwarf())
                .getForAction(Action.DEFINE_RACE);

        assertThat(snapshot).isEqualTo(expected);
    }

    @Test
    @DisplayName("Successfully change from one race to another")
    void successfullyChangeFromOneRaceToAnother() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getWithRace(RaceName.DWARF)));

        final var result = new DefineRace(forLoadingSnapshot, this.forStoringSnapshot, this.forLoadingRace)
                .named(RaceName.ELF)
                .toCharacterNamed(DefaultCharacterData.NAME);

        final var snapshot = assertSuccess(result);

        final var expected = SnapshotBuilder
                .basedOnPreviousSnapshot(SnapshotFixture.getWithRace(RaceName.DWARF))
                .updateRaceWith(RaceFixture.elf())
                .getForAction(Action.DEFINE_RACE);

        assertThat(snapshot).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{index} > Defining {0} should leave {1} creation points")
    @MethodSource("racesAndExpectedCreationPointsLeft")
    @DisplayName("Consume the right amount of creation points")
    void consumeTheRightAmountOfCreationPoints(final RaceName raceName, final int creationPointsLeft) {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getDefaultOne()));

        final var result = new DefineRace(forLoadingSnapshot, this.forStoringSnapshot, this.forLoadingRace)
                .named(raceName)
                .toCharacterNamed(DefaultCharacterData.NAME);

        final var snapshot = assertSuccess(result);

        assertThat(snapshot.name()).isEqualTo(DefaultCharacterData.NAME);
        assertThat(snapshot.race().name()).isEqualTo(raceName);
        assertThat(snapshot.pointsLeft()).isEqualTo(creationPointsLeft);
        assertThat(snapshot.version()).isEqualTo(2);
        assertThat(snapshot.action()).isEqualTo(Action.DEFINE_RACE);
    }

    private static Stream<Arguments> racesAndExpectedCreationPointsLeft() {
        return Stream.of(
                Arguments.of(RaceName.DWARF, 8),
                Arguments.of(RaceName.HUMAN, 12),
                Arguments.of(RaceName.HALF_ELF, 10),
                Arguments.of(RaceName.HIGH_ELF, 4)
        );
    }

    @Test
    @DisplayName("Set race as undefined when given race is undefined")
    void setRaceAsUndefinedWhenGivenRaceIsUndefined() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getWithRace(RaceName.DWARF)));

        final var result = new DefineRace(forLoadingSnapshot, this.forStoringSnapshot, this.forLoadingRace)
                .named(RaceName.UNDEFINED)
                .toCharacterNamed(DefaultCharacterData.NAME);

        final var snapshot = assertSuccess(result);

        assertThat(snapshot).isEqualTo(SnapshotFixture.getOneWithRaceReinitialized());
    }

    @Test
    @DisplayName("Fail when race is unknown to compendium")
    void failWhenRaceIsUnknownToCompendium() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getDefaultOne()));
        final ForLoadingRace forLoadingRace = _ -> Option.empty();

        final var result = new DefineRace(forLoadingSnapshot, this.forStoringSnapshot, forLoadingRace)
                .named(RaceName.HIGH_DWARF)
                .toCharacterNamed(DefaultCharacterData.NAME);

        final var cause = assertFailureOfType(result, SupraCause.InvalidInput.class);

        assertThat(cause.field()).isEqualTo("race");
        assertThat(cause.constraint()).isEqualTo("does.not.exist");
    }

    @ParameterizedTest(name = "{index} > \"{0}\" is unknown to the storage")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "Borgrim"})
    @DisplayName("Fail with NotFound when the storage has no snapshot for the requested name")
    void failWhenCharacterIsUnknownToStorage(final String characterName) {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.none());

        final var result = new DefineRace(forLoadingSnapshot, this.forStoringSnapshot, this.forLoadingRace)
                .named(RaceName.ELF)
                .toCharacterNamed(characterName);

        final var cause = assertFailureOfType(result, SupraCause.NotFound.class);

        assertThat(cause.id()).isEqualTo(characterName);
    }
}
