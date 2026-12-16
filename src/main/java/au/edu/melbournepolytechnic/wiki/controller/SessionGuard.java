package au.edu.melbournepolytechnic.wiki.controller;

import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.UUID;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SessionGuard implements WebMvcConfigurer, HandlerInterceptor {
    public static final String USER = "administrator";

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).excludePathPatterns("/css/**", "/js/**", "/images/**", "/error");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession();
        // Guard both read and write handlers, including direct requests without a browser menu.
        boolean restricted = request.getRequestURI().startsWith("/admin") || handler instanceof HandlerMethod action && action.getBeanType() == AdminController.class;
        if (restricted && session.getAttribute(USER) == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        if (session.getAttribute("formKey") == null) {
            session.setAttribute("formKey", UUID.randomUUID().toString());
        }
        if ("POST".equals(request.getMethod())
                && !session.getAttribute("formKey").equals(request.getParameter("formKey"))) {
            response.sendError(403);
            return false;
        }
        return true;
    }
}
