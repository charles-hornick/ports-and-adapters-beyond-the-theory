package be.charleshornick.supra.bootstrap;

import be.charleshornick.supra.chargen.create.ForRegisteringName;
import be.charleshornick.supra.chargen.retrieve.snapshot.GetLatestSnapshot;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.scheduling.config.ScheduledTaskHolder;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayName("Importing characters should")
class TestThatImportingCharactersShould {

    @Test
    @DisplayName("Go on with the next characters when one of them meets a bug")
    void goOnWithTheNextCharactersWhenOneOfThemMeetsABug() {
        try (var application = ApplicationFixture.start("sqlite,batch", TestThatImportingCharactersShould::addBugOnThusk)) {
            assertThatCode(() -> runImport(application)).doesNotThrowAnyException();

            assertThat(importedAmong(application, "Zaela", "Elandra", "Thusk", "Mirelle", "Kazadin"))
                    .containsExactly("Zaela", "Elandra", "Mirelle", "Kazadin");
        }
    }

    private static void addBugOnThusk(final GenericApplicationContext context) {
        context.registerBean("buggyRegister", ForRegisteringName.class, () -> name -> {
            if ("Thusk".equals(name)) {
                throw new IllegalStateException("bug");
            }
            return context.getBean("snapshotStorage", ForRegisteringName.class).register(name);
        }, definition -> definition.setPrimary(true));
    }

    /** Runs the scheduled task in the current thread, instead of waiting for the scheduler. */
    private static void runImport(final ApplicationContext application) {
        application.getBean(ScheduledTaskHolder.class)
                .getScheduledTasks()
                .forEach(scheduled -> scheduled.getTask().getRunnable().run());
    }

    private static List<String> importedAmong(final ApplicationContext application, final String... names) {
        final var latestSnapshot = application.getBean(GetLatestSnapshot.class);

        return Stream.of(names)
                .filter(name -> latestSnapshot.forCharacterNamed(name).isSuccess())
                .toList();
    }
}
