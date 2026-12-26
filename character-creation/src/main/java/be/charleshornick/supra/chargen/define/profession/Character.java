package be.charleshornick.supra.chargen.define.profession;

import be.charleshornick.supra.chargen.state.Recorder;
import be.charleshornick.supra.chargen.state.snapshot.Action;
import be.charleshornick.supra.chargen.state.snapshot.Snapshot;
import be.charleshornick.supra.chargen.state.SnapshotBuilder;
import be.charleshornick.supra.chargen.state.InvestedPoint;
import be.charleshornick.supra.chargen.profession.Profession;
import be.charleshornick.supra.chargen.race.Race;
import org.pragmatica.lang.Result;

import java.util.Map;

class Character implements Recorder {

    private final Snapshot snapshot;
    private Race race;
    private Profession profession;
    private InvestedPoint investedPoint;

    private Character(final Snapshot snapshot) {
        this.snapshot = snapshot;
        this.race = snapshot.race();
        this.profession = snapshot.profession();
        this.investedPoint = InvestedPoint.with(snapshot.investedPoints(), this.race);
    }

    public static Character load(final Snapshot snapshot) {
        return new Character(snapshot);
    }

    /** The last choice wins: a profession forbidden to the race removes the race. */
    public Result<Character> defineProfession(final Profession profession) {
        if (!profession.isAllowedFor(this.race)) {
            this.removeRace();
        }

        return profession
                .validatePrerequisite(this.race, this.investedPoint.computeWithRace())
                .onSuccess(prof -> this.profession = prof)
                .map(_ -> this);
    }

    private void removeRace() {
        this.race = Race.undefined();
        this.investedPoint = InvestedPoint.with(Map.of(), this.race);
    }

    @Override
    public Snapshot doSnapshot() {
        return SnapshotBuilder
                .basedOnPreviousSnapshot(this.snapshot)
                .updateRaceWith(this.race)
                .updateProfessionWith(this.profession)
                .updateInvestedPointsWith(this.investedPoint)
                .getForAction(Action.DEFINE_PROFESSION);
    }
}
