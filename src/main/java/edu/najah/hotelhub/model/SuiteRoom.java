package edu.najah.hotelhub.model;

public class SuiteRoom extends Room {

    static final Money NIGHTLY_RATE = Money.of(150);
    static final Money BUTLER_PER_NIGHT = Money.of(30);
    static final Money WELCOME_BASKET_ONCE = Money.of(25);

    public SuiteRoom(String number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String typeName() {
        return "Suite";
    }

    @Override
    public Money chargesFor(int nights) {
        return NIGHTLY_RATE.plus(BUTLER_PER_NIGHT).times(nights).plus(WELCOME_BASKET_ONCE);
    }
}
