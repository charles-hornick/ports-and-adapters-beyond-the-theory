package be.charleshornick.supra.storage.sqlite;

import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.chargen.profession.Profession;
import be.charleshornick.supra.chargen.race.Race;
import be.charleshornick.supra.chargen.state.snapshot.Action;
import be.charleshornick.supra.chargen.state.snapshot.Snapshot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.pragmatica.lang.Option;
import org.pragmatica.lang.Result;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Loading snapshots should
 * <ul>
 *     <li>find nothing when the character does not exist: the application decides what it means</li>
 *     <li>failed when the character exists without any snapshot -> SupraCause.Technical</li>
 *     <li>return the snapshots, the latest first</li>
 * </ul>
 */
@DisplayName("Loading snapshots should")
class TestThatLoadingSnapshotsShould {

    private static final String NAME = "Borgrim";
    private static final Snapshot FIRST = snapshot(1);
    private static final Snapshot SECOND = snapshot(2);
    private static final Result<?> INCONSISTENT = Result.failure(new SupraCause.Technical("character.without.snapshot." + NAME, null));

    private SingleConnectionDataSource database;
    private SnapshotStorage storage;

    @BeforeEach
    void createDatabase() {
        this.database = new SingleConnectionDataSource("jdbc:sqlite::memory:", true);
        new ResourceDatabasePopulator(new ClassPathResource("schema-sqlite.sql")).execute(this.database);
        this.storage = new SnapshotStorage(List::of, List::of, JdbcClient.create(this.database), JsonMapper.shared());
    }

    @AfterEach
    void closeDatabase() {
        this.database.destroy();
    }

    @Test
    @DisplayName("Find nothing when the character does not exist")
    void findNothingWhenTheCharacterDoesNotExist() {
        assertThat(this.storage.theLatest(NAME)).isEqualTo(Result.success(Option.none()));
        assertThat(this.storage.allOrdered(NAME)).isEqualTo(Result.success(List.of()));
    }

    @Test
    @DisplayName("Fail to load the latest one when the character has no snapshot")
    void failToLoadTheLatestOneWhenTheCharacterHasNoSnapshot() {
        this.storage.register(NAME);

        assertThat(this.storage.theLatest(NAME)).isEqualTo(INCONSISTENT);
    }

    @Test
    @DisplayName("Fail to load all of them when the character has no snapshot")
    void failToLoadAllOfThemWhenTheCharacterHasNoSnapshot() {
        this.storage.register(NAME);

        assertThat(this.storage.allOrdered(NAME)).isEqualTo(INCONSISTENT);
    }

    @Test
    @DisplayName("Return the snapshots, the latest first")
    void returnTheSnapshotsTheLatestFirst() {
        this.storage.register(NAME);
        this.storage.store(FIRST);
        this.storage.store(SECOND);

        assertThat(this.storage.theLatest(NAME)).isEqualTo(Result.success(Option.some(SECOND)));
        assertThat(this.storage.allOrdered(NAME)).isEqualTo(Result.success(List.of(SECOND, FIRST)));
    }

    private static Snapshot snapshot(final int version) {
        return Snapshot.create(version, NAME, Action.CREATE_CHARACTER, Race.undefined(), Profession.undefined(), Map.of());
    }
}
