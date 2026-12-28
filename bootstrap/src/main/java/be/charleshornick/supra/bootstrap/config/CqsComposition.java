package be.charleshornick.supra.bootstrap.config;

import be.charleshornick.supra.chargen.fault.SupraCause;
import be.charleshornick.supra.lib.cqs.core.Bus;
import be.charleshornick.supra.lib.cqs.core.CommandHandler;
import be.charleshornick.supra.lib.cqs.core.DefectBarrierCommandDecorator;
import be.charleshornick.supra.lib.cqs.core.DefectBarrierQueryDecorator;
import be.charleshornick.supra.lib.cqs.core.QueryHandler;
import be.charleshornick.supra.lib.cqs.spring.SpringBus;
import org.pragmatica.lang.Cause;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration(proxyBeanMethods = false)
public class CqsComposition {

    /**
     * The handlers received here already carry the decorators of the active profiles. The barrier is added last, so it
     * surrounds them all: it also catches a transaction that cannot start.
     */
    @Bean
    Bus bus(final List<CommandHandler<?>> commandHandlers, final List<QueryHandler<?, ?>> queryHandlers) {
        return new SpringBus(
                commandHandlers.stream().<CommandHandler<?>>map(CqsComposition::behindBarrier).toList(),
                queryHandlers.stream().<QueryHandler<?, ?>>map(CqsComposition::behindBarrier).toList()
        );
    }

    private static CommandHandler<?> behindBarrier(final CommandHandler<?> handler) {
        return new DefectBarrierCommandDecorator<>(handler, CqsComposition::toCause);
    }

    private static QueryHandler<?, ?> behindBarrier(final QueryHandler<?, ?> handler) {
        return new DefectBarrierQueryDecorator<>(handler, CqsComposition::toCause);
    }

    private static Cause toCause(final Exception defect) {
        return new SupraCause.Technical("handler.defect", defect);
    }
}
