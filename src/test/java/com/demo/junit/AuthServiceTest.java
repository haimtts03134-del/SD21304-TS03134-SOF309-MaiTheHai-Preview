package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Dang nhap thanh cong voi tai khoan active")
    void testTC_JU_01_loginSuccessWithActiveUser() {
        User user = authService.login("admin", "Admin@123");

        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @ParameterizedTest(name = "TC_JU_02: username={0}, password={1}")
    @MethodSource("provideBlankOrNullCredentials")
    @DisplayName("TC_JU_02: Dang nhap that bai khi username hoac password rong/null")
    void testTC_JU_02_loginFailWhenBlankOrNull(String username, String password) {
        assertThrows(IllegalArgumentException.class, () -> authService.login(username, password));
    }

    static Stream<Arguments> provideBlankOrNullCredentials() {
        return Stream.of(
                Arguments.of("", "Admin@123"),
                Arguments.of(null, "Admin@123"),
                Arguments.of("admin", ""),
                Arguments.of("admin", null)
        );
    }

    @Test
    @DisplayName("TC_JU_03: Dang nhap that bai khi tai khoan bi khoa")
    void testTC_JU_03_loginFailWhenUserLocked() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("lockeduser", "Lock@123")
        );
        assertEquals("Tai khoan da bi khoa", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_04: Dang nhap that bai khi sai mat khau (phan biet hoa/thuong)")
    void testTC_JU_04_loginFailWhenWrongPasswordCaseSensitive() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.login("admin", "admin@123")
        );
        assertEquals("Mat khau khong chinh xac", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_05: Dang ky thanh cong tai gia tri bien hop le")
    void testTC_JU_05_registerSuccessAtValidBoundary() {
        User created = authService.register("user", "user01@fpt.edu.vn", "Abc123", "Abc123");

        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("user", created.getUsername());
        assertEquals("user01@fpt.edu.vn", created.getEmail());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
        assertTrue(DataStore.getInstance().findUserByUsername("user").isPresent());
    }

    @ParameterizedTest(name = "TC_JU_06_register: username={0}, email={1}, pwd={2}, confirm={3}")
    @MethodSource("provideInvalidRegisterInputs")
    @DisplayName("TC_JU_06: Dang ky that bai khi vi pham rang buoc & gia tri bien")
    void testTC_JU_06_registerFailOnConstraintViolation(
            String username, String email, String password, String confirmPassword) {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(username, email, password, confirmPassword)
        );
    }

    static Stream<Arguments> provideInvalidRegisterInputs() {
        String twentyOneChars = "a".repeat(21);
        return Stream.of(
                // username boundaries & duplicates
                Arguments.of("abc", "valid01@fpt.edu.vn", "Abc123", "Abc123"),
                Arguments.of(twentyOneChars, "valid02@fpt.edu.vn", "Abc123", "Abc123"),
                Arguments.of("user@1", "valid03@fpt.edu.vn", "Abc123", "Abc123"),
                Arguments.of("ADMIN", "valid04@fpt.edu.vn", "Abc123", "Abc123"),
                // email format & duplicates
                Arguments.of("validuser1", "abc@", "Abc123", "Abc123"),
                Arguments.of("validuser2", "admin@minishop.vn", "Abc123", "Abc123"),
                // password constraints
                Arguments.of("validuser3", "valid05@fpt.edu.vn", "Abc12", "Abc12"),
                Arguments.of("validuser4", "valid06@fpt.edu.vn", "abcdef1", "abcdef1"),
                Arguments.of("validuser5", "valid07@fpt.edu.vn", "Abcdef", "Abcdef"),
                // confirmPassword mismatch
                Arguments.of("validuser6", "valid08@fpt.edu.vn", "Abc123", "Abc124")
        );
    }

    @ParameterizedTest(name = "TC_JU_06_isValidPassword: password={0}")
    @CsvSource({
            "Abc12",
            "abcdef1",
            "Abcdef",
            "''",
            "Abcdef123456789012345"
    })
    @DisplayName("TC_JU_06: isValidPassword tra ve false voi mat khau khong hop le")
    void testTC_JU_06_isValidPasswordInvalid(String password) {
        assertFalse(authService.isValidPassword(password));
    }
}
