package com.demo.junit;

import com.demo.service.DiscountService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class DiscountServiceTest {

    private final DiscountService discountService = new DiscountService();

    @ParameterizedTest(name = "TC_JU_13: unitPrice={0}, qty={1}, coupon={2}")
    @CsvSource({
            "0, 1, ''",
            "-50000, 2, ''",
            "100000, 0, ''"
    })
    @DisplayName("TC_JU_13: Tinh gia that bai khi unitPrice <= 0 hoac quantity <= 0")
    void testTC_JU_13_calculateFailWhenInvalidPriceOrQuantity(double unitPrice, int quantity, String couponCode) {
        assertThrows(
                IllegalArgumentException.class,
                () -> discountService.calculateFinalPrice(unitPrice, quantity, couponCode)
        );
    }

    @Test
    @DisplayName("TC_JU_14: Tinh gia khong giam so luong tai bien quantity=1 va quantity=4, khong coupon")
    void testTC_JU_14_noBulkDiscountAtBoundary1And4() {
        assertEquals(100_000, discountService.calculateFinalPrice(100_000, 1, null), 0.001);
        assertEquals(400_000, discountService.calculateFinalPrice(100_000, 4, ""), 0.001);
    }

    @ParameterizedTest(name = "TC_JU_15: unitPrice={0}, qty={1}, expected={3}")
    @CsvSource({
            "100000, 5, '', 475000",
            "100000, 9, '', 855000",
            "100000, 10, '', 900000"
    })
    @DisplayName("TC_JU_15: Tinh gia giam so luong 5% (qty=5, 9) va 10% (qty=10), khong coupon")
    void testTC_JU_15_bulkDiscount5And10Percent(double unitPrice, int quantity, String couponCode, double expected) {
        assertEquals(expected, discountService.calculateFinalPrice(unitPrice, quantity, couponCode), 0.001);
    }

    @Test
    @DisplayName("TC_JU_16: Ap ma SALE10 khi afterBulk >= 500.000 (duoi tran va cham tran 100.000d)")
    void testTC_JU_16_sale10BelowAndAtMaxCap() {
        assertEquals(513_000, discountService.calculateFinalPrice(100_000, 6, "SALE10"), 0.001);
        assertEquals(1_700_000, discountService.calculateFinalPrice(200_000, 10, "SALE10"), 0.001);
    }

    @Test
    @DisplayName("TC_JU_17: Kiem tra dieu kien nguong afterBulk >= 500.000 cua SALE10 va VIP50K (BR-DISC-03)")
    void testTC_JU_17_couponThresholdMustUseAfterBulkPerBR_DISC_03() {
        // subtotal = 500_000, afterBulk = 475_000 < 500_000 => BR-DISC-03: khong giam them
        assertEquals(475_000, discountService.calculateFinalPrice(100_000, 5, "SALE10"), 0.001);
        // subtotal = 600_000, afterBulk = 570_000 >= 500_000 => giam 50_000 => 520_000
        assertEquals(520_000, discountService.calculateFinalPrice(100_000, 6, "VIP50K"), 0.001);
    }

    @Test
    @DisplayName("TC_JU_18: Ap ma giam gia khong hop le")
    void testTC_JU_18_invalidCouponThrowsException() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> discountService.calculateFinalPrice(200_000, 5, "INVALID99")
        );
        assertEquals("Ma giam gia khong hop le: INVALID99", ex.getMessage());
    }
}
