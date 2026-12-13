"""Hand-written design model for the HotelHub class diagrams.

* RELATIONS: every relationship, its UML kind, multiplicities and role label.
* STEREOTYPES: design-pattern roles shown on each participant.
* DIAGRAMS: which packages each detailed diagram covers.
Member lists are read from the source (extract_members.py) so the diagrams match the code.
"""

BASE = "edu.najah.hotelhub"

# ------------------------------------------------------------------ pattern roles
STEREOTYPES = {
    # Factory Method
    "RoomFactory": "Factory Method: Creator",
    "SingleRoomFactory": "ConcreteCreator", "DoubleRoomFactory": "ConcreteCreator",
    "SuiteRoomFactory": "ConcreteCreator",
    "Room": "Factory Method: Product",
    "SingleRoom": "ConcreteProduct", "DoubleRoom": "ConcreteProduct", "SuiteRoom": "ConcreteProduct",
    "RoomFileLoader": "Factory Method: Client",
    # Builder + State context
    "BookingBuilder": "Builder",
    "Booking": "State: Context / Builder: Product",
    # State
    "BookingState": "State",
    "AbstractBookingState": "State (default behaviour)",
    "PendingState": "ConcreteState", "ConfirmedState": "ConcreteState", "CheckedInState": "ConcreteState",
    "CheckedOutState": "ConcreteState", "CancelledState": "ConcreteState", "NoShowState": "ConcreteState",
    # Strategy (pricing)
    "PricingPolicy": "Strategy",
    "StandardPricingPolicy": "ConcreteStrategy", "RamadanOfferPolicy": "ConcreteStrategy",
    "PricingPolicySelector": "Strategy: Context (runtime switch)",
    # Strategy (refunds)
    "RefundPolicy": "Strategy",
    "TieredRefundPolicy": "ConcreteStrategy", "FullRefundPolicy": "ConcreteStrategy",
    "MembershipRefundCalculator": "Strategy: Context",
    # Decorator
    "PriceCalculator": "Decorator: Component",
    "RoomPriceCalculator": "ConcreteComponent",
    "ExtraChargeDecorator": "Decorator",
    "ExtraBedDecorator": "ConcreteDecorator", "AirportPickupDecorator": "ConcreteDecorator",
    "LateCheckoutDecorator": "ConcreteDecorator",
    # Adapter
    "PaymentGateway": "Adapter: Target",
    "PayFastPaymentAdapter": "Adapter", "GlobalPayPaymentAdapter": "Adapter",
    "PayFastClient": "Adaptee (3rd-party, unmodified)", "GlobalPayGateway": "Adaptee (3rd-party, unmodified)",
    "PaymentService": "Adapter: Client",
    # Observer
    "BookingEventPublisher": "Observer: Subject",
    "BookingEventBus": "ConcreteSubject",
    "BookingEventListener": "Observer",
    "EmailNotificationListener": "ConcreteObserver", "SmsNotificationListener": "ConcreteObserver",
    "AuditLogListener": "ConcreteObserver", "HousekeepingCheckOutListener": "ConcreteObserver",
    "HousekeepingUndoListener": "ConcreteObserver",
    # Command
    "Command": "Command",
    "BookingTransitionCommand": "Command (template)",
    "CreateBookingCommand": "ConcreteCommand", "CheckInCommand": "ConcreteCommand",
    "CheckOutCommand": "ConcreteCommand", "CancelBookingCommand": "ConcreteCommand",
    "CommandHistory": "Invoker",
    "BookingService": "Command: Receiver",
    "BookingSnapshot": "Memento",
    # Other
    "BookingRepository": "Repository", "RoomRepository": "Repository", "GuestRepository": "Repository",
    "HousekeepingTaskRepository": "Repository",
    "CompositionRoot": "composition root",
}

# ------------------------------------------------------------------ relationships
# (source, target, kind, source multiplicity, target multiplicity, label)
# kinds: ext (generalization), impl (realization), comp, aggr, assoc, dep, nest
R = []


def rel(src, dst, kind, m1="", m2="", label=""):
    R.append((src, dst, kind, m1, m2, label))


# model
rel("Booking", "Guest", "assoc", "0..*", "1", "guest")
rel("Booking", "Room", "assoc", "0..*", "1", "room")
rel("Booking", "DateRange", "comp", "1", "1", "stay")
rel("Booking", "PriceQuote", "comp", "1", "1", "quote")
rel("Booking", "BookingExtra", "assoc", "", "0..*", "extras")
rel("Booking", "BookingState", "assoc", "0..*", "1", "state")
rel("Booking", "PaymentReceipt", "comp", "1", "0..1", "payment")
rel("Booking", "RefundReceipt", "comp", "1", "0..1", "refund")
rel("Booking", "BookingBuilder", "nest")
rel("BookingBuilder", "Booking", "dep", label="builds")
rel("BookingBuilder", "PriceQuoter", "assoc", "", "0..1", "quoter")
rel("BookingBuilder", "Guest", "assoc", "", "0..1")
rel("BookingBuilder", "Room", "assoc", "", "0..1")
rel("Booking", "BookingSnapshot", "dep", label="creates / restores")
rel("Booking", "BookingStatus", "dep")
rel("Booking", "RefundCalculator", "dep", label="cancel(..)")
rel("BookingSnapshot", "BookingState", "assoc", "", "1")
rel("BookingSnapshot", "RoomStatus", "assoc", "", "1")
rel("Guest", "Email", "comp", "1", "1")
rel("Guest", "PhoneNumber", "comp", "1", "0..1")
rel("Guest", "MembershipLevel", "assoc", "", "1")
rel("SingleRoom", "Room", "ext")
rel("DoubleRoom", "Room", "ext")
rel("SuiteRoom", "Room", "ext")
rel("Room", "RoomStatus", "assoc", "", "1", "status")
rel("Room", "Money", "dep")
rel("Money", "Comparable", "impl")
rel("HousekeepingTask", "TaskStatus", "assoc", "", "1")
rel("PriceQuote", "Money", "comp", "1", "2")
rel("PaymentReceipt", "Money", "comp", "1", "1")
rel("RefundReceipt", "Money", "comp", "1", "1")
rel("BookingExtra", "PriceCalculator", "dep", label="decorate(..)")

# model.state
rel("AbstractBookingState", "BookingState", "impl")
for s in ["PendingState", "ConfirmedState", "CheckedInState", "CheckedOutState", "CancelledState", "NoShowState"]:
    rel(s, "AbstractBookingState", "ext")
rel("BookingState", "BookingStatus", "dep")
rel("BookingState", "RefundCalculator", "dep")
rel("AbstractBookingState", "InvalidStateTransitionException", "dep", label="throws")
rel("PendingState", "ConfirmedState", "dep", label="pay")
rel("PendingState", "CancelledState", "dep", label="cancel")
rel("ConfirmedState", "CheckedInState", "dep", label="checkIn")
rel("ConfirmedState", "CancelledState", "dep", label="cancel")
rel("ConfirmedState", "NoShowState", "dep", label="markNoShow")
rel("CheckedInState", "CheckedOutState", "dep", label="checkOut")

# model.factory
for f, room in [("SingleRoomFactory", "SingleRoom"), ("DoubleRoomFactory", "DoubleRoom"), ("SuiteRoomFactory", "SuiteRoom")]:
    rel(f, "RoomFactory", "impl")
    rel(f, room, "dep", label="creates")
rel("RoomFactory", "Room", "dep", label="createRoom")
rel("RoomFactoryRegistry", "RoomFactory", "aggr", "1", "1..*", "factories")

# pricing
rel("RoomPriceCalculator", "PriceCalculator", "impl")
rel("RoomPriceCalculator", "Room", "assoc", "", "1")
rel("ExtraChargeDecorator", "PriceCalculator", "impl")
rel("ExtraChargeDecorator", "PriceCalculator", "aggr", "0..1", "1", "inner")
for d in ["ExtraBedDecorator", "AirportPickupDecorator", "LateCheckoutDecorator"]:
    rel(d, "ExtraChargeDecorator", "ext")
rel("StandardPricingPolicy", "PricingPolicy", "impl")
rel("RamadanOfferPolicy", "PricingPolicy", "impl")
rel("StandardPricingPolicy", "PriceAdjustment", "aggr", "1", "0..*", "adjustments")
for a in ["SummerSeasonAdjustment", "LongStayAdjustment", "MembershipDiscountAdjustment"]:
    rel(a, "PriceAdjustment", "impl")
rel("PricingPolicy", "PricingContext", "dep")
rel("PriceAdjustment", "PricingContext", "dep")
rel("PricingContext", "Guest", "assoc", "", "1")
rel("PricingContext", "DateRange", "assoc", "", "1")
rel("PricingPolicySelector", "PricingPolicy", "aggr", "1", "1..*", "policies / active")
rel("PricingService", "PriceQuoter", "impl")
rel("PricingService", "PricingPolicySelector", "assoc", "", "1")
rel("PricingService", "PriceCalculator", "dep", label="builds chain")
rel("PricingService", "PriceQuote", "dep", label="creates")
rel("PriceQuoter", "PriceQuote", "dep")
rel("MembershipDiscountAdjustment", "MembershipLevel", "dep")

# refund
rel("TieredRefundPolicy", "RefundPolicy", "impl")
rel("FullRefundPolicy", "RefundPolicy", "impl")
rel("MembershipRefundCalculator", "RefundCalculator", "impl")
rel("MembershipRefundCalculator", "RefundPolicy", "aggr", "1", "1..*", "default + overrides")
rel("MembershipRefundCalculator", "MembershipLevel", "dep")
rel("RefundCalculator", "Booking", "dep")

# payment
rel("PayFastPaymentAdapter", "PaymentGateway", "impl")
rel("GlobalPayPaymentAdapter", "PaymentGateway", "impl")
rel("PayFastPaymentAdapter", "PayFastClient", "assoc", "", "1", "adaptee")
rel("GlobalPayPaymentAdapter", "GlobalPayGateway", "assoc", "", "1", "adaptee")
rel("GlobalPayGateway", "GlobalPayGatewayGlobalPayException", "nest")
rel("GlobalPayPaymentAdapter", "GlobalPayGatewayGlobalPayException", "dep", label="catches + translates")
rel("PayFastPaymentAdapter", "PaymentDeclinedException", "dep", label="throws")
rel("GlobalPayPaymentAdapter", "PaymentDeclinedException", "dep", label="throws")
rel("PaymentGateway", "PaymentReceipt", "dep")
rel("PaymentGateway", "RefundReceipt", "dep")
rel("PaymentGatewaySelector", "PaymentGateway", "aggr", "1", "1..*", "gateways / active")
rel("PaymentService", "PaymentGatewaySelector", "assoc", "", "1")

# notification + audit
for l in ["EmailNotificationListener", "SmsNotificationListener", "AuditLogListener",
          "HousekeepingCheckOutListener", "HousekeepingUndoListener"]:
    rel(l, "BookingEventListener", "impl")
rel("BookingEventBus", "BookingEventPublisher", "impl")
rel("BookingEventBus", "BookingEventListener", "aggr", "1", "0..*", "listeners")
rel("BookingEventListener", "BookingEvent", "dep")
rel("BookingEventPublisher", "BookingEvent", "dep")
rel("BookingEvent", "BookingEventType", "assoc", "", "1", "type")
rel("BookingEvent", "Guest", "assoc", "", "1")
rel("EmailNotificationListener", "EmailSender", "assoc", "", "1")
rel("SmsNotificationListener", "SmsSender", "assoc", "", "1")
rel("ConsoleEmailSender", "EmailSender", "impl")
rel("ConsoleSmsSender", "SmsSender", "impl")
rel("ConsoleEmailSender", "SentMessage", "comp", "1", "0..*", "sent")
rel("ConsoleSmsSender", "SentMessage", "comp", "1", "0..*", "sent")
rel("AuditLogListener", "AuditLog", "assoc", "", "1")
rel("HousekeepingCheckOutListener", "HousekeepingService", "assoc", "", "1")
rel("HousekeepingUndoListener", "HousekeepingService", "assoc", "", "1")
rel("InMemoryAuditLog", "AuditLog", "impl")
rel("InMemoryAuditLog", "AuditEntry", "comp", "1", "0..*", "entries")

# repository
for i in ["Room", "Guest", "Booking", "HousekeepingTask"]:
    rel(f"InMemory{i}Repository", f"{i}Repository", "impl")
rel("InMemoryRoomRepository", "Room", "aggr", "1", "0..*")
rel("InMemoryGuestRepository", "Guest", "aggr", "1", "0..*")
rel("InMemoryBookingRepository", "Booking", "aggr", "1", "0..*")
rel("InMemoryHousekeepingTaskRepository", "HousekeepingTask", "aggr", "1", "0..*")
rel("RoomFileLoader", "RoomFactoryRegistry", "assoc", "", "1")
rel("RoomFileLoader", "Room", "dep", label="loads")

# service
rel("BookingService", "BookingRepository", "assoc", "", "1")
rel("BookingService", "PriceQuoter", "assoc", "", "1")
rel("BookingService", "PaymentService", "assoc", "", "1")
rel("BookingService", "RefundCalculator", "assoc", "", "1")
rel("BookingService", "BookingEventPublisher", "assoc", "", "1", "events")
rel("BookingService", "BookingEvent", "dep", label="publishes")
rel("BookingService", "Booking", "dep")
rel("GuestService", "GuestRepository", "assoc", "", "1")
rel("RoomService", "RoomRepository", "assoc", "", "1")
rel("HousekeepingService", "HousekeepingTaskRepository", "assoc", "", "1")
rel("HousekeepingService", "RoomService", "assoc", "", "1")
rel("HousekeepingService", "HousekeepingTask", "dep", label="creates")

# report
rel("ReportService", "BookingRepository", "assoc", "", "1")
rel("ReportService", "RoomRepository", "assoc", "", "1")
rel("ReportService", "MonthlyReport", "dep", label="creates")
rel("ReportFormatter", "MonthlyReport", "dep")
rel("TextFileReportExporter", "ReportExporter", "impl")
rel("ReportExporter", "MonthlyReport", "dep")

# command
rel("CreateBookingCommand", "Command", "impl")
rel("BookingTransitionCommand", "Command", "impl")
for c in ["CheckInCommand", "CheckOutCommand", "CancelBookingCommand"]:
    rel(c, "BookingTransitionCommand", "ext")
rel("CommandHistory", "Command", "aggr", "1", "0..*", "undo / redo stacks")
rel("CommandHistory", "AuditLog", "assoc", "", "1")
rel("CreateBookingCommand", "BookingService", "assoc", "", "1", "receiver")
rel("BookingTransitionCommand", "BookingService", "assoc", "", "1", "receiver")
rel("CreateBookingCommand", "BookingBuilder", "assoc", "", "1", "request")
rel("CreateBookingCommand", "Booking", "assoc", "", "0..1")
rel("BookingTransitionCommand", "BookingSnapshot", "comp", "1", "0..1", "before")
rel("CommandHistory", "UndoNotAllowedException", "dep")

# app / ui / scenario
rel("Main", "CompositionRoot", "dep", label="assemble(..)")
rel("Main", "AppConfig", "dep", label="load(..)")
rel("Main", "ConsoleUI", "dep", label="creates")
rel("Main", "AcceptanceScenarios", "dep", label="creates")
rel("Main", "HotelHubFactory", "dep", label="lambda")
rel("CompositionRoot", "HotelHub", "dep", label="creates")
rel("CompositionRoot", "AppConfig", "dep")
rel("HotelHubFactory", "HotelHub", "dep")
rel("AdjustableClock", "Clock", "ext")
rel("HotelHub", "AdjustableClock", "assoc", "", "1")
rel("HotelHub", "BookingService", "assoc", "", "1")
rel("HotelHub", "GuestService", "assoc", "", "1")
rel("HotelHub", "RoomService", "assoc", "", "1")
rel("HotelHub", "HousekeepingService", "assoc", "", "1")
rel("HotelHub", "ReportService", "assoc", "", "1")
rel("HotelHub", "CommandHistory", "assoc", "", "1")
rel("HotelHub", "PricingPolicySelector", "assoc", "", "1")
rel("HotelHub", "PaymentGatewaySelector", "assoc", "", "1")
rel("HotelHub", "AuditLog", "assoc", "", "1")
rel("ConsoleUI", "HotelHub", "assoc", "", "1")
rel("ConsoleUI", "ConsoleIO", "assoc", "", "1")
rel("ConsoleUI", "AcceptanceScenarios", "assoc", "", "1")
rel("ConsoleUI", "Menu", "dep", label="creates")
rel("ConsoleUI", "Command", "dep", label="creates commands")
rel("Menu", "MenuAction", "comp", "1", "1..*")
rel("Menu", "ConsoleIO", "assoc", "", "1")
rel("AcceptanceScenarios", "HotelHubFactory", "assoc", "", "1")
rel("AcceptanceScenarios", "ScenarioResult", "dep", label="creates")

# exceptions
EXCEPTION_PARENT = "HotelHubException"
rel("HotelHubException", "RuntimeException", "ext")
rel("RoomUnderMaintenanceException", "RoomNotAvailableException", "ext")

RELATIONS = R

# ------------------------------------------------------------------ diagrams
# name -> (title, packages shown in detail)
DIAGRAMS = [
    ("02a-model-booking", "Package model (1 of 2): Booking, its Builder and its parts", ["model"],
     ["Booking", "BookingBuilder", "BookingSnapshot", "BookingStatus", "BookingExtra", "PriceQuote",
      "PaymentReceipt", "RefundReceipt"]),
    ("02b-model-guest-room", "Package model (2 of 2): guests, rooms, housekeeping and value objects", ["model"],
     ["Guest", "Email", "PhoneNumber", "MembershipLevel", "Room", "SingleRoom", "DoubleRoom", "SuiteRoom",
      "RoomStatus", "Money", "DateRange", "HousekeepingTask", "TaskStatus"]),
    ("03-model-state", "Package model.state: booking lifecycle (State)", ["model.state"]),
    ("04-model-factory", "Package model.factory: room creation (Factory Method)", ["model.factory"]),
    ("05-pricing", "Package pricing: price calculation (Strategy + Decorator)", ["pricing"]),
    ("06-refund", "Package refund: refund policies (Strategy)", ["refund"]),
    ("07-payment", "Packages payment, payment.adapter and com.thirdparty (Adapter)",
     ["payment", "payment.adapter", "com.thirdparty"]),
    ("08-notification", "Packages notification and audit (Observer)", ["notification", "audit"]),
    ("09-repository", "Packages repository and repository.memory", ["repository", "repository.memory"]),
    ("10-service-report", "Packages service and report", ["service", "report"]),
    ("11-command", "Package command: receptionist actions with undo/redo (Command)", ["command"]),
    ("12-app-ui", "Packages app, ui and scenario (composition root and console)", ["app", "ui", "scenario"]),
    ("13-exception", "Package exception", ["exception"]),
]

# overview: key classes per package, names only
OVERVIEW = {
    "model": ["Booking", "BookingBuilder", "Guest", "Room", "SingleRoom", "DoubleRoom", "SuiteRoom",
              "Money", "DateRange", "Email", "HousekeepingTask"],
    "model.state": ["BookingState", "AbstractBookingState", "PendingState", "ConfirmedState"],
    "model.factory": ["RoomFactory", "RoomFactoryRegistry"],
    "pricing": ["PriceQuoter", "PricingService", "PricingPolicySelector", "PricingPolicy", "PriceCalculator",
                "ExtraChargeDecorator"],
    "refund": ["RefundCalculator", "RefundPolicy"],
    "payment": ["PaymentService", "PaymentGateway", "PaymentGatewaySelector"],
    "payment.adapter": ["PayFastPaymentAdapter", "GlobalPayPaymentAdapter"],
    "com.thirdparty": ["PayFastClient", "GlobalPayGateway"],
    "notification": ["BookingEventPublisher", "BookingEventBus", "BookingEventListener"],
    "audit": ["AuditLog"],
    "repository": ["BookingRepository", "RoomRepository", "RoomFileLoader"],
    "service": ["BookingService", "HousekeepingService"],
    "report": ["ReportService"],
    "command": ["Command", "CommandHistory"],
    "app": ["Main", "CompositionRoot", "HotelHub"],
    "ui": ["ConsoleUI"],
    "scenario": ["AcceptanceScenarios"],
}
OVERVIEW_EXTRA = [
    ("Booking", "BookingState", "assoc", "0..*", "1", "state"),
    ("BookingService", "PriceQuoter", "assoc", "", "1", ""),
    ("BookingService", "PaymentService", "assoc", "", "1", ""),
    ("BookingService", "RefundCalculator", "assoc", "", "1", ""),
    ("BookingService", "BookingEventPublisher", "assoc", "", "1", ""),
    ("BookingService", "BookingRepository", "assoc", "", "1", ""),
    ("CommandHistory", "Command", "aggr", "1", "0..*", ""),
    ("Command", "BookingService", "dep", "", "", "calls"),
]

# pattern mini-diagrams for the design document: (file, title, classes)
PATTERNS = [
    ("p-factory", "Factory Method", ["RoomFileLoader", "RoomFactoryRegistry", "RoomFactory", "SingleRoomFactory",
                                     "DoubleRoomFactory", "SuiteRoomFactory", "Room", "SingleRoom", "DoubleRoom",
                                     "SuiteRoom"]),
    ("p-builder", "Builder", ["BookingBuilder", "Booking", "PriceQuoter", "BookingService"]),
    ("p-strategy", "Strategy", ["PricingService", "PricingPolicySelector", "PricingPolicy", "StandardPricingPolicy",
                                "RamadanOfferPolicy", "PriceAdjustment", "MembershipRefundCalculator",
                                "RefundCalculator", "RefundPolicy", "TieredRefundPolicy", "FullRefundPolicy"]),
    ("p-decorator", "Decorator", ["PriceCalculator", "RoomPriceCalculator", "ExtraChargeDecorator",
                                  "ExtraBedDecorator", "AirportPickupDecorator", "LateCheckoutDecorator",
                                  "PricingService", "BookingExtra"]),
    ("p-adapter", "Adapter", ["PaymentService", "PaymentGatewaySelector", "PaymentGateway", "PayFastPaymentAdapter",
                              "GlobalPayPaymentAdapter", "PayFastClient", "GlobalPayGateway"]),
    ("p-state", "State", ["Booking", "BookingState", "AbstractBookingState", "PendingState", "ConfirmedState",
                          "CheckedInState", "CheckedOutState", "CancelledState", "NoShowState"]),
    ("p-observer", "Observer", ["BookingService", "BookingEventPublisher", "BookingEventBus", "BookingEventListener",
                                "EmailNotificationListener", "SmsNotificationListener", "AuditLogListener",
                                "HousekeepingCheckOutListener", "HousekeepingUndoListener", "BookingEvent"]),
    ("p-command", "Command", ["ConsoleUI", "CommandHistory", "Command", "CreateBookingCommand",
                              "BookingTransitionCommand", "CheckInCommand", "CheckOutCommand",
                              "CancelBookingCommand", "BookingService", "BookingSnapshot"]),
]

EXTERNAL = {"Clock": "java.time", "RuntimeException": "java.lang", "Comparable": "java.lang"}
