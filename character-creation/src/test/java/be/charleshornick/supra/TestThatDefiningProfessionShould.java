package be.charleshornick.supra;

import be.charleshornick.supra.chargen.ForStoringSnapshot;
import be.charleshornick.supra.chargen.define.profession.DefineProfession;
import be.charleshornick.supra.chargen.define.profession.ForLoadingProfession;
import be.charleshornick.supra.chargen.define.ForLoadingSnapshot;
import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.fixture.DefaultCharacterData;
import be.charleshornick.supra.fixture.ProfessionFixture;
import be.charleshornick.supra.fixture.SnapshotFixture;
import be.charleshornick.supra.chargen.characteristic.PrimaryCharacteristicName;
import be.charleshornick.supra.chargen.profession.ProfessionName;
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

@DisplayName("Defining a profession should")
class TestThatDefiningProfessionShould {

    private static final Map<PrimaryCharacteristicName, Integer> WARRIOR_POINTS = Map.of(
            PrimaryCharacteristicName.COURAGE, 5,
            PrimaryCharacteristicName.WILLPOWER, 2,
            PrimaryCharacteristicName.CHARISMA, 2,
            PrimaryCharacteristicName.CONSTITUTION, 5,
            PrimaryCharacteristicName.STRENGTH, 5
    );

    /** Nothing can be stored: a success proves that nothing had to be. */
    private static final ForStoringSnapshot UNAVAILABLE_STORAGE = _ -> Result.failure(new SupraCause.Technical("character.store.failed", null));

    private final ForStoringSnapshot forStoringSnapshot = Result::success;
    private final ForLoadingProfession forLoadingProfession = name -> Option.option(ProfessionFixture.get(name));

    @Test
    @DisplayName("Accept a negative balance of creation points, to be settled before the end of the creation")
    void acceptANegativeBalanceOfCreationPoints() {
        // High human (8) + warrior (6) = 14, for 12 at the start. Flaws and equipment give points back later.
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(
                SnapshotFixture.getWithRaceAndInvestedPointIn(RaceName.HIGH_HUMAN, WARRIOR_POINTS)
        ));

        final var snapshot = assertSuccess(new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.WARRIOR)
                .toCharacterNamed(DefaultCharacterData.NAME));

        assertThat(snapshot.profession()).isEqualTo(ProfessionFixture.get(ProfessionName.WARRIOR));
        assertThat(snapshot.pointsUsed()).isEqualTo(14);
        assertThat(snapshot.pointsMax()).isEqualTo(12);
        assertThat(snapshot.pointsLeft()).isEqualTo(-2);
    }

    @Test
    @DisplayName("Fail when the profession is an evolution type")
    void failWhenTheProfessionIsAnEvolutionType() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getHighHuman()));

        final var result = new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.KNIGHT)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.RuleViolation("profession.evolution.not.allowed.at.creation", "KNIGHT"));
    }

    @Test
    @DisplayName("Remove the race and its invested points when the profession is forbidden to it")
    void removeTheRaceWhenTheProfessionIsForbiddenToIt() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(
                SnapshotFixture.getWithRaceAndInvestedPointIn(RaceName.ELF, Map.of(PrimaryCharacteristicName.COURAGE, 4))
        ));

        final var snapshot = assertSuccess(new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.WARRIOR)
                .toCharacterNamed(DefaultCharacterData.NAME));

        assertThat(snapshot.profession()).isEqualTo(ProfessionFixture.get(ProfessionName.WARRIOR));
        assertThat(snapshot.race().name()).isEqualTo(RaceName.UNDEFINED);
        assertThat(snapshot.investedPoints()).isEmpty();
        assertThat(snapshot.pointsLeft()).isEqualTo(6);
    }

    @Test
    @DisplayName("Accept a profession with characteristics to reach when no race is defined")
    void acceptAProfessionWithPrerequisitesWhenNoRaceIsDefined() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getDefaultOne()));

        final var snapshot = assertSuccess(new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.WARRIOR)
                .toCharacterNamed(DefaultCharacterData.NAME));

        assertThat(snapshot.profession()).isEqualTo(ProfessionFixture.get(ProfessionName.WARRIOR));
    }

    @Test
    @DisplayName("Change nothing when the character already has this profession")
    void changeNothingWhenTheCharacterAlreadyHasThisProfession() {
        final var current = SnapshotFixture.getHumanWarrior();

        final var result = new DefineProfession(_ -> Result.success(Option.some(current)), UNAVAILABLE_STORAGE, forLoadingProfession)
                .named(ProfessionName.WARRIOR)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertThat(assertSuccess(result)).isEqualTo(current);
    }

    @Test
    @DisplayName("Fail when the snapshot cannot be stored")
    void failWhenTheSnapshotCannotBeStored() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getDefaultOne()));

        final var result = new DefineProfession(forLoadingSnapshot, UNAVAILABLE_STORAGE, forLoadingProfession)
                .named(ProfessionName.WARRIOR)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertThat(assertTechnicalFailure(result).code()).isEqualTo("character.store.failed");
    }

    @Test
    @DisplayName("Fail when profession is unknown to compendium")
    void failWhenProfessionIsUnknownToCompendium() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getDefaultOne()));

        final var result = new DefineProfession(forLoadingSnapshot, forStoringSnapshot, _ -> Option.empty())
                .named(ProfessionName.ADVENTURER)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.InvalidInput("profession", "does.not.exist"));
    }

    @Test
    @DisplayName("Succeed when all prerequisites are fulfilled")
    void succeedWhenAllPrerequisitesAreFulfilled() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(
                SnapshotFixture.getWithRaceAndInvestedPointIn(
                        RaceName.HUMAN,
                        Map.of(
                                PrimaryCharacteristicName.COURAGE, 5,
                                PrimaryCharacteristicName.WILLPOWER, 2,
                                PrimaryCharacteristicName.CHARISMA, 2,
                                PrimaryCharacteristicName.CONSTITUTION, 5,
                                PrimaryCharacteristicName.STRENGTH, 5
                        )
                )
        ));

        final var expected = SnapshotFixture.getHumanWarrior();

        final var snapshot = assertSuccess(new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.WARRIOR)
                .toCharacterNamed(DefaultCharacterData.NAME));

        assertThat(snapshot).isEqualTo(expected);
    }

    @Test
    @DisplayName("Fail when the requested profession is UNDEFINED")
    void failWhenRequestedProfessionIsUndefined() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getHumanWarrior()));

        final var result = new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.UNDEFINED)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.InvalidInput("profession", "cannot.be.undefined"));
    }

    @ParameterizedTest(name = "{index} > \"{0}\" is unknown to the storage")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "Borgrim"})
    @DisplayName("Fail with NotFound when the storage has no snapshot for the requested name")
    void failWhenCharacterIsUnknownToStorage(final String characterName) {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.none());

        final var result = new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.ADVENTURER)
                .toCharacterNamed(characterName);

        assertFailureCause(result, new SupraCause.NotFound("character", characterName));
    }

    @Test
    @DisplayName("Succeed when no race is defined and profession has no prerequisite")
    void succeedWhenNoRaceIsDefinedAndProfessionHasNoPrerequisite() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getDefaultOne()));

        final var snapshot = assertSuccess(new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.ADVENTURER)
                .toCharacterNamed(DefaultCharacterData.NAME));

        assertThat(snapshot.profession()).isEqualTo(ProfessionFixture.adventurer());
    }

    @Test
    @DisplayName("Accept a profession whose characteristics are not reached yet, and keep the race")
    void acceptAProfessionWhoseCharacteristicsAreNotReachedYet() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getWithRace(RaceName.HUMAN)));

        final var snapshot = assertSuccess(new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.WARRIOR)
                .toCharacterNamed(DefaultCharacterData.NAME));

        assertThat(snapshot.profession()).isEqualTo(ProfessionFixture.get(ProfessionName.WARRIOR));
        assertThat(snapshot.race().name()).isEqualTo(RaceName.HUMAN);
    }

    @Test
    @DisplayName("succeed when there is no more creation point available")
    void succeedWhenThereIsNoMoreCreationPointAvailable() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.gnomeKraenWarrior()));

        final var snapshot = assertSuccess(new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.COMBAT_MERCENARY)
                .toCharacterNamed(DefaultCharacterData.NAME));

        assertThat(snapshot.profession()).isEqualTo(ProfessionFixture.combatMercenary());
    }
}
