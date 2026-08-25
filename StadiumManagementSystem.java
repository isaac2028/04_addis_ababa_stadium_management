package org.ethiopia.stadium.management;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Core Enterprise Service Engine for Addis Ababa Unified Stadium Management.
 * Architectural Scope: Cross-Platform REST Back-End supporting Web Dashboard and Mobile Applications.
 */
public class StadiumManagementSystem {

    public static class Stadium {
        public String id;
        public String name;
        public int capacity;
        public List<CommercialVendor> vendors = new ArrayList<>();
        
        public Stadium(String id, String name, int capacity) {
            this.id = id;
            this.name = name;
            this.capacity = capacity;
        }
    }

    public enum EventType {
        SPORTS, CONCERT, FESTIVAL, RELIGIOUS_PROGRAM, NATIONAL_HOLIDAY
    }

    public static class ScheduledEvent {
        public String eventId;
        public String title;
        public EventType type;
        public LocalDateTime dateTime;
        public String stadiumId;
        public double baseTicketPrice;
        public int ticketsAvailable;

        public ScheduledEvent(String eventId, String title, EventType type, LocalDateTime dateTime, String stadiumId, double price, int capacity) {
            this.eventId = eventId;
            this.title = title;
            this.type = type;
            this.dateTime = dateTime;
            this.stadiumId = stadiumId;
            this.baseTicketPrice = price;
            this.ticketsAvailable = capacity;
        }
    }

    public static class CommercialVendor {
        public String storeId;
        public String name;
        public String leaseType; 
        public boolean rentStatusActive;

        public CommercialVendor(String storeId, String name, String leaseType, boolean rentStatusActive) {
            this.storeId = storeId;
            this.name = name;
            this.leaseType = leaseType;
            this.rentStatusActive = rentStatusActive;
        }
    }

    private Map<String, Stadium> stadiumRegistry = new HashMap<>();
    private Map<String, ScheduledEvent> masterSchedule = new HashMap<>();
    private List<String> globalAuditLogs = new ArrayList<>();

    public void registerStadium(Stadium stadium) {
        stadiumRegistry.put(stadium.id, stadium);
        logAction("SYSTEM_PROVISION", "Registered asset: " + stadium.name);
    }

    public void scheduleInstitutionalEvent(ScheduledEvent event) {
        masterSchedule.put(event.eventId, event);
        logAction("SCHEDULER_SERVICE", "Allocated date for event: " + event.title + " Type: " + event.type);
    }

    public synchronized Map<String, Object> processFanTicketBooking(String fanId, String eventId, int ticketCount) {
        Map<String, Object> response = new HashMap<>();
        ScheduledEvent event = masterSchedule.get(eventId);

        if (event == null || event.ticketsAvailable < ticketCount) {
            response.put("transactionStatus", "FAILED");
            response.put("reason", "Resource exhaustion or invalid event ID.");
            return response;
        }

        event.ticketsAvailable -= ticketCount;
        String billingToken = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        response.put("transactionStatus", "SUCCESS");
        response.put("bookingToken", billingToken);
        response.put("allocatedTickets", ticketCount);
        response.put("totalCostETB", event.baseTicketPrice * ticketCount);

        logAction("TICKETING_API", "Fan " + fanId + " secured " + ticketCount + " tickets for event: " + event.title);
        return response;
    }

    public void generateICTManagerReport() {
        System.out.println("\n===== ADDIS ABABA STADIUM ICT MANAGEMENT SYSTEM ADMINISTRATIVE SUMMARY =====");
        System.out.println("Total Infrastructure Tracked: " + stadiumRegistry.size());
        System.out.println("Active Scheduled Programs: " + masterSchedule.size());
        System.out.println("\n--- Event Metrics Matrix ---");
        for (ScheduledEvent e : masterSchedule.values()) {
            System.out.printf("Event: %s | Type: %s | Remaining Capacity: %d\n", e.title, e.type, e.ticketsAvailable);
        }
        System.out.println("============================================================================");
    }

    private void logAction(String subsystem, String message) {
        globalAuditLogs.add("[" + LocalDateTime.now() + "][" + subsystem + "] " + message);
    }

    public static void main(String[] args) {
        StadiumManagementSystem centralSystem = new StadiumManagementSystem();

        Stadium aaStadium = new Stadium("ST-01", "Addis Ababa National Stadium", 35000);
        aaStadium.vendors.add(new CommercialVendor("V-10", "Habesha Souvenir Shop", "SHOP", true));
        centralSystem.registerStadium(aaStadium);

        centralSystem.scheduleInstitutionalEvent(new ScheduledEvent("E-201", "Ethiopian Premier League Derby", EventType.SPORTS, LocalDateTime.now().plusDays(10), "ST-01", 150.00, 35000));
        centralSystem.scheduleInstitutionalEvent(new ScheduledEvent("E-202", "Meskel Holiday Celebration Festival", EventType.RELIGIOUS_PROGRAM, LocalDateTime.now().plusDays(30), "ST-01", 0.00, 35000));

        System.out.println("\n[Mobile Client] Attempting ticket transaction allocation...");
        Map<String, Object> fanTxn = centralSystem.processFanTicketBooking("FAN-9921", "E-201", 3);
        System.out.println("[API Web Response]: " + fanTxn);

        centralSystem.generateICTManagerReport();
    }
}
