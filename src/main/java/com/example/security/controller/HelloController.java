package com.example.security.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * [HelloController] 필터 동작 확인용 컨트롤러
 *
 * 엔드포인트:
 *  - GET  /hello          → 필터 통과 확인용
 *  - GET  /menu           → 커피 메뉴 목록
 *  - POST /order          → 주문 (SecondFilter 운영시간 체크 대상)
 */
@Slf4j
@RestController
public class HelloController {

    // ----------------------------------------------------------------
    // GET /hello  — 필터가 제대로 동작하는지 확인하는 기본 엔드포인트
    // ----------------------------------------------------------------
    @GetMapping("/hello")
    public Map<String, String> hello() {
        log.info("[HelloController] /hello 도달");
        return Map.of(
                "message", "안녕하세요! 커피 키오스크입니다 ☕",
                "status",  "필터를 모두 통과했습니다"
        );
    }

    // ----------------------------------------------------------------
    // GET /menu  — 커피 메뉴 목록 반환
    // ----------------------------------------------------------------
    @GetMapping("/menu")
    public Map<String, Object> menu() {
        log.info("[HelloController] /menu 도달");

        List<Map<String, Object>> items = List.of(
                menuItem("AMERICANO",        "아메리카노",    4000),
                menuItem("LATTE",            "카페라떼",      4500),
                menuItem("CAPPUCCINO",       "카푸치노",      5000),
                menuItem("VANILLA_LATTE",    "바닐라라떼",    5500),
                menuItem("COLD_BREW",        "콜드브루",      5000),
                menuItem("CARAMEL_MACCHIATO","카라멜마끼아또", 5500)
        );
        return Map.of("menus", items);
    }

    // ----------------------------------------------------------------
    // POST /order  — 주문 (SecondFilter가 운영시간 외 차단)
    // ----------------------------------------------------------------
    @PostMapping("/order")
    public Map<String, Object> order(@RequestBody Map<String, Object> body) {
        log.info("[HelloController] /order 도달 | body={}", body);

        String menuName = (String) body.getOrDefault("menu", "AMERICANO");
        int    qty      = (int)    body.getOrDefault("quantity", 1);

        return Map.of(
                "message",  "주문이 완료되었습니다! ☕",
                "menu",     menuName,
                "quantity", qty,
                "orderId",  "ORD-" + System.currentTimeMillis()
        );
    }

    // ----------------------------------------------------------------
    private Map<String, Object> menuItem(String name, String displayName, int price) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name",        name);
        item.put("displayName", displayName);
        item.put("price",       price);
        return item;
    }
}
