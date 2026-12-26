package be.charleshornick.supra.chargen.retrieve.snapshot;

import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.chargen.state.snapshot.Snapshot;
import org.pragmatica.lang.Result;

public final class GetLatestSnapshot {

    private final ForGettingSnapshot forGettingSnapshot;

    public GetLatestSnapshot(final ForGettingSnapshot forGettingSnapshot) {
        this.forGettingSnapshot = forGettingSnapshot;
    }

    public Result<Snapshot> forCharacterNamed(final String name) {
        return this.forGettingSnapshot
                .theLatest(name)
                .flatMap(opt -> opt.toResult(new SupraCause.NotFound("character", name)));
    }
}
