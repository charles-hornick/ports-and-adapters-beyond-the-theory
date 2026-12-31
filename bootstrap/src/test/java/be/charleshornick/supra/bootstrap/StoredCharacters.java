package be.charleshornick.supra.bootstrap;

import be.charleshornick.supra.chargen.retrieve.snapshot.GetLatestSnapshot;
import org.springframework.context.ApplicationContext;

import java.util.List;
import java.util.stream.Stream;

/** What the database contains once every transaction is over, read through the primary port. */
final class StoredCharacters {

    private StoredCharacters() {
    }

    static List<String> among(final ApplicationContext application, final String... names) {
        final var latestSnapshot = application.getBean(GetLatestSnapshot.class);

        return Stream.of(names)
                .filter(name -> latestSnapshot.forCharacterNamed(name).isSuccess())
                .toList();
    }
}
