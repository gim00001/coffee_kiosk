package com.example.security.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.LocalTime;

/**
 * [SecondFilter] 키오스크 운영시간 체크 필터
 *
 * 역할: POST /order 요청은 운영시간(07:00~22:00)에만 허용합니다.
 *       운영시간 외에는 Controller까지 도달하지 않고 필터에서 바로 차단합니다.
 *
 * ★ 핵심 개념
 *  - chain.doFilter()를 "호출하지 않으면" 요청이 더 이상 진행되지 않습니다.
 *  - 직접 response에 쓰면 Controller 없이도 응답을 내려줄 수 있습니다.
 */
@Slf4j
public class SecondFilter implements Filter {

    private static final LocalTime OPEN  = LocalTime.of(7, 0);
    private static final LocalTime CLOSE = LocalTime.of(22, 0);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  httpRequest  = (HttpServletRequest)  request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        boolean isOrderRequest = "POST".equalsIgnoreCase(httpRequest.getMethod())
                && httpRequest.getRequestURI().startsWith("/order");

        if (isOrderRequest) {
            LocalTime now        = LocalTime.now();
            boolean   isOpen     = now.isAfter(OPEN) && now.isBefore(CLOSE);

            if (!isOpen) {
                log.warn("[SecondFilter] 운영시간 외 주문 차단! 현재={}", now);

                httpResponse.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);  // 503
                httpResponse.setContentType("application/json;charset=UTF-8");
                httpResponse.getWriter().write(
                        "{\"error\":\"키오스크 운영시간이 아닙니다. 운영시간: 07:00 ~ 22:00\"}"
                );
                return; // ← chain.doFilter() 미호출 → 요청 차단!
            }

            log.info("[SecondFilter] 운영시간 확인 통과. 현재={}", now);
        }

        chain.doFilter(request, response); // ← Controller로 전달
    }
}
