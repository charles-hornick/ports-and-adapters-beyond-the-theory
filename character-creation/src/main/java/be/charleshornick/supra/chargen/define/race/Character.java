package be.charleshornick.supra.chargen.define.race;

import be.charleshornick.supra.chargen.state.InvestedPoint;
import be.charleshornick.supra.chargen.state.Recorder;
import be.charleshornick.supra.chargen.state.snapshot.Action;
import be.charleshornick.supra.chargen.state.snapshot.Snapshot;
import be.charleshornick.supra.chargen.state.SnapshotBuilder;
import be.charleshornick.supra.chargen.profession.Profession;
import be.charleshornick.supra.chargen.race.Race;
import org.pragmatica.lang.Result;

class Character implements Recorder {

    private final Snapshot snapshot;
    private Race race;
    private Profession profession;
    private InvestedPoint investedPoint;

    private Character(final Snapshot snapshot) {
        this.snapshot = snapshot;
        this.race = snapshot.race();
        this.profession = snapshot.profession();
        this.investedPoint = InvestedPoint.with(snapshot.investedPoints(), snapshot.race());
    }

    static Character load(final Snapshot snapshot) {
        return new Character(snapshot);
    }

    /** The last choice wins: a race that the profession forbids removes the profession. */
    Result<Character> defineRace(final Race race) {
        this.investedPoint = this.investedPoint.adaptedTo(race);

        if (!this.canKeepProfessionWith(race)) {
            this.profession = Profession.undefined();
        }

        this.race = race;

        return Result.success(this);
    }

    private boolean canKeepProfessionWith(final Race newRace) {
        final var chosenBeforeAnyRace = !this.race.isDefined();

        return this.profession.isAllowedFor(newRace)
                && (chosenBeforeAnyRace || this.profession.isReachedWith(this.investedPoint.computeWithRace()));
    }

    @Override
    public Snapshot doSnapshot() {
        return SnapshotBuilder
                .basedOnPreviousSnapshot(this.snapshot)
                .updateRaceWith(this.race)
                .updateProfessionWith(this.profession)
                .updateInvestedPointsWith(this.investedPoint)
                .getForAction(Action.DEFINE_RACE);
    }
}
