package com.invenico.maas.commons.audit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.WebUtils;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    public static final String DEFAULT_MESSAGE_PREFIX = "REQUEST DATA [";
    public static final List<String> EXCLUDED_APIS = Arrays.asList("/api/v1/members/biometrics/verify",
            "/api/v1/members/biometrics/enrol");
    private static final int DEFAULT_MAX_PAYLOAD_LENGTH = 1000;

    private static final List<String> IGNORED_METHOD = Arrays.asList(HttpMethod.OPTIONS.name(), HttpMethod.GET.name());

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if (IGNORED_METHOD.contains(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

//        if (EXCLUDED_APIS.contains(request.getRequestURI())) {
//            filterChain.doFilter(request, response);
//
//            String message = this.createMessage(request, false);
//            log.info(message);
//            return;
//        }

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request, DEFAULT_MAX_PAYLOAD_LENGTH);

        filterChain.doFilter(wrappedRequest, response);

        String message = this.createMessage(wrappedRequest, true);
        log.info(message);
    }


    protected String createMessage(HttpServletRequest request, boolean logPayload) {
        StringBuilder msg = new StringBuilder();
        msg.append(DEFAULT_MESSAGE_PREFIX);
        msg.append(request.getMethod()).append(" ");
        msg.append(request.getRequestURI());

        String queryString = request.getQueryString();
        if (queryString != null) {
            msg.append('?').append(queryString);
        }

        String client = request.getRemoteAddr();
        if (StringUtils.hasLength(client)) {
            msg.append(", client=").append(client);
        }
        HttpSession session = request.getSession(false);
        if (session != null) {
            msg.append(", session=").append(session.getId());
        }
        String user = request.getRemoteUser();
        if (user != null) {
            msg.append(", user=").append(user);
        }

        if (logPayload) {
            String payload = getMessagePayload(request);
            if (payload != null) {
                msg.append(", payload=").append(payload);
            }
        }
        return msg.toString();
    }

    @Nullable
    protected String getMessagePayload(HttpServletRequest request) {
        ContentCachingRequestWrapper wrapper = WebUtils.getNativeRequest(request, ContentCachingRequestWrapper.class);
        if (wrapper != null) {
            byte[] buf = wrapper.getContentAsByteArray();
            if (buf.length > 0) {
                int length = Math.min(buf.length, DEFAULT_MAX_PAYLOAD_LENGTH);

                try {
                    return new String(buf, 0, length, wrapper.getCharacterEncoding());
                } catch (UnsupportedEncodingException var6) {
                    return "[unknown]";
                }
            }
        }

        return null;
    }

}
