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
 * [FirstFilter] 요청/응답 로깅 필터
 *
 * 역할: 모든 요청의 URI, 처리 시간(ms), 응답 코드를 로그로 기록합니다.
 *
 * ★ 핵심 개념
 *  - chain.doFilter()를 기준으로 "앞"은 요청 처리, "뒤"는 응답 처리입니다.
 *  - try-finally를 쓰는 이유: 예외가 발생해도 반드시 응답 로그를 남기기 위해서입니다.
 */
@Slf4j
public class FirstFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  httpRequest  = (HttpServletRequest)  request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String method = httpRequest.getMethod();
        String uri    = httpRequest.getRequestURI();
        long   start  = System.currentTimeMillis();

        log.info("[FirstFilter] ▶ 요청 시작 | {} {} | 시각: {}", method, uri, LocalTime.now());

        try {
            chain.doFilter(request, response); // ← 다음 필터(SecondFilter)로 전달
        } finally {
            long elapsed = System.currentTimeMillis() - start;
            log.info("[FirstFilter] ◀ 응답 완료 | {} {} | status={} | 소요={}ms",
                    method, uri, httpResponse.getStatus(), elapsed);
        }
    }
}
