package com.example.study3.bean;


import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

//import javax.validation.constraints.NotEmpty;
//import javax.validation.constraints.NotNull;

/*<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-validation</artifactId>
</dependency>*/
@Setter
@Getter
@ToString
public class BkBean {
    private int no; // primary key

    @NotEmpty(message = "제목 필수 입력")
    private String title;

    @NotEmpty(message = "저자 필수 입력")
    private String author;

    @NotEmpty(message = "출판사 필수 입력")
    private String publisher;
    @NotNull(message = "가격 필수 입력")
    private Integer price;
    @NotEmpty(message = "입고일 필수 입력")
    private String buy;
    @NotEmpty(message = "배송비 필수 입력")
    private String kind;
    @NotEmpty(message = "구입 가능 서점 필수 입력")
    private String bookstore;
    @NotNull(message = "보유수량 필수 입력")
    private Integer count; // Book entity의 변수명과 다르면 에러남, int로 하면 Null값 처리가 안되서 에러난다. Integer로 하자.

    private Integer a;
}
