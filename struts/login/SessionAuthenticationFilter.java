package struts.login;

import java.io.IOException;
import java.util.HashMap;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class SessionAuthenticationFilter implements Filter
{
    public void init(FilterConfig filterConfig) throws ServletException
    {
    }

    public void doFilter(ServletRequest servletRequest,
                         ServletResponse servletResponse,
                         FilterChain filterChain)
            throws IOException, ServletException
    {
        HttpServletRequest request = (HttpServletRequest)servletRequest;
        HttpServletResponse response = (HttpServletResponse)servletResponse;
        String contextPath = request.getContextPath();
        String requestUri = request.getRequestURI();

        if(isPublicRequest(requestUri, contextPath)){
            filterChain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        if(isAuthenticatedSession(session)){
            filterChain.doFilter(request, response);
            return;
        }

        response.sendRedirect(contextPath + "/jsp/login.jsp");
    }

    public void destroy()
    {
    }

    private boolean isPublicRequest(String requestUri, String contextPath)
    {
        if(requestUri == null){
            return false;
        }

        if(requestUri.equals(contextPath + "/")
                || requestUri.equals(contextPath + "/jsp/login.jsp")
                || requestUri.equals(contextPath + "/jsp/error.jsp")
                || requestUri.equals(contextPath + "/ValidatedLogin.do")
                || requestUri.equals(contextPath + "/Logout.do")){
            return true;
        }

        if(requestUri.startsWith(contextPath + "/html/")){
            return true;
        }

        return false;
    }

    private boolean isAuthenticatedSession(HttpSession session)
    {
        if(session == null){
            return false;
        }

        Object userObject = session.getAttribute("user");
        if(!(userObject instanceof HashMap)){
            return false;
        }

        HashMap user = (HashMap)userObject;
        Object userId = user.get("UId");
        Object level = user.get("lvl");

        return userId != null
                && userId.toString().length() > 0
                && !"null".equalsIgnoreCase(userId.toString())
                && level != null
                && !"null".equalsIgnoreCase(level.toString());
    }
}
