package com.hao.servlet;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AjaxFetchServletUnitTest {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;

    private AjaxFetchServlet servlet;
    private StringWriter output;

    @BeforeEach
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        servlet = new AjaxFetchServlet();
        output = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(output));
    }

    @Test
    public void TC015_doGet_writesTextPayloadToResponse() throws Exception {
        System.out.println("[TEST] TC015 - AjaxFetchServlet GET: ghi payload text/JSON mẫu ra response.");

        servlet.doGet(request, response);

        verify(response).setCharacterEncoding("utf-8");
        verify(response).setContentType("text/plain");
        assertTrue(output.toString().contains("Công cha như núi Thái sơn"));
        assertTrue(output.toString().contains("Trần Hửu Hào"));
    }
}