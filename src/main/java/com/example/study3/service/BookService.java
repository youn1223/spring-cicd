package com.example.study3.service;

import com.example.study3.bean.BkBean;
import com.example.study3.entity.Book;
import com.example.study3.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/*
아래 @Service대신 @Component 가능

지금처럼 비즈니스 로직을 담당하는 클래스에는 @Service를 사용하는 것이 좋습니다.
어노테이션	용도
@Component	일반적인 Spring Bean
@Service	서비스 계층(비즈니스 로직)
@Repository	데이터 접근 계층
@Controller	웹 요청 처리 계층
@RestController	REST API 요청 처리 계층
@Service는 내부적으로 @Component를 포함하고 있습니다.
따라서 @Service도 Spring의 컴포넌트 스캔 대상이 됩니다.
*/
@Service
@RequiredArgsConstructor
public class BookService {

    @Autowired
    private final BookRepository bookRepository; 
    // private final 없이 BookRepository bookRepository 이렇게만 작성하면
    // 위의 @RequiredArgsConstructor는 있어도 되고 없어도 된다. 대신 @Autowired는 있어야 한다.
    // private final 이 있으면 @RequiredArgsConstructor가 꼭 있어야 한다.

    private static ModelMapper modelMapper = new ModelMapper(); // 아래 insertMovie()에서 필요함, modelmapper dependency 필요함

    public List<Book> findByOrderByNoDesc() {
        return bookRepository.findByOrderByNoDesc();
    }

    public void saveBook(Book book) {
        bookRepository.save(book); // 이것이 JPA다. 개발자는 **자바 객체(book)**만 넘겨줍니다. 그러면 JPA가 객체를 분석해서 적절한 INSERT 또는 UPDATE SQL을 자동으로 생성해 실행합니다.
        // save는 insert(pk 값이 비어있을 때) , update(pk값이 이미 있을 때) 기능을 한다.
    }

    public void saveBook2(BkBean bookBean) {
        Book book = modelMapper.map(bookBean, Book.class);
//        ModelMapper가 동작하는 과정에서 BookEntity의 Setter와 BookBean의 Getter가 호출됩니다.
//        BookEntity에도 setter, getter 있어야 한다.
        bookRepository.save(book); // save()의 인자로는 entity를 넣어야 해서 위의 map함수로 bean을 entity로 바꾸는 작업을 했다.

    }

    public static Book beanToEntity(BkBean bookBean) {
        System.out.println(bookBean.getAuthor());
        System.out.println(bookBean.getBookstore());
        System.out.println(bookBean.getKind());
        Book book = modelMapper.map(bookBean, Book.class);
        return book;
       // bookRepository.save(book);
        //return modelMapper.map(bookBean,Book.class);
        // modelmapper dependency 필요함

        // modelMapper.map(bookBean, Book.class);
        // bookBean이라는 객체의 값을 Book.class 타입의 새 객체로 변환하거나 복사하는 역할을 합니다.
        // 자동 복사(매핑)해주는 기능을 수행한다.
    }

   /* public Optional<Book> findByNo(Integer no) { // 어디서 호출하지? =>BookController의 detailBook과 updateGet에서 호출함
        //Book book = bookRepository.findByNo(no);
        //Book book = bookRepository.findById(no).orElseThrow(); // orElseThrow 이건 뭐지? 꼭 있어야 하나?
        Optional<Book> book = bookRepository.findById(no); // orElseThrow 이건 뭐지? 꼭 있어야 하나?

        return book;
    }*/
    /*
    Optional :
    자바에서 Null 참조시 NullPointerException을 방지해주는 클래스를 말한다.
    자바 개발 시 NullPointerException이 너무 자주 발생해서 데이터가 null이어도 처리가 가능하도록 도와주는 것이 Optional이라고 보면된다.
    orElseThrow는 Optional의 인자가 null일 경우 예외처리를 시킨다.
    */
    public Book findByNo(Integer no) { // 어디서 호출하지? =>BookController의 detailBook과 updateGet에서 호출함
    //public Optional<Book> findByNo(Integer no) { // 어디서 호출하지? =>BookController의 detailBook과 updateGet에서 호출함
        //Book book = bookRepository.findByNo(no);
        //Book book = bookRepository.findById(no).orElseThrow(); // orElseThrow 이건 뭐지? 꼭 있어야 하나?
        //Optional<Book> book = bookRepository.findById(no); // orElseThrow 이건 뭐지? 꼭 있어야 하나?
        Book book = bookRepository.findBookByNo(no); // 잘됨
        // 윗줄을 BkBean 타입으로 받으려고 하면
        // did not match Query selection type [com.example.study3.entity.Book] - multiple selections: use Tuple or 에러발생함
        // JPA가 전체 select결과 리턴되는 값을 Book entity가 아닌 BkBean객체로 바로 매핑하지는 못합니다.
        // 다른 방법으로 Object[] 배열로 받기,Tuple로 받기 등이 있다

        //Optional<Book> book = bookRepository.findById(no); // 이것은 왜 에러지?


        return book;
    }

    public void deleteByNo(int no) {
        bookRepository.deleteById(no); // 잘됨
//        bookRepository.deleteByNo(no); // 잘됨, deleteByNo() 선언 필요함
    }

    public void deleteByNum(int num) {
        bookRepository.deleteById(num);
    }

    // 페이지, 검색어 처리 위해 아래 모두 추가함
    public long count() {
        return bookRepository.count();
    }

    public Page<Book> getBookEntity(int page, int size, String keyword) {


//        pageable 파라미터가 요청 값 이면 Page는 응답 타입이다.
//        https://velog.io/@nias0327/JPA%EC%99%80-Pageable%EC%9D%84-%EC%9D%B4%EC%9A%A9%ED%95%9C-%ED%8E%98%EC%9D%B4%EC%A7%95-%EC%B2%98%EB%A6%AC-Sort-Paging

//        Pageable pageable = PageRequest.of(page, size);
//        PageRequest의 부모중에 Pageable이 있다.
//        of()는 PageRequest 객체를 만들어서 리턴하는 기능을 갖고 있다.
//        그 객체를 부모인 Pageable이 받는다. of()에서 컨트롤 + space 눌러서 of()함수 정의를 보자.

//        no 칼럼기준 내림차순 정렬 아래 4줄 모두 너무 너무 잘됨
//        PageRequest : 특정 페이지 번호, 페이지 크기, 그리고 정렬 방식을 지정해서 데이터를 요청할 수 있도록 도와줍니다.
        Pageable pageable = PageRequest.of(page, size, Sort.by("no").descending()); // 잘됨
//        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC,"no")); // 잘됨
//        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("no"))); // 잘됨
//        Pageable pageable = PageRequest.of(page, size, Sort.Direction.DESC,"no"); // 잘됨

//        이 pageable 객체가 실제 MySQL 같은 DB 쿼리로 변환될 때는 다음과 같이 동작합니다 (이해를 돕기 위한 예시).
//                page : 2, size : 3일 때
//        SQL
//        SELECT * FROM item_entity
//        ORDER BY no DESC
//        LIMIT 3 OFFSET 6;  -- 6개를 건너뛰고(OFFSET) 7번째 데이터부터 3개(LIMIT) 가져옴

        System.out.println("keyword : " + keyword);
//        System.out.println("keyword.isEmpty() : " + keyword.isEmpty()); // null일 때 isEmpty()는 에러남

        if (keyword  == null || keyword .isEmpty()) { // 이줄 없으면 검색어 없을 때 아무 레코드도 가져오지 못한다.
            return bookRepository.findAll(pageable); // // 잘됨(정렬없음)
            //return bookRepository.findAllOrderByNoDesc(pageable); // 에러

            //bookRepository.findAllOrderByNoDesc();

            //return bookRepository.findByTitleContainingOrAuthorContainingOrderByNoDesc(pageable); // 이줄은 왜 에러날까? 아래 검색어가 있을 때는 내림차순 정렬잘되는데 검색어가 없을때는 왜 내림차순 정렬 코드를 넣으면 에러가 뜰까?
            //return bookRepository.findByTitleContainingOrAuthorContainingOrderByNoDesc(keyword, keyword, pageable); // 이줄쓰면 모든 레코드가 삭제된다.
        } else {
            //return bookRepository.findByTitleContainingOrAuthorContaining(keyword, keyword, pageable); // 잘됨(정렬없음)
            return bookRepository.findByTitleContainingOrAuthorContainingOrderByNoDesc(keyword, keyword, pageable); // 잘됨(정렬있음)
        }

    } // getBookEntity

}

