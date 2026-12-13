package edu.najah.hotelhub.model;

public class SingleRoom extends Room {

    static final Money NIGHTLY_RATE = Money.of(50);

    public SingleRoom(String number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String typeName() {
        return "Single";
    }

    @Override
    public Money chargesFor(int nights) {
        return NIGHTLY_RATE.times(nights);
    }
}
