package be.charleshornick.supra.bootstrap;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.GenericApplicationContext;

import java.util.function.Consumer;

/** The real composition, on a database in memory and without web server. Only the given beans are added to it. */
final class ApplicationFixture {

    private ApplicationFixture() {
    }

    static ConfigurableApplicationContext start(final String profiles, final Consumer<GenericApplicationContext> beans) {
        return new SpringApplicationBuilder(Application.class)
                .web(WebApplicationType.NONE)
                .initializers(context -> beans.accept((GenericApplicationContext) context))
                .run("--spring.profiles.active=" + profiles, "--spring.datasource.url=jdbc:sqlite::memory:");
    }
}
