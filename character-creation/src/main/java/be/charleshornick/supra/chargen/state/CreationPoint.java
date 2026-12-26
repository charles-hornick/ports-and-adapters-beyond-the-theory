package be.charleshornick.supra.chargen.state;

import java.util.Objects;

public class CreationPoint {
    private static final int max = 12;
    private final int consumed;

    private CreationPoint(final int consumed) {
        this.consumed = consumed;
    }

    public static CreationPoint beginning() {
        return new CreationPoint(0);
    }

    public CreationPoint addNewConsumer(final CreationPointConsumer consumer) {
        return (consumer != null)
                ? new CreationPoint(this.consumed + consumer.getCostInCreationPoint())
                : this;
    }

    /** Can be negative during the creation: flaws and equipment give points back. */
    public int getPointsLeft() {
        return max - consumed;
    }

    public int getPointsUsed() {
        return consumed;
    }

    public int getPointsMax() {
        return max;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final CreationPoint that = (CreationPoint) o;
        return this.consumed == that.consumed;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.consumed);
    }

    @Override
    public String toString() {
        return "CreationPoint{" +
                "consumed=" + consumed +
                '}';
    }
}
