package io.github.mufengzz.doc;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/")
@Order(2)
@Component
public class DocFilter implements Filter {
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        String realIp = request.getHeader("X-Real-IP");
        if (realIp == null) {
            realIp = request.getHeader("Host");
        }

        String[] hostSplit = realIp.split(":");
        if (hostSplit.length > 0 && hostSplit[0].equals("10")) {
            String requestURI = request.getRequestURI();
            if (requestURI.startsWith("/v3/api-docs") || requestURI.contains("/doc.html") || "/swagger-resources".equals(requestURI)) {
                response.setStatus(404);
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
