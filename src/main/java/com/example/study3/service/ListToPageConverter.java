/*
package com.example.study3.service;

import org.hibernate.query.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public class ListToPageConverter {
    public static <T> Page<T> convertListToPage(List<T> list, int pageNumber, int pageSize) {
        // 전체 데이터 개수
        long totalElements = list.size();

        // 페이지 요청 객체 생성
        Pageable pageable = PageRequest.of(pageNumber, pageSize);

        // List를 Page로 변환
        int start = Math.min((int) pageable.getOffset(), list.size());
        int end = Math.min((start + pageable.getPageSize()), list.size());
        List<T> pageContent = list.subList(start, end);

        return new PageImpl<>(pageContent, pageable, totalElements);
    }
}
*/
