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
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.pragmatica.lang.Option;
import org.pragmatica.lang.Result;
import org.pragmatica.lang.utils.Causes;

import java.util.Map;

import static be.charleshornick.supra.assertion.ResultAssertion.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.fail;

@DisplayName("Defining a profession should")
class TestThatDefiningProfessionShould {

    private final ForStoringSnapshot forStoringSnapshot = Result::success;
    private final ForLoadingProfession forLoadingProfession = name -> Option.option(ProfessionFixture.get(name));

    @Test
    @DisplayName("Fail when not enough creation points are left")
    void failWhenNotEnoughCreationPointAreLeft() {
        // High human (8) + warrior (6) = 14, for 12 allowed.
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getHighHuman()));

        final var result = new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.WARRIOR)
                .toCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.RuleViolation("creation.points.exhausted", null));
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
    @DisplayName("Fail when race is forbidden")
    void failWhenRaceIsForbidden() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(
                SnapshotFixture.getWithRaceAndInvestedPointIn(
                        RaceName.DWARF,
                        Map.of(
                                PrimaryCharacteristicName.COURAGE, 4,
                                PrimaryCharacteristicName.WILLPOWER, 2,
                                PrimaryCharacteristicName.CHARISMA, 3,
                                PrimaryCharacteristicName.CONSTITUTION, 2,
                                PrimaryCharacteristicName.STRENGTH, 3
                        )
                )
        ));

        new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.WARRIOR)
                .toCharacterNamed(DefaultCharacterData.NAME)
                .onSuccess(_ -> fail("Should fail defining a Warrior profession to an elf (race forbidden)"));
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

        new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.WARRIOR)
                .toCharacterNamed(DefaultCharacterData.NAME)
                .onFailure(cause -> fail("Failed to define Warrior to a human: "+ cause.message()))
                .onSuccess(snapshot -> assertThat(snapshot)
                        .usingRecursiveComparison()
                        .withEqualsForFields(Object::equals, "name", "profession", "investedPoints", "creationPoints", "version", "action")
                        .isEqualTo(expected)
                );
    }

    @Test
    @DisplayName("Fail when no profession name is given")
    void failWhenNoProfessionNameIsGiven() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getDefaultOne()));

        new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(null)
                .toCharacterNamed(DefaultCharacterData.NAME)
                .onSuccess(_ -> fail("Test should fail when no profession name is given."))
                .onFailure(cause -> AssertionsForClassTypes.assertThat(cause).isEqualTo(Causes.composite(Result.failure(new SupraCause.InvalidInput("profession", "does.not.exist")))));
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

    @Test
    @DisplayName("Fail when no character name is given")
    void failWhenNoCharacterNameIsGiven() {
        final ForLoadingSnapshot forLoadingSnapshot = name -> Result.success(Option
                .option(name)
                .filter(n -> !n.isBlank())
                .map(_ -> SnapshotFixture.getDefaultOne()));

        new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.ADVENTURER)
                .toCharacterNamed(null)
                .onSuccess(_ -> fail("Test should fail when no character name is given."));

        new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.ADVENTURER)
                .toCharacterNamed("")
                .onSuccess(_ -> fail("Test should fail when empty character name is given."));
    }

    @Test
    @DisplayName("Succeed when no race is defined and profession has no prerequisite")
    void succeedWhenNoRaceIsDefinedAndProfessionHasNoPrerequisite() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.getDefaultOne()));

        new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.ADVENTURER)
                .toCharacterNamed(DefaultCharacterData.NAME)
                .onFailure(cause -> fail("Should succeed defining Adventurer without race: " + cause.message()));
    }

    @Test
    @DisplayName("Fail when characteristic prerequisites are not met")
    void failWhenCharacteristicPrerequisitesAreNotMet() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(
                SnapshotFixture.getWithRaceAndInvestedPointIn(
                        RaceName.HUMAN,
                        Map.of(
                                PrimaryCharacteristicName.COURAGE, 2,
                                PrimaryCharacteristicName.WILLPOWER, 1,
                                PrimaryCharacteristicName.CHARISMA, 1
                        )
                )
        ));

        new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.WARRIOR)
                .toCharacterNamed(DefaultCharacterData.NAME)
                .onSuccess(_ -> fail("Should fail defining Warrior — characteristic prerequisites not met"));
    }

    @Test
    @DisplayName("succeed when there is no more creation point available")
    void succeedWhenThereIsNoMoreCreationPointAvailable() {
        final ForLoadingSnapshot forLoadingSnapshot = _ -> Result.success(Option.some(SnapshotFixture.gnomeKraenWarrior()));

        new DefineProfession(forLoadingSnapshot, forStoringSnapshot, forLoadingProfession)
                .named(ProfessionName.COMBAT_MERCENARY)
                .toCharacterNamed(DefaultCharacterData.NAME)
                .fold(
                        cause -> { throw new AssertionError("Should succeed defining Warrior" + cause.message()); },
                        snapshot -> assertThat(snapshot.profession()).isEqualTo(ProfessionFixture.combatMercenary())
                );
    }
}
