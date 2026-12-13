package edu.najah.hotelhub.app;

import edu.najah.hotelhub.audit.AuditLog;
import edu.najah.hotelhub.command.CommandHistory;
import edu.najah.hotelhub.notification.ConsoleEmailSender;
import edu.najah.hotelhub.notification.ConsoleSmsSender;
import edu.najah.hotelhub.payment.PaymentGatewaySelector;
import edu.najah.hotelhub.pricing.PricingPolicySelector;
import edu.najah.hotelhub.report.ReportExporter;
import edu.najah.hotelhub.report.ReportFormatter;
import edu.najah.hotelhub.report.ReportService;
import edu.najah.hotelhub.service.BookingService;
import edu.najah.hotelhub.service.GuestService;
import edu.najah.hotelhub.service.HousekeepingService;
import edu.najah.hotelhub.service.RoomService;

/** The fully wired application, handed to the UI and the acceptance runner. */
public record HotelHub(AdjustableClock clock,
                       GuestService guests,
                       RoomService rooms,
                       BookingService bookings,
                       HousekeepingService housekeeping,
                       ReportService reports,
                       ReportFormatter reportFormatter,
                       ReportExporter reportExporter,
                       PricingPolicySelector pricingPolicies,
                       PaymentGatewaySelector paymentGateways,
                       CommandHistory commandHistory,
                       AuditLog auditLog,
                       ConsoleEmailSender emailOutbox,
                       ConsoleSmsSender smsOutbox) {
}
