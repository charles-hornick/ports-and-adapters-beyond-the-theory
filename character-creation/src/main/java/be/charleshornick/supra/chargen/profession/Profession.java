package be.charleshornick.supra.chargen.profession;

import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.chargen.state.CreationPointConsumer;
import be.charleshornick.supra.chargen.race.Race;
import org.pragmatica.lang.Result;

import java.util.List;

public record Profession(ProfessionName name,
                         ProfessionType type,
                         String description,
                         int costInCreationPoint,
                         Prerequisite prerequisite,
                         List<ProfessionName> previousProfession,
                         List<ProfessionName> archetypes) implements CreationPointConsumer {

    public static Profession undefined() {
        return new Profession(ProfessionName.UNDEFINED, ProfessionType.UNDEFINED, "", 0, Prerequisite.emptyPrerequisite(), List.of(), List.of());
    }

    public boolean isAllowedFor(final Race race) {
        return this.prerequisite.isRaceAllowed(race);
    }

    public boolean isUndefined() {
        return this.name.isTechnical();
    }

    /** The characteristics to reach are not checked here: the character may reach them later, or have a talent that waives them. */
    public Result<Profession> validateForCreation() {
        return this.type.isEvolutionType()
                ? Result.failure(new SupraCause.RuleViolation("profession.evolution.not.allowed.at.creation", this.name.toString()))
                : Result.success(this);
    }

    @Override
    public int getCostInCreationPoint() {
        return this.costInCreationPoint;
    }
}
