package edu.najah.hotelhub.model;

public class DoubleRoom extends Room {

    static final Money NIGHTLY_RATE = Money.of(80);
    static final Money BREAKFAST_FOR_TWO_PER_NIGHT = Money.of(10);

    public DoubleRoom(String number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String typeName() {
        return "Double";
    }

    @Override
    public Money chargesFor(int nights) {
        return NIGHTLY_RATE.plus(BREAKFAST_FOR_TWO_PER_NIGHT).times(nights);
    }
}
