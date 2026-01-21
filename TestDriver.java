import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

public class TestDriver {

    private static final BigDecimal BD_100 = new BigDecimal("100");
    private static final BigDecimal BD_3600 = new BigDecimal("3600");


    private static final ConcurrentHashMap<Integer, DriverAccount> drivers = new ConcurrentHashMap<>();

    private final LongAdder totalCents  = new LongAdder();
//    private final List<Delivery> deliveries = new ArrayList<>();

    public void addDriver(int driverId, float usdHourlyRate){
        BigDecimal rate  = new BigDecimal(usdHourlyRate);

        DriverAccount driverAccount = new DriverAccount(driverId, rate);
        DriverAccount prev  = drivers.putIfAbsent(driverId, driverAccount);

        if(prev != null){
            throw new RuntimeException("Driver already exists");
        }
    }

    public void recordDelivery(int driverId, Instant startTime, Instant endTime){
        DriverAccount driver = drivers.get(driverId);

        if(driver == null){
            throw new RuntimeException("Driver account not found");
        }

        long seconds = Duration.between(startTime, endTime).toSeconds();

        long deliverInCents = computeDeliveryInCents(driver.hourlyRatePerUSDDollars, seconds);

        driver.driverCents.add(deliverInCents);
        totalCents.add(deliverInCents);

        // Track the delivery for payment purposes
//        deliveries.add(new Delivery(driverId, endTime, deliverInCents, false));
    }

    public static long computeDeliveryInCents(BigDecimal hourlyRatesInUsdPerHour, long seconds){

        if(seconds<=0) return 0;

        BigDecimal cents = hourlyRatesInUsdPerHour
                .multiply(BD_100)
                .multiply(BigDecimal.valueOf(seconds))
                .divide(BD_3600, RoundingMode.HALF_UP);

        return cents.longValueExact();
    }

    public BigDecimal getTotalCost(){
        long cents = totalCents.longValue();
        return BigDecimal.valueOf(cents,2);
    }

    /**
     * Pay all drivers for recorded deliveries which ended up to and including the given time
     * @param payTime the cutoff time for payment (inclusive)
     */
//    public void payUpTo(Instant payTime) {
//        for (Delivery delivery : deliveries) {
//            // Pay if delivery ended at or before payTime and hasn't been paid yet
//            if (!delivery.isPaid && (delivery.endTime.isBefore(payTime) || delivery.endTime.equals(payTime))) {
//                delivery.isPaid = true;
//            }
//        }
//    }

    /**
     * Return the total, aggregated cost of all drivers' deliveries which have not been paid
     * @return the total unpaid amount in dollars
     */
//    public BigDecimal getTotalCostUnpaid() {
//        long unpaidCents = 0;
//        for (Delivery delivery : deliveries) {
//            if (!delivery.isPaid) {
//                unpaidCents += delivery.costInCents;
//            }
//        }
//        return BigDecimal.valueOf(unpaidCents, 2);
//    }


    private static final class DriverAccount
    {
        final int driverId;
        final BigDecimal hourlyRatePerUSDDollars;
        final LongAdder driverCents = new LongAdder();

        DriverAccount(int driverId, BigDecimal hourlyRatePerUSDDollars){
        this.driverId = driverId;
        this.hourlyRatePerUSDDollars = hourlyRatePerUSDDollars;
    }
    }

    /**
     * Represents a single delivery with payment tracking
     */
//    private static class Delivery {
//        final int driverId;
//        final Instant endTime;
//        final long costInCents;
//        boolean isPaid;
//
//        Delivery(int driverId, Instant endTime, long costInCents, boolean isPaid) {
//            this.driverId = driverId;
//            this.endTime = endTime;
//            this.costInCents = costInCents;
//            this.isPaid = isPaid;
//        }
//    }

    public static void main(String[] args) {
        TestDriver testDriver = new TestDriver();

        // Test Case 1: Add drivers
        System.out.println("Test 1: Adding drivers");
        testDriver.addDriver(1, 15.0f);
        testDriver.addDriver(2, 20.0f);
        System.out.println("✓ Drivers added successfully\n");

        // Test Case 2: Record delivery - 1 hour
        System.out.println("Test 2: 1 hour delivery at $15/hour");
        Instant start = Instant.parse("2024-01-01T10:00:00Z");
        Instant end = Instant.parse("2024-01-01T11:00:00Z");
        testDriver.recordDelivery(1, start, end);
        System.out.println("Expected: $15.00, Actual: $" + testDriver.getTotalCost() + "\n");

        // Test Case 3: Record delivery - 30 minutes
        System.out.println("Test 3: 30 minutes delivery at $20/hour");
        start = Instant.parse("2024-01-01T12:00:00Z");
        end = Instant.parse("2024-01-01T12:30:00Z");
        testDriver.recordDelivery(2, start, end);
        System.out.println("Expected: $25.00, Actual: $" + testDriver.getTotalCost() + "\n");

        // Test Case 4: Test computeDeliveryInCents directly
        System.out.println("Test 4: Direct calculation - 2 hours at $10/hour");
        long result = computeDeliveryInCents(new BigDecimal("10.00"), 7200);
        BigDecimal resultInDollars = BigDecimal.valueOf(result, 2);
        System.out.println("Expected: $20.00, Actual: $" + resultInDollars + "\n");

        // Test Case 5: Zero duration
        System.out.println("Test 5: Zero duration delivery");
        result = computeDeliveryInCents(new BigDecimal("15.00"), 0);
        resultInDollars = BigDecimal.valueOf(result, 2);
        System.out.println("Expected: $0.00, Actual: $" + resultInDollars + "\n");

//        // Test Case 6: Check total unpaid before any payment
//        System.out.println("Test 6: Total unpaid before payment");
//        System.out.println("Expected: $25.00, Actual: $" + testDriver.getTotalCostUnpaid() + "\n");
//
//        // Test Case 7: Pay deliveries up to 11:00 AM (only first delivery)
//        System.out.println("Test 7: Pay deliveries up to 11:00 AM");
//        Instant payTime1 = Instant.parse("2024-01-01T11:00:00Z");
//        testDriver.payUpTo(payTime1);
//        System.out.println("Expected unpaid: $10.00, Actual: $" + testDriver.getTotalCostUnpaid() + "\n");
//
//        // Test Case 8: Add another delivery after first payment
//        System.out.println("Test 8: Add another delivery (45 minutes at $15/hour)");
//        start = Instant.parse("2024-01-01T14:00:00Z");
//        end = Instant.parse("2024-01-01T14:45:00Z");
//        testDriver.recordDelivery(1, start, end);
//        System.out.println("Total cost: $" + testDriver.getTotalCost());
//        System.out.println("Expected unpaid: $21.25, Actual: $" + testDriver.getTotalCostUnpaid() + "\n");
//
//        // Test Case 9: Pay all deliveries up to 13:00 (should pay the 12:30 delivery)
//        System.out.println("Test 9: Pay deliveries up to 13:00");
//        Instant payTime2 = Instant.parse("2024-01-01T13:00:00Z");
//        testDriver.payUpTo(payTime2);
//        System.out.println("Expected unpaid: $11.25, Actual: $" + testDriver.getTotalCostUnpaid() + "\n");
//
//        // Test Case 10: Pay all remaining deliveries
//        System.out.println("Test 10: Pay all remaining deliveries");
//        Instant payTime3 = Instant.parse("2024-01-01T15:00:00Z");
//        testDriver.payUpTo(payTime3);
//        System.out.println("Expected unpaid: $0.00, Actual: $" + testDriver.getTotalCostUnpaid() + "\n");
//
//        // Test Case 11: Verify total cost remains unchanged after payments
//        System.out.println("Test 11: Verify total cost remains unchanged");
//        System.out.println("Final total cost: $" + testDriver.getTotalCost());
//        System.out.println("Final unpaid: $" + testDriver.getTotalCostUnpaid());
    }

}
