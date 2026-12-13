package edu.najah.hotelhub.app;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;
import edu.najah.hotelhub.audit.AuditLog;
import edu.najah.hotelhub.audit.InMemoryAuditLog;
import edu.najah.hotelhub.command.CommandHistory;
import edu.najah.hotelhub.model.MembershipLevel;
import edu.najah.hotelhub.model.factory.DoubleRoomFactory;
import edu.najah.hotelhub.model.factory.RoomFactoryRegistry;
import edu.najah.hotelhub.model.factory.SingleRoomFactory;
import edu.najah.hotelhub.model.factory.SuiteRoomFactory;
import edu.najah.hotelhub.notification.AuditLogListener;
import edu.najah.hotelhub.notification.BookingEventBus;
import edu.najah.hotelhub.notification.BookingEventType;
import edu.najah.hotelhub.notification.ConsoleEmailSender;
import edu.najah.hotelhub.notification.ConsoleSmsSender;
import edu.najah.hotelhub.notification.EmailNotificationListener;
import edu.najah.hotelhub.notification.HousekeepingCheckOutListener;
import edu.najah.hotelhub.notification.HousekeepingUndoListener;
import edu.najah.hotelhub.notification.SmsNotificationListener;
import edu.najah.hotelhub.payment.PaymentGateway;
import edu.najah.hotelhub.payment.PaymentGatewaySelector;
import edu.najah.hotelhub.payment.PaymentService;
import edu.najah.hotelhub.payment.adapter.GlobalPayPaymentAdapter;
import edu.najah.hotelhub.payment.adapter.PayFastPaymentAdapter;
import edu.najah.hotelhub.pricing.LongStayAdjustment;
import edu.najah.hotelhub.pricing.MembershipDiscountAdjustment;
import edu.najah.hotelhub.pricing.PricingPolicy;
import edu.najah.hotelhub.pricing.PricingPolicySelector;
import edu.najah.hotelhub.pricing.PricingService;
import edu.najah.hotelhub.pricing.RamadanOfferPolicy;
import edu.najah.hotelhub.pricing.StandardPricingPolicy;
import edu.najah.hotelhub.pricing.SummerSeasonAdjustment;
import edu.najah.hotelhub.refund.FullRefundPolicy;
import edu.najah.hotelhub.refund.MembershipRefundCalculator;
import edu.najah.hotelhub.refund.TieredRefundPolicy;
import edu.najah.hotelhub.report.ReportFormatter;
import edu.najah.hotelhub.report.ReportService;
import edu.najah.hotelhub.report.TextFileReportExporter;
import edu.najah.hotelhub.repository.RoomFileLoader;
import edu.najah.hotelhub.repository.memory.InMemoryBookingRepository;
import edu.najah.hotelhub.repository.memory.InMemoryGuestRepository;
import edu.najah.hotelhub.repository.memory.InMemoryHousekeepingTaskRepository;
import edu.najah.hotelhub.repository.memory.InMemoryRoomRepository;
import edu.najah.hotelhub.service.BookingService;
import edu.najah.hotelhub.service.GuestService;
import edu.najah.hotelhub.service.HousekeepingService;
import edu.najah.hotelhub.service.RoomService;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The only place that creates concrete infrastructure and wires every dependency (called by Main).
 * New room types, providers, policies and listeners are registered here.
 */
public final class CompositionRoot {

    private static final String CURRENCY = "USD";

    private CompositionRoot() {
    }

    public static HotelHub assemble(AppConfig config, LocalDate today, PrintStream messagesOut) {
        AdjustableClock clock = new AdjustableClock(today, ZoneId.systemDefault());

        // repositories + rooms (Factory Method)
        InMemoryRoomRepository roomRepository = new InMemoryRoomRepository();
        RoomFactoryRegistry roomFactories = new RoomFactoryRegistry(List.of(
                new SingleRoomFactory(), new DoubleRoomFactory(), new SuiteRoomFactory()));
        new RoomFileLoader(roomFactories).load(config.roomsFile()).forEach(roomRepository::save);
        InMemoryBookingRepository bookingRepository = new InMemoryBookingRepository();

        // pricing (Strategy + Decorator)
        Map<String, PricingPolicy> policies = new LinkedHashMap<>();
        policies.put("standard", new StandardPricingPolicy(List.of(
                new SummerSeasonAdjustment(), new LongStayAdjustment(), new MembershipDiscountAdjustment())));
        policies.put("ramadan", new RamadanOfferPolicy());
        PricingPolicySelector pricingPolicies = new PricingPolicySelector(policies, config.pricingPolicy());
        PricingService pricingService = new PricingService(pricingPolicies);

        // refunds (Strategy)
        MembershipRefundCalculator refundCalculator = new MembershipRefundCalculator(
                new TieredRefundPolicy(), Map.of(MembershipLevel.GOLD, new FullRefundPolicy()));

        // payments (Adapter)
        Map<String, PaymentGateway> gateways = new LinkedHashMap<>();
        gateways.put("payfast", new PayFastPaymentAdapter(new PayFastClient(), "nablus-grand-merchant", CURRENCY));
        gateways.put("globalpay", new GlobalPayPaymentAdapter(new GlobalPayGateway(), "nablus-grand-token", CURRENCY));
        PaymentGatewaySelector paymentGateways = new PaymentGatewaySelector(gateways, config.paymentProvider());

        // services
        AuditLog auditLog = new InMemoryAuditLog(clock);
        RoomService roomService = new RoomService(roomRepository);
        HousekeepingService housekeeping =
                new HousekeepingService(new InMemoryHousekeepingTaskRepository(), roomService, clock);
        BookingEventBus eventBus = new BookingEventBus();
        BookingService bookingService = new BookingService(bookingRepository, pricingService,
                new PaymentService(paymentGateways), refundCalculator, eventBus, clock);

        // notifications (Observer)
        ConsoleEmailSender email = new ConsoleEmailSender(messagesOut);
        ConsoleSmsSender sms = new ConsoleSmsSender(messagesOut);
        eventBus.subscribe(BookingEventType.CHECKED_OUT, new HousekeepingCheckOutListener(housekeeping));
        eventBus.subscribe(BookingEventType.CHECK_OUT_UNDONE, new HousekeepingUndoListener(housekeeping));
        eventBus.subscribe(new EmailNotificationListener(email));
        eventBus.subscribe(new SmsNotificationListener(sms));
        eventBus.subscribe(new AuditLogListener(auditLog));

        return new HotelHub(clock,
                new GuestService(new InMemoryGuestRepository()),
                roomService,
                bookingService,
                housekeeping,
                new ReportService(bookingRepository, roomRepository),
                new ReportFormatter(),
                new TextFileReportExporter(config.reportsDir()),
                pricingPolicies,
                paymentGateways,
                new CommandHistory(auditLog),
                auditLog,
                email,
                sms);
    }
}
