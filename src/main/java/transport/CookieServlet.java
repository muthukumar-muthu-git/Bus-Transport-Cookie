
package transport;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.net.URLDecoder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/CookieServlet")
public class CookieServlet extends HttpServlet {

    private String safe(String s) {
        return s == null ? "" : s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String name = request.getParameter("name");

        if (name == null || name.trim().isEmpty()) {
            response.sendRedirect("name.html");
            return;
        }

        Cookie cookie = new Cookie("passengerName",
                URLEncoder.encode(name.trim(), "UTF-8"));

        cookie.setMaxAge(60 * 60 * 24 * 7);
        cookie.setHttpOnly(true);

        response.addCookie(cookie);

        display(response, name, "Passenger Name Saved Successfully!");
    }

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String name = null;

        Cookie[] cookies = request.getCookies();

        if (cookies != null) {

            for (Cookie c : cookies) {

                if (c.getName().equals("passengerName")) {

                    name = URLDecoder.decode(
                            c.getValue(), "UTF-8");

                    break;
                }
            }
        }

        if (name != null) {
            display(response, name, "Welcome Back!");
        } else {
            display(response, "Guest", "New Passenger");
        }
    }

    private void display(HttpServletResponse response,
            String name, String message)
            throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        out.println("<html><head>");
        out.println("<title>Bus Passenger Details</title>");

        out.println("<style>");
        out.println("body{font-family:Arial;"
                + "background:#dbeafe;}");

        out.println(".box{max-width:400px;"
                + "margin:60px auto;background:white;"
                + "padding:30px;border-radius:15px;"
                + "text-align:center;}");

        out.println("h2{color:green;}");

        out.println("a{display:block;background:#243b55;"
                + "color:white;padding:12px;"
                + "margin:15px;text-decoration:none;"
                + "border-radius:5px;}");

        out.println("footer{background:#243b55;"
                + "color:white;padding:15px;"
                + "border-radius:5px;font-size:13px;}");

        out.println("</style></head><body>");

        out.println("<div class='box'>");

        out.println("<h2>" + message + "</h2>");

        out.println("<h3>Passenger Name: "
                + safe(name) + "</h3>");

        out.println("<p>Bus Transport Cookie Tracking</p>");

        out.println("<a href='CookieServlet'>Visit Again</a>");

        out.println("<a href='name.html'>Home</a>");

        out.println("<footer>");

        out.println("Register Number: XXXXX33");

        out.println("<br>Server Time: "
                + new java.util.Date());

        out.println("</footer>");

        out.println("</div></body></html>");

        out.close();
    }
}
