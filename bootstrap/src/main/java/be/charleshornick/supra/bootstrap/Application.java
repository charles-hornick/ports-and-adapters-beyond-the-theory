package be.charleshornick.supra.bootstrap;

import be.charleshornick.supra.bootstrap.config.BatchComposition;
import be.charleshornick.supra.bootstrap.config.CqsComposition;
import be.charleshornick.supra.bootstrap.config.TransactionComposition;
import be.charleshornick.supra.bootstrap.config.UseCaseComposition;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication(scanBasePackages = {
        "be.charleshornick.supra.facade.rest",
        "be.charleshornick.supra.compendium"
})
@Import({CqsComposition.class, UseCaseComposition.class, TransactionComposition.class, BatchComposition.class})
public class Application {

    static void main(final String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
