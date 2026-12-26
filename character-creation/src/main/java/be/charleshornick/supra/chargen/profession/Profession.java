package be.charleshornick.supra.chargen.profession;

import be.charleshornick.supra.chargen.characteristic.PrimaryCharacteristicName;
import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.chargen.state.CreationPointConsumer;
import be.charleshornick.supra.chargen.race.Race;
import org.pragmatica.lang.Result;

import java.util.List;
import java.util.Map;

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

    public boolean isStillReachedBy(final Race race, final Map<PrimaryCharacteristicName, Integer> characteristics) {
        return this.prerequisite.arePrerequisiteFulfilled(race, characteristics);
    }

    public boolean isUndefined() {
        return this.name.isTechnical();
    }

    public Result<Profession> validatePrerequisite(final Race name, final Map<PrimaryCharacteristicName, Integer> characteristics) {
        if (this.type.isEvolutionType()) {
            return Result.failure(new SupraCause.RuleViolation("profession.evolution.not.allowed.at.creation", this.name.toString()));
        }
        if (!this.prerequisite.arePrerequisiteFulfilled(name, characteristics)) {
            return Result.failure(new SupraCause.RuleViolation("prerequisite.unfulfilled", "impossible.to.become." + this.name));
        }
        return Result.success(this);
    }

    @Override
    public int getCostInCreationPoint() {
        return this.costInCreationPoint;
    }
}
