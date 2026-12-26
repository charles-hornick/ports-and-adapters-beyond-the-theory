package be.charleshornick.supra;

import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.chargen.retrieve.snapshot.ForGettingSnapshot;
import be.charleshornick.supra.chargen.retrieve.snapshot.GetAllSnapshots;
import be.charleshornick.supra.chargen.retrieve.snapshot.GetLatestSnapshot;
import be.charleshornick.supra.chargen.state.snapshot.Snapshot;
import be.charleshornick.supra.fixture.DefaultCharacterData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.pragmatica.lang.Option;
import org.pragmatica.lang.Result;

import java.util.List;

import static be.charleshornick.supra.assertion.ResultAssertion.assertFailureCause;

/**
 * Reading snapshots should
 * <ul>
 *     <li>failed when the character does not exist -> SupraCause.NotFound</li>
 * </ul>
 */
@DisplayName("Reading snapshots should")
class TestThatReadingSnapshotsShould {

    private static final ForGettingSnapshot NO_CHARACTER = new ForGettingSnapshot() {
        @Override
        public Result<Option<Snapshot>> theLatest(final String name) {
            return Result.success(Option.none());
        }

        @Override
        public Result<List<Snapshot>> allOrdered(final String name) {
            return Result.success(List.of());
        }
    };

    @Test
    @DisplayName("Fail to give the latest one when the character does not exist")
    void failToGiveTheLatestOneWhenTheCharacterDoesNotExist() {
        final var result = new GetLatestSnapshot(NO_CHARACTER).forCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.NotFound("character", DefaultCharacterData.NAME));
    }

    @Test
    @DisplayName("Fail to give all of them when the character does not exist")
    void failToGiveAllOfThemWhenTheCharacterDoesNotExist() {
        final var result = new GetAllSnapshots(NO_CHARACTER).forCharacterNamed(DefaultCharacterData.NAME);

        assertFailureCause(result, new SupraCause.NotFound("character", DefaultCharacterData.NAME));
    }
}
