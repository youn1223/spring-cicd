package com.example.study3.repository;

import com.example.study3.entity.Book;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository // 생략 가능
//@Repository는 Spring Data JPA가 컴포넌트 스캔 시 JpaRepository 상속 여부를 확인하여 자동으로 구현체를 생성하고 빈으로 등록하는 용도인데 생략 가능하다.
public interface BookRepository extends JpaRepository<Book,Integer> {
    List<Book> findByOrderByNoDesc();
    Book findByNo(int no);

    Book findBookByNo(Integer no);

    Page<Book> findByTitleContainingOrAuthorContaining(String keyword, String keyword1, Pageable pageable);

    Page<Book> findByTitleContainingOrAuthorContainingOrderByNoDesc(String keyword, String keyword1, Pageable pageable);

    //Page<Book> findByTitleContainingOrAuthorContainingOrderByNoDesc(Pageable pageable);

    //Page<Book> findAllOrderByNoDesc(Pageable pageable);
    /*
    JpaRepository의 부모인 PagingAndSortingRepository에
    Iterable<T> findAll(Sort sort); // 정렬하고
    Page<T> findAll(Pageable pageable); // 페이지처리하는 findAll 메서드가 2개있다.
    */


    @Query(value = "SELECT * FROM my_entity ORDER BY name ASC", nativeQuery = true)
    List<Book> findAllSortedByName();

    //void  deleteByNo(int no); // 이것은 에러, 아래처럼 @Transactional과  @Modifying이 있어야 한다.

    @Transactional
//    @Modifying(clearAutomatically = true) // true도 false도 이줄 자체를 안쓰는 것도 가능하다.
    @Query(value = "delete from book where no=:no", nativeQuery = true)
    void  deleteByNo(int no);
//    위의 2개 어노테이션(@Transactional,@Modifying)없으면 [ORA-01002: 인출 시퀀스가 틀립니다 에러 발생함
/*
    @Transactional은 메서드가 트랜잭션의 경계 내에서 실행되도록 보장합니다.
    @Transactional을 사용하면 메서드나 클래스의 실행을 하나의 트랜잭션으로 묶을 수 있습니다.
    트랜잭션이 시작되고, 메서드가 성공적으로 완료되면 트랜잭션이 커밋됩니다. 만약 메서드 실행 중에 예외가 발생하면 트랜잭션이 롤백됩니다.
    @Transactional 애너테이션은 트랜잭션의 시작, 커밋, 롤백을 선언적으로 관리합니다.

    @Modifying은 데이터 조작 쿼리(INSERT, UPDATE, DELETE 등)를 실행할 때 사용됩니다.
    clearAutomatically = true는 수정 작업 후 JPA 컨텍스트를 자동으로 클리어하여, 영속성 컨텍스트의 상태와 데이터베이스 상태를 동기화합니다. 그러나, 이 설정이 커서와 관련된 문제를 일으킬 수 있습니다.

    데이터베이스 커서는 데이터베이스에서 결과 집합을 순차적으로 처리하기 위해 사용하는 데이터 구조입니다. 커서는 주로 SQL 쿼리의 결과를 한 행씩 처리할 때 사용됩니다
    **커서(Cursor)**는 SQL 쿼리의 결과 집합을 반복적으로 탐색할 수 있게 해주는 데이터베이스 객체입니다. 커서는 쿼리 결과 집합을 저장하고, 결과를 한 행씩 처리할 수 있게 해줍니다.
    커서가 select한 결과를 관리하다고 보면 될까?

    나름대로 정리 :
    현재 커서가 관리하는 레코드는 3개인데, 하나 삭제되면 실제로는 2개이고..
    커서가 관리하는 것과 실제 레코드가 차이가 나면 위의 인출 시퀀스가 틀립니다 에러 발생하는 것 같다.
    그래서 삭제 트랜잭션이 실행되고 성공적으로 완료되면 트랜잭션 커밋해서 삭제가 완료되었고 남은 레코드는 2개라는 것을 알려야되는것 같다.
    데이터 조작 쿼리를 할 때에는 @Modifying(clearAutomatically = true)도 같이 써야 한다. 안써도 잘되네?
    */
}

