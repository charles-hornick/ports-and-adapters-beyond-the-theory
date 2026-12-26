package be.charleshornick.supra.facade.rest.retrieve.snapshot;

import be.charleshornick.supra.lib.cqs.core.Bus;
import be.charleshornick.supra.lib.cqs.core.Command;
import be.charleshornick.supra.lib.cqs.core.Query;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.pragmatica.lang.Option;
import org.pragmatica.lang.Result;
import org.pragmatica.lang.Unit;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Reading the snapshots of a character should")
class TestThatReadingSnapshotsShould {

    private static final SnapshotProjection BORGRIM = new SnapshotProjection(1, "Borgrim", "DWARF", "MINER", Map.of(), 0, 12, 12);

    @Test
    @DisplayName("Answer without content when there is no latest snapshot")
    void answerWithoutContentWhenThereIsNoLatestSnapshot() {
        final var response = new SnapshotController(answering(Option.none())).getLatestSnapshot("Borgrim");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(response.getBody()).isNull();
    }

    @Test
    @DisplayName("Return the latest snapshot when there is one")
    void returnTheLatestSnapshotWhenThereIsOne() {
        final var response = new SnapshotController(answering(Option.some(BORGRIM))).getLatestSnapshot("Borgrim");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(BORGRIM);
    }

    @Test
    @DisplayName("Return an empty list when there is no snapshot")
    void returnAnEmptyListWhenThereIsNoSnapshot() {
        final var response = new SnapshotController(answering(List.of())).getAllSnapshots("Borgrim");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(List.of());
    }

    private static Bus answering(final Object answer) {
        return new Bus() {
            @Override
            public <C extends Command> Result<Unit> executeCommand(final C command) {
                throw new UnsupportedOperationException("reading a snapshot sends no command");
            }

            @Override
            @SuppressWarnings("unchecked")
            public <R, Q extends Query<R>> Result<R> executeQuery(final Q query) {
                return Result.success((R) answer);
            }
        };
    }
}
