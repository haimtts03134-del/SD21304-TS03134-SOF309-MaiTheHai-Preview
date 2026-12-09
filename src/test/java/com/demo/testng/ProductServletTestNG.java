package com.demo.testng;

import com.demo.model.Product;
import com.demo.model.User;
import com.demo.service.ProductService;
import com.demo.servlet.ProductServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ProductServletTestNG {

    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private ProductService productService;
    private ProductServlet productServlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        productService = mock(ProductService.class);
        productServlet = new ProductServlet(productService);
    }

    private void mockAuthenticatedSession() {
        User user = new User(1, "admin", "Admin@123", "admin@minishop.vn", "ADMIN", true);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(user);
    }

    @Test(groups = {"smoke", "regression"},
          description = "TC_TN_06: Truy cap GET /products khi chua dang nhap bi chuyen huong ve /login")
    public void testTC_TN_06_doGetUnauthenticatedRedirectsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getContextPath()).thenReturn("/mini-shop");

        productServlet.doGet(req, resp);

        verify(resp).sendRedirect("/mini-shop/login");
        verifyNoInteractions(productService);
    }

    @Test(groups = {"smoke", "regression"},
          description = "TC_TN_07: Truy cap GET /products khi da dang nhap kem tu khoa tim kiem")
    public void testTC_TN_07_doGetAuthenticatedSearchesProducts() throws Exception {
        mockAuthenticatedSession();
        List<Product> filtered = List.of(
                new Product(1, "SP001", "Ban phim co Keychron K2", 1_850_000, 15, "Phu kien")
        );
        when(req.getParameter("keyword")).thenReturn("Phu kien");
        when(productService.search("Phu kien")).thenReturn(filtered);
        when(req.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);

        productServlet.doGet(req, resp);

        verify(productService).search("Phu kien");
        verify(req).setAttribute("products", filtered);
        verify(req).setAttribute("keyword", "Phu kien");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"},
          description = "TC_TN_08: Gui POST /products khi chua dang nhap phai bi chan ve /login (BR-PROD-01)")
    public void testTC_TN_08_doPostUnauthenticatedMustRedirectToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getContextPath()).thenReturn("/mini-shop");
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("SP099");
        when(req.getParameter("name")).thenReturn("San pham test");
        when(req.getParameter("price")).thenReturn("100000");
        when(req.getParameter("quantity")).thenReturn("5");
        when(req.getParameter("category")).thenReturn("Phu kien");
        when(req.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);

        productServlet.doPost(req, resp);

        verify(resp).sendRedirect("/mini-shop/login");
        verifyNoInteractions(productService);
    }

    @Test(groups = {"regression"},
          description = "TC_TN_09: Gui POST /products khi da dang nhap (them moi hop le & loi dinh dang so)")
    public void testTC_TN_09_doPostAuthenticatedCreateAndNumberFormatError() throws Exception {
        // Case 1: valid create
        mockAuthenticatedSession();
        List<Product> allProducts = List.of(
                new Product(5, "SP099", "Cap USB-C", 150_000, 10, "Phu kien")
        );
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("SP099");
        when(req.getParameter("name")).thenReturn("Cap USB-C");
        when(req.getParameter("price")).thenReturn("150000");
        when(req.getParameter("quantity")).thenReturn("10");
        when(req.getParameter("category")).thenReturn("Phu kien");
        when(productService.findAll()).thenReturn(allProducts);
        when(req.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);

        productServlet.doPost(req, resp);

        verify(productService).create("SP099", "Cap USB-C", 150_000.0, 10, "Phu kien");
        verify(req).setAttribute(eq("success"), anyString());
        verify(req).setAttribute("products", allProducts);
        verify(dispatcher).forward(req, resp);

        // Case 2: invalid number format
        setUp();
        mockAuthenticatedSession();
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("SP099");
        when(req.getParameter("name")).thenReturn("Cap USB-C");
        when(req.getParameter("price")).thenReturn("abc");
        when(req.getParameter("quantity")).thenReturn("10");
        when(req.getParameter("category")).thenReturn("Phu kien");
        when(productService.findAll()).thenReturn(allProducts);
        when(req.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);

        productServlet.doPost(req, resp);

        verify(productService, never()).create(anyString(), anyString(), anyDouble(), anyInt(), anyString());
        verify(req).setAttribute(eq("error"), anyString());
        verify(req).setAttribute("products", allProducts);
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"},
          description = "TC_TN_10: Xu ly xoa san pham qua GET /products?action=delete (ID ton tai & khong ton tai)")
    public void testTC_TN_10_doGetDeleteExistingAndNonExistingId() throws Exception {
        // Case 1: existing ID = 1
        mockAuthenticatedSession();
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("1");
        when(productService.delete(1)).thenReturn(true);
        when(productService.search(null)).thenReturn(List.of());
        when(req.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);

        productServlet.doGet(req, resp);

        verify(productService).delete(1);
        verify(req).setAttribute(eq("success"), anyString());
        verify(dispatcher).forward(req, resp);

        // Case 2: non-existing ID = 999
        setUp();
        mockAuthenticatedSession();
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("999");
        when(productService.delete(999)).thenReturn(false);
        when(productService.search(null)).thenReturn(List.of());
        when(req.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);

        productServlet.doGet(req, resp);

        verify(productService).delete(999);
        verify(req).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(req, resp);
    }
}
