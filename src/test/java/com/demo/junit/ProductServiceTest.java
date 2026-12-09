package com.demo.junit;

import com.demo.model.Product;
import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        productService = new ProductService();
    }

    @Test
    @DisplayName("TC_JU_07: Them moi san pham thanh cong & tu chuan hoa code viet hoa tai bien hop le")
    void testTC_JU_07_createSuccessWithUppercaseCodeAtBoundary() {
        Product created = productService.create("sp005", "Cap", 1000, 0, "Phu kien");

        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("SP005", created.getCode());
        assertEquals("Cap", created.getName());
        assertEquals(1000, created.getPrice(), 0.001);
        assertEquals(0, created.getQuantity());
        assertEquals("Phu kien", created.getCategory());
    }

    @Test
    @DisplayName("TC_JU_08: Them moi san pham that bai khi trung code da ton tai")
    void testTC_JU_08_createFailWhenDuplicateCode() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> productService.create("sp001", "Ban phim moi", 500_000, 10, "Phu kien")
        );
        assertTrue(ex.getMessage().contains("Ma san pham da ton tai"));
    }

    @ParameterizedTest(name = "TC_JU_09: code={0}, name={1}, price={2}, qty={3}, cat={4}")
    @MethodSource("provideInvalidProductInputs")
    @DisplayName("TC_JU_09: Them moi san pham that bai khi vi pham gia tri bien")
    void testTC_JU_09_createFailOnBoundaryViolation(
            String code, String name, double price, int quantity, String category) {
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.create(code, name, price, quantity, category)
        );
    }

    static Stream<Arguments> provideInvalidProductInputs() {
        String longName101 = "A".repeat(101);
        return Stream.of(
                Arguments.of("SP010", "AB", 100_000, 5, "Phu kien"),
                Arguments.of("SP011", longName101, 100_000, 5, "Phu kien"),
                Arguments.of("SP012", "San pham hop le", 0, 5, "Phu kien"),
                Arguments.of("SP013", "San pham hop le", 1_000_000_001.0, 5, "Phu kien"),
                Arguments.of("SP014", "San pham hop le", 100_000, -1, "Phu kien"),
                Arguments.of("SP015", "San pham hop le", 100_000, 10_001, "Phu kien"),
                Arguments.of("", "San pham hop le", 100_000, 5, "Phu kien"),
                Arguments.of("SP016", "San pham hop le", 100_000, 5, "")
        );
    }

    @Test
    @DisplayName("TC_JU_10: Cap nhat san pham thanh cong khi giu nguyen ma cua chinh minh tai bien toi da")
    void testTC_JU_10_updateSuccessKeepingOwnCodeAtMaxBoundary() {
        Product updated = productService.update(
                1, "SP001", "Keychron K2 Pro", 1_000_000_000, 10_000, "Phu kien");

        assertNotNull(updated);
        assertEquals(1, updated.getId());
        assertEquals("SP001", updated.getCode());
        assertEquals("Keychron K2 Pro", updated.getName());
        assertEquals(1_000_000_000, updated.getPrice(), 0.001);
        assertEquals(10_000, updated.getQuantity());
        assertEquals("Phu kien", updated.getCategory());
    }

    @Test
    @DisplayName("TC_JU_11: Tim kiem san pham theo code/name/category khong phan biet hoa/thuong va keyword rong")
    void testTC_JU_11_searchCaseInsensitiveAndEmptyKeyword() {
        List<Product> byCategory = productService.search("phu kien");
        assertEquals(2, byCategory.size());

        List<Product> byCode = productService.search("sp002");
        assertEquals(1, byCode.size());
        assertEquals("SP002", byCode.get(0).getCode());

        List<Product> byName = productService.search("dell");
        assertEquals(1, byName.size());
        assertEquals("SP003", byName.get(0).getCode());

        List<Product> byEmpty = productService.search("");
        assertEquals(4, byEmpty.size());

        List<Product> byNull = productService.search(null);
        assertEquals(4, byNull.size());
    }

    @Test
    @DisplayName("TC_JU_12: Xoa san pham theo ID ton tai va ID khong ton tai")
    void testTC_JU_12_deleteExistingAndNonExistingId() {
        assertTrue(productService.delete(1));
        assertTrue(productService.findById(1).isEmpty());
        assertEquals(3, productService.findAll().size());

        assertFalse(productService.delete(999));
    }
}
