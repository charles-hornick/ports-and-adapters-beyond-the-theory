package be.charleshornick.supra.chargen.define.race;

import be.charleshornick.supra.chargen.define.ToCharacter;
import be.charleshornick.supra.chargen.define.ForLoadingSnapshot;
import be.charleshornick.supra.chargen.ForStoringSnapshot;
import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.chargen.state.snapshot.Snapshot;
import be.charleshornick.supra.chargen.race.Race;
import be.charleshornick.supra.chargen.race.RaceName;
import org.pragmatica.lang.Option;
import org.pragmatica.lang.Result;
import org.pragmatica.lang.Tuple;

final class DefineRaceStep implements ToCharacter {

    private final ForLoadingSnapshot forLoadingSnapshot;
    private final ForStoringSnapshot forStoringSnapshot;
    private final ForLoadingRace forLoadingRace;
    private final RaceName race;

    DefineRaceStep(final ForLoadingSnapshot forLoadingSnapshot,
                   final ForStoringSnapshot forStoringSnapshot,
                   final ForLoadingRace forLoadingRace,
                   final RaceName race) {
        this.forLoadingSnapshot = forLoadingSnapshot;
        this.forStoringSnapshot = forStoringSnapshot;
        this.forLoadingRace = forLoadingRace;
        this.race = race;
    }

    @Override
    public Result<Snapshot> toCharacterNamed(final String name) {
        final var character = this.getSnapshot(name);
        final var race = this.getRace(this.race);

        return Result.all(character, race)
                .id()
                .flatMap(this::applyRace);
    }

    private Result<Snapshot> getSnapshot(final String characterName) {
        return this.forLoadingSnapshot
                .getLastSnapshot(characterName)
                .flatMap(opt -> opt.toResult(new SupraCause.NotFound("character", characterName)));
    }

    private Result<Race> getRace(final RaceName raceName) {
        if (raceName == RaceName.UNDEFINED) {
            return Result.failure(new SupraCause.InvalidInput("race", "cannot.be.undefined"));
        }

        return Option.some(raceName)
                .flatMap(this.forLoadingRace::getRaceDetails)
                .toResult(new SupraCause.InvalidInput("race", "does.not.exist"));
    }

    /** Defining the same race again changes nothing, so there is nothing to store. */
    private Result<Snapshot> applyRace(final Tuple.Tuple2<Snapshot, Race> data) {
        final var snapshot = data.first();
        final var race = data.last();

        if (snapshot.race().name() == race.name()) {
            return Result.success(snapshot);
        }

        return Character.load(snapshot)
                .defineRace(race)
                .map(Character::doSnapshot)
                .flatMap(this.forStoringSnapshot::store);
    }
}
