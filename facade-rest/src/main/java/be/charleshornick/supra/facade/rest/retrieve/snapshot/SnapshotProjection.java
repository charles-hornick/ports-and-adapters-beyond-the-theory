package be.charleshornick.supra.facade.rest.retrieve.snapshot;

import be.charleshornick.supra.chargen.characteristic.PrimaryCharacteristicName;
import be.charleshornick.supra.chargen.state.snapshot.Snapshot;

import java.util.Map;

record SnapshotProjection(int version,
                          String name,
                          String race,
                          String profession,
                          Map<PrimaryCharacteristicName, Integer> investedPoints,
                          int pointsUsed,
                          int pointsMax,
                          int pointsLeft) {

    static SnapshotProjection from(final Snapshot snapshot) {
        return new SnapshotProjection(
                snapshot.version(),
                snapshot.name(),
                snapshot.race().name().name(),
                snapshot.profession().name().name(),
                snapshot.investedPoints(),
                snapshot.pointsUsed(),
                snapshot.pointsMax(),
                snapshot.pointsLeft()
        );
    }
}
