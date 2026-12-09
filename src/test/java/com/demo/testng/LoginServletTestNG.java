package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class LoginServletTestNG {

    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private AuthService authService;
    private LoginServlet loginServlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        authService = mock(AuthService.class);
        loginServlet = new LoginServlet(authService);
    }

    @Test(groups = {"smoke", "regression"},
          description = "TC_TN_01: Dang nhap hop le luu session va redirect /products")
    public void testTC_TN_01_loginSuccessSavesSessionAndRedirects() throws Exception {
        User admin = new User(1, "admin", "Admin@123", "admin@minishop.vn", "ADMIN", true);
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin@123");
        when(req.getContextPath()).thenReturn("/mini-shop");
        when(req.getSession(true)).thenReturn(session);
        when(authService.login("admin", "Admin@123")).thenReturn(admin);

        loginServlet.doPost(req, resp);

        verify(authService).login("admin", "Admin@123");
        verify(session).setAttribute("currentUser", admin);
        verify(resp).sendRedirect("/mini-shop/products");
    }

    @Test(groups = {"regression"},
          description = "TC_TN_02: Dang nhap that bai (tai khoan khoa hoac sai mat khau) forward ve login.jsp")
    public void testTC_TN_02_loginFailureForwardsToLoginJsp() throws Exception {
        // Case 1: locked user
        when(req.getParameter("username")).thenReturn("lockeduser");
        when(req.getParameter("password")).thenReturn("Lock@123");
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);
        when(authService.login("lockeduser", "Lock@123"))
                .thenThrow(new IllegalStateException("Tai khoan da bi khoa"));

        loginServlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tai khoan da bi khoa");
        verify(req).setAttribute("username", "lockeduser");
        verify(dispatcher).forward(req, resp);
        verify(req, never()).getSession(true);

        // Case 2: wrong password
        setUp();
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("SaiMatKhau");
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);
        when(authService.login("admin", "SaiMatKhau"))
                .thenThrow(new IllegalArgumentException("Mat khau khong chinh xac"));

        loginServlet.doPost(req, resp);

        verify(req).setAttribute("error", "Mat khau khong chinh xac");
        verify(req).setAttribute("username", "admin");
        verify(dispatcher).forward(req, resp);
        verify(req, never()).getSession(true);
    }

    @Test(groups = {"regression"},
          description = "TC_TN_03: Hien thi thong bao dang ky thanh cong khi truy cap /login?registered=true")
    public void testTC_TN_03_doGetWithRegisteredTrueSetsSuccessAndForwards() throws Exception {
        when(req.getParameter("registered")).thenReturn("true");
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        loginServlet.doGet(req, resp);

        verify(req).setAttribute(eq("success"), anyString());
        verify(dispatcher).forward(req, resp);
    }
}
