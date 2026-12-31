package be.charleshornick.supra.bootstrap;

import be.charleshornick.supra.lib.cqs.core.Command;
import be.charleshornick.supra.lib.cqs.core.CommandHandler;
import org.pragmatica.lang.Result;
import org.pragmatica.lang.Unit;
import org.springframework.context.ApplicationEventPublisher;

import java.util.function.Function;

/** Publishes an event once the delegate has succeeded. It does not know if a transaction is still open. */
record PublishingCommandDecorator<C extends Command>(
        CommandHandler<C> delegate,
        ApplicationEventPublisher publisher,
        Function<C, Object> toEvent
) implements CommandHandler<C> {

    @Override
    public Result<Unit> handle(final C command) {
        return this.delegate.handle(command)
                .onSuccess(_ -> this.publisher.publishEvent(this.toEvent.apply(command)));
    }

    @Override
    public Class<C> commandType() {
        return this.delegate.commandType();
    }
}
