package be.charleshornick.supra.chargen.retrieve.snapshot;

import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.chargen.state.snapshot.Snapshot;
import org.pragmatica.lang.Result;
import org.pragmatica.lang.Verify;

import java.util.List;

public final class GetAllSnapshots {

    private final ForGettingSnapshot forGettingSnapshot;

    public GetAllSnapshots(final ForGettingSnapshot forGettingSnapshot) {
        this.forGettingSnapshot = forGettingSnapshot;
    }

    public Result<List<Snapshot>> forCharacterNamed(final String name) {
        return this.forGettingSnapshot
                .allOrdered(name)
                .flatMap(snapshots -> Verify.ensure(snapshots, all -> !all.isEmpty(), new SupraCause.NotFound("character", name)));
    }
}
