package com.example.security.config;

import com.example.security.filter.FirstFilter;
import com.example.security.filter.SecondFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * [FilterConfiguration] 필터 Bean 등록
 *
 * ★ 왜 @Component 대신 FilterRegistrationBean을 쓰나요?
 *  - 필터 적용 순서(Order)와 URL 패턴을 명시적으로 지정할 수 있기 때문입니다.
 *  - @Component만 쓰면 순서 보장이 어렵고, 특정 URL에만 적용하기도 어렵습니다.
 *
 * 실행 순서: FirstFilter(1) → SecondFilter(2) → Controller
 */
@Configuration
public class FilterConfiguration {

    /**
     * FirstFilter: 모든 요청에 대해 로깅
     * - urlPatterns: "/*" → 전체 URL 적용
     * - order: 1 → 가장 먼저 실행
     */
    @Bean
    public FilterRegistrationBean<FirstFilter> firstFilter() {
        FilterRegistrationBean<FirstFilter> bean = new FilterRegistrationBean<>();
        bean.setFilter(new FirstFilter());
        bean.addUrlPatterns("/*");   // 모든 요청에 적용
        bean.setOrder(1);            // 실행 순서 1번
        bean.setName("FirstFilter");
        return bean;
    }

    /**
     * SecondFilter: 주문 요청(/order**)에 대해 운영시간 체크
     * - urlPatterns: "/order/*" → 주문 관련 URL에만 적용
     * - order: 2 → FirstFilter 다음에 실행
     */
    @Bean
    public FilterRegistrationBean<SecondFilter> secondFilter() {
        FilterRegistrationBean<SecondFilter> bean = new FilterRegistrationBean<>();
        bean.setFilter(new SecondFilter());
        bean.addUrlPatterns("/*");   // 전체 적용 후 내부에서 URI 분기
        bean.setOrder(2);            // 실행 순서 2번
        bean.setName("SecondFilter");
        return bean;
    }
}
