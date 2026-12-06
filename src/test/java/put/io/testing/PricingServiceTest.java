package put.io.testing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PricingServiceTest {
    @Test
    void quotesDiscountedSilverPriceUsingCatalogPrice() {
        PriceCatalog catalog = mock(PriceCatalog.class);
        when(catalog.findPrice("book-42")).thenReturn(6000L);
        var service = new PricingService(catalog, new AudiobookPriceCalculator());

        long price = service.quote("book-42", LoyaltyLevel.SILVER, false);

        assertEquals(4900, price);
        verify(catalog).findPrice("book-42");
    }

    @Test
    void fetchesAndRejectsInvalidCatalogPriceForSubscriber() {
        PriceCatalog catalog = mock(PriceCatalog.class);
        when(catalog.findPrice("book-42")).thenReturn(-1L);
        var service = new PricingService(catalog, new AudiobookPriceCalculator());

        assertThrows(IllegalArgumentException.class,
                () -> service.quote("book-42", LoyaltyLevel.STANDARD, true));
        verify(catalog).findPrice("book-42");
    }

    @Test
    void propagatesSameExceptionThrownByCatalog() {
        PriceCatalog catalog = mock(PriceCatalog.class);
        var failure = new IllegalStateException("Katalog niedostępny");
        when(catalog.findPrice("book-42")).thenThrow(failure);
        var service = new PricingService(catalog, new AudiobookPriceCalculator());

        var thrown = assertThrows(IllegalStateException.class,
                () -> service.quote("book-42", LoyaltyLevel.STANDARD, false));

        assertSame(failure, thrown);
    }
}
