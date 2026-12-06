package put.io.testing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AudiobookPriceCalculatorTest {
    @ParameterizedTest(name = "cena bazowa = {0}, oczekiwana = {1}")
    @CsvSource({"4999, 4999", "5000, 4500", "5001, 4501"})
    void standardCustomerGetsFixedDiscountStartingAtThreshold(long basePrice, long expected) {
        var calculator = new AudiobookPriceCalculator();
        long actual = calculator.calculate(basePrice, LoyaltyLevel.STANDARD, false);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "cena bazowa = {0}, oczekiwana = {1}")
    @CsvSource({"1000, 900", "101, 90"})
    void silverCustomerPaysRoundedDownPriceBelowThreshold(long basePrice, long expected) {
        var calculator = new AudiobookPriceCalculator();
        long actual = calculator.calculate(basePrice, LoyaltyLevel.SILVER, false);
        assertEquals(expected, actual);
    }

    @Test
    void silverCustomerQualifiesForFixedDiscountBasedOnBasePrice() {
        var calculator = new AudiobookPriceCalculator();
        long actual = calculator.calculate(5000, LoyaltyLevel.SILVER, false);
        assertEquals(4000, actual);
    }

    @Test
    void goldCustomerGetsTwentyPercentOffBelowThreshold() {
        var calculator = new AudiobookPriceCalculator();
        long actual = calculator.calculate(1000, LoyaltyLevel.GOLD, false);
        assertEquals(800, actual);
    }

    @Test
    void goldCustomerGetsBothDiscountsAboveThreshold() {
        var calculator = new AudiobookPriceCalculator();
        long actual = calculator.calculate(6000, LoyaltyLevel.GOLD, false);
        assertEquals(4300, actual);
    }

    @Test
    void subscriberPaysZeroForAnOtherwisePaidAudiobook() {
        var calculator = new AudiobookPriceCalculator();
        long actual = calculator.calculate(4999, LoyaltyLevel.STANDARD, true);
        assertEquals(0, actual);
    }

    @ParameterizedTest(name = "cena bazowa = {0}, oczekiwana = {1}")
    @CsvSource({"0, 0", "1000000, 999500"})
    void acceptsBothPriceBounds(long basePrice, long expected) {
        var calculator = new AudiobookPriceCalculator();
        long actual = calculator.calculate(basePrice, LoyaltyLevel.STANDARD, false);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "cena bazowa = {0}, abonament = {1}")
    @CsvSource({"-1, false", "1000001, false", "-1, true", "1000001, true"})
    void rejectsPriceOutsideAllowedRangeRegardlessOfSubscription(long basePrice, boolean subscriber) {
        var calculator = new AudiobookPriceCalculator();
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(basePrice, LoyaltyLevel.STANDARD, subscriber));
    }
}
