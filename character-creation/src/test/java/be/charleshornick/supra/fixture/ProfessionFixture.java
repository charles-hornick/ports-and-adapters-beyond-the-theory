package be.charleshornick.supra.fixture;

import be.charleshornick.supra.chargen.characteristic.PrimaryCharacteristicName;
import be.charleshornick.supra.chargen.profession.Prerequisite;
import be.charleshornick.supra.chargen.profession.Profession;
import be.charleshornick.supra.chargen.profession.ProfessionName;
import be.charleshornick.supra.chargen.profession.ProfessionType;
import be.charleshornick.supra.chargen.race.RaceName;

import java.util.List;
import java.util.Map;

public interface ProfessionFixture {

    static Profession get(final ProfessionName name) {
        if (name == null) {
            return null;
        }

        return switch (name) {
            case ADVENTURER -> adventurer();
            case ELF_ADVENTURER -> elfAdventurer();
            case WARRIOR -> warrior();
            case KNIGHT -> chevalier();
            case COMBAT_MERCENARY -> combatMercenary();
            case KRAEN_WARRIOR -> kraenWarrior();
            case UNDEFINED -> Profession.undefined();
            default -> throw new IllegalArgumentException("Unmanaged profession named: "+ name);
        };
    }

    static Profession kraenWarrior() {
        return new Profession(
                ProfessionName.KRAEN_WARRIOR,
                ProfessionType.MAJOR,
                "",
                6,
                Prerequisite.with(
                        Map.of(
                                PrimaryCharacteristicName.COURAGE, 12,
                                PrimaryCharacteristicName.CONSTITUTION, 12,
                                PrimaryCharacteristicName.STRENGTH, 14
                        ),
                        List.of(RaceName.ELF, RaceName.HIGH_ELF, RaceName.WOODEN_ELF, RaceName.HALF_ELF, RaceName.HUMAN, RaceName.HOBBIT, RaceName.HALF_ORK)
                ),
                null,
                List.of()
        );
    }

    static Profession combatMercenary() {
        return new Profession(
                ProfessionName.COMBAT_MERCENARY,
                ProfessionType.MAJOR,
                "",
                6,
                Prerequisite.with(
                        Map.of(
                                PrimaryCharacteristicName.COURAGE, 12,
                                PrimaryCharacteristicName.WILLPOWER, 10,
                                PrimaryCharacteristicName.CONSTITUTION, 12,
                                PrimaryCharacteristicName.STRENGTH, 13
                        ),
                        List.of(RaceName.ELF, RaceName.HIGH_ELF, RaceName.WOODEN_ELF)
                ),
                null,
                List.of()
        );
    }

    static Profession chevalier() {
        return new Profession(
                ProfessionName.KNIGHT,
                ProfessionType.MAJOR_EVOLUTION,
                "",
                0,
                Prerequisite.with(
                        Map.of(
                                PrimaryCharacteristicName.COURAGE, 14,
                                PrimaryCharacteristicName.WILLPOWER, 11,
                                PrimaryCharacteristicName.CHARISMA, 11,
                                PrimaryCharacteristicName.CONSTITUTION, 13,
                                PrimaryCharacteristicName.INTELLIGENCE, 11,
                                PrimaryCharacteristicName.DEXTERITY, 11,
                                PrimaryCharacteristicName.STRENGTH, 15
                        ),
                        List.of(RaceName.ELF, RaceName.HIGH_ELF, RaceName.WOODEN_ELF, RaceName.GNOME, RaceName.DWARF, RaceName.HIGH_DWARF, RaceName.HOBBIT)
                ),
                null,
                List.of()
        );
    }

    private static Profession warrior() {
        return new Profession(
                ProfessionName.WARRIOR,
                ProfessionType.MAJOR,
                "",
                6,
                Prerequisite.with(
                        Map.of(
                                PrimaryCharacteristicName.COURAGE, 13,
                                PrimaryCharacteristicName.WILLPOWER, 10,
                                PrimaryCharacteristicName.CHARISMA, 10,
                                PrimaryCharacteristicName.CONSTITUTION, 12,
                                PrimaryCharacteristicName.STRENGTH, 13
                        ),
                        List.of(RaceName.ELF, RaceName.HIGH_ELF, RaceName.WOODEN_ELF, RaceName.GNOME, RaceName.DWARF, RaceName.HIGH_DWARF, RaceName.HOBBIT)
                ),
                null,
                List.of()
        );
    }

    static Profession adventurer() {
        return new Profession(
                ProfessionName.ADVENTURER,
                ProfessionType.MINOR,
                "",
                0,
                Prerequisite.emptyPrerequisite(),
                null,
                List.of()
        );
    }

    private static Profession elfAdventurer() {
        return new Profession(
                ProfessionName.ELF_ADVENTURER,
                ProfessionType.MINOR,
                "",
                0,
                Prerequisite.with(
                        Map.of(),
                        List.of(RaceName.GNOME, RaceName.DWARF, RaceName.HALF_ELF, RaceName.HIGH_DWARF, RaceName.HUMAN, RaceName.HIGH_HUMAN, RaceName.WOODEN_ELF, RaceName.HOBBIT, RaceName.HALF_ORK)
                ),
                null,
                List.of()
        );
    }
}
