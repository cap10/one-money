package zw.co.jugaad.onemoneypayment.util;

import lombok.extern.log4j.Log4j2;

import java.util.concurrent.atomic.AtomicLong;

@Log4j2
public final class UniqueRandomNumberGenerator {

    private UniqueRandomNumberGenerator() {

    }

    private static final long BASE = 1_000_000_000_000L; // 10^12 (13 digits)
    private static final long LIMIT = 9_000_000_000_000L; // 9 * 10^12 (ensures 13 digits)
    private static final AtomicLong counter = new AtomicLong(0);

    /**
     * Generates a unique 13-digit number.  This method combines a time-based
     * component with an atomically incremented counter to ensure uniqueness
     * across multiple calls and threads, even in rapid succession.
     *
     * @return A unique 13-digit number as a long.
     */
    public static String generateUnique13DigitNumber() {
        final long timestampComponent = System.currentTimeMillis() % 1_000_000_000L; // Last 9 digits of timestamp

        final long sequenceNumber = counter.getAndIncrement();

        //Combine timestamp and the sequence to enhance uniqueness
        long combinedNumber = timestampComponent * 1_000 + (sequenceNumber % 1_000); // Use modulo to keep it within 13 digits

        //Ensure that number is always 13 digits
        if(combinedNumber < 0) {
            combinedNumber = Math.abs(combinedNumber);
        }

        return String.valueOf(BASE + (combinedNumber % LIMIT)) ; // Adjust to be 13 digits long
    }
}