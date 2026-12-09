package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class RegisterServletTestNG {

    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher dispatcher;
    private AuthService authService;
    private RegisterServlet registerServlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);
        authService = mock(AuthService.class);
        registerServlet = new RegisterServlet(authService);
    }

    @Test(groups = {"smoke", "regression"},
          description = "TC_TN_04: Dang ky tai khoan hop le redirect /login?registered=true")
    public void testTC_TN_04_registerSuccessRedirectsToLogin() throws Exception {
        when(req.getParameter("username")).thenReturn("newuser");
        when(req.getParameter("email")).thenReturn("newuser@fpt.edu.vn");
        when(req.getParameter("password")).thenReturn("Pass@123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass@123");
        when(req.getContextPath()).thenReturn("/mini-shop");
        when(authService.register("newuser", "newuser@fpt.edu.vn", "Pass@123", "Pass@123"))
                .thenReturn(new User(4, "newuser", "Pass@123", "newuser@fpt.edu.vn", "USER", true));

        registerServlet.doPost(req, resp);

        verify(authService).register("newuser", "newuser@fpt.edu.vn", "Pass@123", "Pass@123");
        verify(resp).sendRedirect("/mini-shop/login?registered=true");
    }

    @Test(groups = {"regression"},
          description = "TC_TN_05: Dang ky that bai khi du lieu khong hop le forward ve register.jsp")
    public void testTC_TN_05_registerFailureForwardsToRegisterJsp() throws Exception {
        // Case 1: invalid email format
        when(req.getParameter("username")).thenReturn("newuser");
        when(req.getParameter("email")).thenReturn("sai-dinh-dang");
        when(req.getParameter("password")).thenReturn("Pass@123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass@123");
        when(req.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(dispatcher);
        when(authService.register("newuser", "sai-dinh-dang", "Pass@123", "Pass@123"))
                .thenThrow(new IllegalArgumentException("Email khong dung dinh dang"));

        registerServlet.doPost(req, resp);

        verify(req).setAttribute("error", "Email khong dung dinh dang");
        verify(req).setAttribute("username", "newuser");
        verify(req).setAttribute("email", "sai-dinh-dang");
        verify(dispatcher).forward(req, resp);

        // Case 2: confirmPassword mismatch
        setUp();
        when(req.getParameter("username")).thenReturn("newuser");
        when(req.getParameter("email")).thenReturn("newuser@fpt.edu.vn");
        when(req.getParameter("password")).thenReturn("Pass@123");
        when(req.getParameter("confirmPassword")).thenReturn("Mismatch1");
        when(req.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(dispatcher);
        when(authService.register("newuser", "newuser@fpt.edu.vn", "Pass@123", "Mismatch1"))
                .thenThrow(new IllegalArgumentException("Xac nhan mat khau khong khop"));

        registerServlet.doPost(req, resp);

        verify(req).setAttribute("error", "Xac nhan mat khau khong khop");
        verify(req).setAttribute("username", "newuser");
        verify(req).setAttribute("email", "newuser@fpt.edu.vn");
        verify(dispatcher).forward(req, resp);
    }
}
