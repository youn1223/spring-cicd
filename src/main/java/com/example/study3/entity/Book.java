package com.example.study3.entity;

import com.example.study3.bean.BkBean;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.modelmapper.ModelMapper;

//import javax.persistence.*;

@Entity
@Table(name="book")
@Setter // 여기도 setter가 있어야 입력한 내용으로 삽입된다. 없으면 null로 들어간다.
@Getter
@ToString
public class Book {
    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY) // AUTO는 에러
//    윗줄은 시퀀스 이름이 존재하지 않는다.
//    @Entity예제에서는 증가하는 숫자를 bean에 직접 넣었다. 그때에는 @GeneratedValue 필요없지만
//    지금처럼 자동으로 증가하게 하려면 @GeneratedValue 필요함
//    윗줄은 권장되는 방식은 아니다. 12C이상에도 권장하지 않는다.

//    아래 코드를 권장한다. 위의 코드는 IDENTITY 전략이고, 아래코드는 SEQUENCE전략이다.
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "book_seq_gen")
    @SequenceGenerator(
            name = "book_seq_gen", // 이줄은 JPA 내부에서 사용할 시퀀스 생성기 이름으로 위의 generator와 일치해야한다.
            sequenceName = "BOOK_SEQ",  // Oracle 시퀀스 이름
            allocationSize = 1
    )
// spring.jpa.hibernate.ddl-auto=create 와
// entity에 @SequenceGenerator가 있으면 BOOK_SEQ 시퀀스도 자동 생성된다. 아래와 비슷하게..
//CREATE SEQUENCE BOOK_SEQ
//    START WITH 1
//    INCREMENT BY 1
//    NOCACHE
//    NOCYCLE;


    // IDENTITY와 AUTO의 차이는 뭐지?

//    sequence가 1씩 증가하지 않으면  아래처럼 해보자.
//        @SequenceGenerator(
//                name = "MEMBER_SEQ_GENERATOR2",
//                sequenceName = "MEMBER_SEQ2",
//                initialValue = 1,
//                allocationSize = 1
//        )
//        @Id
//        @GeneratedValue(
//                strategy = GenerationType.SEQUENCE,
//                generator = "MEMBER_SEQ_GENERATOR2"
//        )
//        private int num;
//        spring.jpa.properties.hibernate.id.new_generator_mappings=false
    
    //@Column(name = "book_id")
    private int no; // primary key
    private String title;
    private String author;
    private String publisher;
    private Integer price;
    private String buy;
    private String kind;
    private String bookstore;
    private Integer count; //  int로 하면 Null값 처리가 안되서 에러난다. Integer로 하자.

    /*아래코드(new ModelMapper();)는 dependency가 필요하다.
    아래 dependency는 start.spring.io (Spring Initializr)에서는 ModelMapper를 검색해서 추가할 수 없습니다.
	그 이유는 start.spring.io가 **스프링 진영에서 공식적으로 관리하고 지원하는 라이브러리(Spring Boot Starter 등)**들만 리스트에 올려두기 때문입니다.
	ModelMapper는 외부 오픈소스 라이브러리라 목록에 나오지 않습니다.

    <dependency>
        <groupId>org.modelmapper</groupId>
        <artifactId>modelmapper</artifactId>
        <version>2.3.9</version>
    </dependency>
    ModelMapper는 언제 사용하나? 맨 아래 읽기!
    */

    private static ModelMapper modelMapper = new ModelMapper();

    public static Book beanToEntity(BkBean bookBean) {
        Book book = modelMapper.map(bookBean, Book.class);
        /*modelMapper.map 메서드는
        **소스 객체(Source object)**의 데이터를 **타겟 객체(Target object)**로 복사합니다.
        이때, 소스 객체의 필드 값과 타겟 객체의 필드 값이 동일한 이름과 타입을 가질 경우 자동으로 매핑됩니다.*/
        return book;
    }

}
/*
ModelMapper는 언제 사용하나?
ModelMapper는 한마디로 "데이터를 옮겨 담는 자동 펌프" 같은 역할을 합니다.

주로 자바 개발을 하다 보면 똑같은 데이터를 담고 있는 **Entity(DB용 객체)**와 DTO(화면 전달용 객체) 사이에서 값을 복사해야 할 일이 정말 많은데, 이때 사용합니다.

1. 왜 필요한가요? (비포 & 애프터)
❌ ModelMapper가 없을 때 (노가다 방식)
데이터가 10개만 되어도 set, get을 수십 번 반복해야 합니다. 코드가 지저분해지고 실수하기 쉽죠.

Java
// Member 엔티티의 내용을 MemberDTO로 옮기기
MemberDTO dto = new MemberDTO();
dto.setId(member.getId());
        dto.setName(member.getName());
        dto.setEmail(member.getEmail());
        dto.setAddress(member.getAddress());
        dto.setPhone(member.getPhone());
// ... (계속되는 set 메서드 지옥)

✅ ModelMapper를 쓸 때 (자동 방식)
단 한 줄로 끝납니다. 필드 이름이 같으면 알아서 매칭해서 넣어줍니다.

Java
// 딱 한 줄이면 끝!
MemberDTO dto = modelMapper.map(member, MemberDTO.class);

2. 주로 어떨 때 사용하나요?
엔티티(Entity)를 DTO로 변환할 때:
=>DB에서 꺼내온 정보 중에서 보안상 민감한 정보(비밀번호 등)를 제외하고 화면에 보낼 데이터만 골라 담을 때 유용합니다.

DTO를 엔티티(Entity)로 변환할 때:
=>사용자가 회원가입 폼에 입력한 데이터를 DB에 저장하기 위해 엔티티 객체로 변환할 때 사용합니다.

계층 간 데이터 전송:
=> Controller -> Service -> Repository로 데이터가 이동할 때 각 계층에 맞는 객체로 변환할 때 쓰입니다.

*/
