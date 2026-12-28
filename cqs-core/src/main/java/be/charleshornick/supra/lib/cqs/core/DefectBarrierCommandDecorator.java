package be.charleshornick.supra.lib.cqs.core;

import org.pragmatica.lang.Cause;
import org.pragmatica.lang.Result;
import org.pragmatica.lang.Unit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Function;

/**
 * Converts and logs what nobody caught before. It does not handle it: no retry, no fallback.
 * An {@link Error} is not caught, the JVM may not be able to go on.
 */
public final class DefectBarrierCommandDecorator<C extends Command> implements CommandHandler<C> {

    private static final Logger LOG = LoggerFactory.getLogger(DefectBarrierCommandDecorator.class);

    private final CommandHandler<C> delegate;
    private final Function<Exception, Cause> toCause;

    public DefectBarrierCommandDecorator(final CommandHandler<C> delegate, final Function<Exception, Cause> toCause) {
        this.delegate = delegate;
        this.toCause = toCause;
    }

    @Override
    public Result<Unit> handle(final C command) {
        try {
            return this.delegate.handle(command);
        } catch (final Exception defect) {
            LOG.error("Defect while handling {}", this.commandType().getSimpleName(), defect);
            return Result.failure(this.toCause.apply(defect));
        }
    }

    @Override
    public Class<C> commandType() {
        return this.delegate.commandType();
    }
}
