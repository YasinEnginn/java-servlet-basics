package com.example.servletdemo;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

// Ref: 02-Servlet-Basics.pdf, p.20-21 - annotation-based URL mapping.
// Ref: 02-Servlet-Basics.pdf, p.22-23 - the same servlet is also mapped in web.xml.
@WebServlet("/user-info-annotated")
public class UserInfoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String FORM_TITLE = "User Information Form";
    private static final String RESPONSE_TITLE = "Web Site Form Response";
    private static final String NOT_PROVIDED = "Not provided";
    private static final String TEXT_VIEW = "text";
    private static final String RESPONSE_HEADER_VALUE = "Servlet Basics PDF Demo";

    // Ref: 02-Servlet-Basics.pdf, p.26 - init runs once when the servlet is first loaded.
    @Override
    public void init() throws ServletException {
        log("UserInfoServlet initialized.");
    }

    // Ref: 02-Servlet-Basics.pdf, p.30 - main servlet work belongs in doGet or doPost.
    // Ref: 02-Servlet-Basics.pdf, p.27 - we intentionally do not override service.
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        configureBaseResponse(response);
        log("Handling " + request.getMethod() + " " + request.getRequestURI()
                + " with view=" + valueOrDefault(request.getParameter("view")));

        if (!hasSubmittedData(request)) {
            response.setContentType("text/html; charset=UTF-8");
            PrintWriter out = response.getWriter();
            renderForm(request, out);
            return;
        }

        if (wantsPlainText(request)) {
            response.setContentType("text/plain; charset=UTF-8");
            PrintWriter out = response.getWriter();
            renderPlainTextResponse(request, out);
            return;
        }

        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();
        renderHtmlResponse(request, out);
    }

    // Ref: 02-Servlet-Basics.pdf, p.27 - doPost can delegate to doGet when the output is shared.
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        doGet(request, response);
    }

    // Ref: 02-Servlet-Basics.pdf, p.26 - destroy is called when the servlet instance is removed.
    @Override
    public void destroy() {
        log("UserInfoServlet destroyed.");
    }

    private void configureBaseResponse(HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_OK);
        // Ref: 02-Servlet-Basics.pdf, p.6 - response headers and status are part of servlet output too.
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("X-Servlet-Demo", RESPONSE_HEADER_VALUE);
    }

    private void renderForm(HttpServletRequest request, PrintWriter out) {
        String action = request.getContextPath() + request.getServletPath();
        String xmlUrl = request.getContextPath() + "/user-info";
        String annotationUrl = request.getContextPath() + "/user-info-annotated";

        out.println(ServletUtilities.pageStart(FORM_TITLE));
        out.println(ServletUtilities.cardStart(null));
        out.println("    <h1>" + FORM_TITLE + "</h1>");
        out.println("    <p class=\"muted\">This servlet combines the PDF topics in one example: plain text, HTML, helper classes, URL mapping, lifecycle, headers, and debugging logs.</p>");
        out.println("    <ul>");
        out.print(ServletUtilities.listItem("web.xml URL", xmlUrl, NOT_PROVIDED));
        out.print(ServletUtilities.listItem("@WebServlet URL", annotationUrl, NOT_PROVIDED));
        out.print(ServletUtilities.listItem("Current action URL", action, NOT_PROVIDED));
        out.println("    </ul>");
        out.println("    <form method=\"post\" action=\"" + ServletUtilities.escapeHtml(action) + "\">");
        out.println("      <label for=\"fullName\">Full Name</label>");
        out.println("      <input id=\"fullName\" name=\"fullName\" type=\"text\" placeholder=\"Ada Lovelace\"/>");
        out.println("      <label for=\"email\">Email</label>");
        out.println("      <input id=\"email\" name=\"email\" type=\"email\" placeholder=\"someone@example.com\"/>");
        out.println("      <label for=\"favoriteLanguage\">Favorite Language</label>");
        out.println("      <input id=\"favoriteLanguage\" name=\"favoriteLanguage\" type=\"text\" placeholder=\"Java\"/>");
        out.println("      <label for=\"about\">About</label>");
        out.println("      <textarea id=\"about\" name=\"about\" rows=\"5\" placeholder=\"Tell us a little about yourself.\"></textarea>");
        out.println("      <div class=\"button-row\">");
        out.println("        <button type=\"submit\">Send HTML Response</button>");
        out.println("        <button class=\"secondary\" type=\"submit\" name=\"view\" value=\"text\">Send Plain Text Response</button>");
        out.println("      </div>");
        out.println("    </form>");
        out.println(ServletUtilities.cardEnd());

        out.println(ServletUtilities.cardStart("PDF Concepts Included"));
        out.println("    <ul>");
        out.print(ServletUtilities.listItem("Simple servlet output", "Plain text mode is available from the second submit button.", NOT_PROVIDED));
        out.print(ServletUtilities.listItem("HTML generation", "The default response renders a complete HTML page.", NOT_PROVIDED));
        out.print(ServletUtilities.listItem("Helper classes", "ServletUtilities centralizes repeated markup.", NOT_PROVIDED));
        out.print(ServletUtilities.listItem("Lifecycle", "init and destroy are implemented in this servlet.", NOT_PROVIDED));
        out.print(ServletUtilities.listItem("Debugging", "The servlet writes request information with log(...).", NOT_PROVIDED));
        out.println("    </ul>");
        out.println(ServletUtilities.cardEnd());
        out.println(ServletUtilities.pageEnd());
    }

    private void renderHtmlResponse(HttpServletRequest request, PrintWriter out) {
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String favoriteLanguage = request.getParameter("favoriteLanguage");
        String about = request.getParameter("about");
        String action = request.getContextPath() + request.getServletPath();

        out.println(ServletUtilities.pageStart(RESPONSE_TITLE));
        out.println(ServletUtilities.cardStart(null));
        out.println("    <h1>" + RESPONSE_TITLE + "</h1>");
        out.println("    <p>Your information was received.</p>");
        out.println(ServletUtilities.cardEnd());

        out.println(ServletUtilities.cardStart("Submitted Data"));
        out.println("    <ul>");
        out.print(ServletUtilities.listItem("Full name", fullName, NOT_PROVIDED));
        out.print(ServletUtilities.listItem("Email", email, NOT_PROVIDED));
        out.print(ServletUtilities.listItem("Favorite language", favoriteLanguage, NOT_PROVIDED));
        out.print(ServletUtilities.listItem("About", about, NOT_PROVIDED));
        out.println("    </ul>");
        out.println(ServletUtilities.cardEnd());

        out.println(ServletUtilities.cardStart("Request Details"));
        out.println("    <ul>");
        // Ref: 02-Servlet-Basics.pdf, p.6 - servlets can read explicit form data and implicit request headers.
        out.print(ServletUtilities.listItem("HTTP method", request.getMethod(), NOT_PROVIDED));
        out.print(ServletUtilities.listItem("Request URI", request.getRequestURI(), NOT_PROVIDED));
        out.print(ServletUtilities.listItem("Protocol", request.getProtocol(), NOT_PROVIDED));
        out.print(ServletUtilities.listItem("Remote address", request.getRemoteAddr(), NOT_PROVIDED));
        out.print(ServletUtilities.listItem("Query string", request.getQueryString(), NOT_PROVIDED));
        out.println("    </ul>");
        out.println(ServletUtilities.cardEnd());

        out.println(ServletUtilities.cardStart("Implicit Request Headers"));
        renderHeadersTable(request, out);
        out.println(ServletUtilities.cardEnd());

        out.println(ServletUtilities.cardStart("Response Metadata"));
        out.println("    <ul>");
        out.print(ServletUtilities.listItem("Content-Type", "text/html; charset=UTF-8", NOT_PROVIDED));
        out.print(ServletUtilities.listItem("HTTP status", String.valueOf(HttpServletResponse.SC_OK), NOT_PROVIDED));
        out.print(ServletUtilities.listItem("Cache-Control", "no-store", NOT_PROVIDED));
        out.print(ServletUtilities.listItem("Custom header", "X-Servlet-Demo: " + RESPONSE_HEADER_VALUE, NOT_PROVIDED));
        out.println("    </ul>");
        out.println(ServletUtilities.cardEnd());

        out.println(ServletUtilities.cardStart("Lifecycle and Debugging Notes"));
        out.println("    <ul>");
        out.print(ServletUtilities.listItem("init", "Runs once when the servlet is first loaded.", NOT_PROVIDED));
        out.print(ServletUtilities.listItem("doGet / doPost", "The servlet handles both request types and doPost delegates to doGet.", NOT_PROVIDED));
        out.print(ServletUtilities.listItem("destroy", "Runs when the servlet instance is removed by the container.", NOT_PROVIDED));
        out.print(ServletUtilities.listItem("log(...)", "Each request writes a short trace message to the server log.", NOT_PROVIDED));
        out.print(ServletUtilities.listItem("service", "Left untouched, matching the PDF recommendation.", NOT_PROVIDED));
        out.println("    </ul>");
        out.println(ServletUtilities.cardEnd());

        out.println(ServletUtilities.cardStart("Try Another Response"));
        out.println("    <p><a href=\"" + ServletUtilities.escapeHtml(action) + "\">Submit another response</a></p>");
        out.println(ServletUtilities.cardEnd());
        out.println(ServletUtilities.pageEnd());
    }

    private void renderPlainTextResponse(HttpServletRequest request, PrintWriter out) {
        out.println("Web Site Form Response");
        out.println("======================");
        out.println("Your information was received.");
        out.println();
        out.println("Submitted Data");
        out.println("--------------");
        out.println("Full name: " + valueOrDefault(request.getParameter("fullName")));
        out.println("Email: " + valueOrDefault(request.getParameter("email")));
        out.println("Favorite language: " + valueOrDefault(request.getParameter("favoriteLanguage")));
        out.println("About: " + valueOrDefault(request.getParameter("about")));
        out.println();
        out.println("Request Details");
        out.println("---------------");
        out.println("HTTP method: " + valueOrDefault(request.getMethod()));
        out.println("Request URI: " + valueOrDefault(request.getRequestURI()));
        out.println("User-Agent: " + valueOrDefault(request.getHeader("User-Agent")));
        out.println("Cache-Control: no-store");
        out.println("X-Servlet-Demo: " + RESPONSE_HEADER_VALUE);
    }

    private void renderHeadersTable(HttpServletRequest request, PrintWriter out) {
        Enumeration<String> headerNames = request.getHeaderNames();

        out.println("    <table>");
        out.println("      <thead>");
        out.println("        <tr><th>Header Name</th><th>Value</th></tr>");
        out.println("      </thead>");
        out.println("      <tbody>");

        if (headerNames == null || !headerNames.hasMoreElements()) {
            out.print(ServletUtilities.tableRow("No headers", NOT_PROVIDED, NOT_PROVIDED));
        } else {
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                out.print(ServletUtilities.tableRow(headerName, request.getHeader(headerName), NOT_PROVIDED));
            }
        }

        out.println("      </tbody>");
        out.println("    </table>");
    }

    private boolean hasSubmittedData(HttpServletRequest request) {
        return request.getParameter("fullName") != null
                || request.getParameter("email") != null
                || request.getParameter("favoriteLanguage") != null
                || request.getParameter("about") != null;
    }

    private boolean wantsPlainText(HttpServletRequest request) {
        return TEXT_VIEW.equalsIgnoreCase(request.getParameter("view"));
    }

    private String valueOrDefault(String value) {
        if (value == null || value.trim().isEmpty()) {
            return NOT_PROVIDED;
        }
        return value.trim();
    }
}
