package com.example.study3.controller;

import com.example.study3.bean.BkBean;
import com.example.study3.entity.Book;
import com.example.study3.service.BookService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

//import javax.validation.Valid;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedList;
import java.util.List;

@Controller
@RequiredArgsConstructor
//@RequiredArgsConstructor
//final 필드와 @NonNull 애노테이션이 붙은 필드에 대해 생성자를 자동으로 생성해줍니다. 이 애노테이션을 사용하면 생성자를 직접 작성할 필요 없습니다.
//아래 final빼면 @AllArgsConstructor넣어주면 된다. @AllArgsConstructor 안넣으면 에러

//@AllArgsConstructor는 모든 필드 포함 생성자를 자동 생성
//@RequiredArgsConstructor는 final 필드만 포함하는 생성자를 자동 생성
//@RequiredArgsConstructor :
//Lombok이 자동으로 생성자 코드를 만들어주고, Spring이 그 생성자를 통해 의존성 주입(DI, Dependency Injection) 을 수행합니다.
//Lombok은 아래 생성자를 자동으로 만들어줍니다:
//public BookController(BookService bookService) {
//    this.bookService = bookService;
//}

public class BookController {
    /*@AllArgsConstructor는 아래처럼
    스프링이 만든 BookService 객체를
    생성자통해서 bookService 변수에 넣어주는 역할을 한다.

    BookService bookService = 스프링이 만들어둔 Bean;
    BookController controller = new BookController(bookService); // 스프링이 자동 수행
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }
    @Service이 붙어있는 BookService 객체는 Spring이 애플리케이션이 시작될 때 자동으로 생성합니다.
    이 과정을 "빈 등록" 및 "의존성 주입" (Dependency Injection) 이라고 부릅니다.
    @Controller인 BookController를 생성할 때 자동으로 BookService를 주입(Inject)합니다.
    */

    private final BookService bookService; // @RequiredArgsConstructor 필요함, @AllArgsConstructor 나 @NoArgsConstructor는 에러남
    // final이 없으면 this.bookService" is null 에러 발생

    // final 없이 privateBookService bookService; 로 작성했으면
    // @RequiredArgsConstructor없이 @Autowired만 있어도 된다.

//    @RequiredArgsConstructor안쓸거면 아래 코드로 쓰면 잘된다.
//    @Autowired
//    private BookService bookService;

    // 페이지, 검색어 없을 때
   /* @GetMapping(value = {"/", "books"})
    public String getAllBooks(Model model){
        System.out.println("bookService:" + bookService); // BookService 객체 생성은 언제되지? @Service에서 되는건가?
        List<Book> bookList = bookService.findByOrderByNoDesc();
        model.addAttribute("bookList", bookList);
        return "/book/select";
    }*/


 // 페이지, 검색어 있을 때
    @GetMapping(value = {"/", "blist"})
    public String getAllBooks(
            @RequestParam(defaultValue = "0") int page, /*"1"로 하면 시작페이지가 2페이지가 된다.1로 해놓으면 검색결과가 1페이지면 충분할 때 없는 2페이지를 만들려고 하니까 아무것도 안나올수 있다. */
            //@RequestParam(value = "page", defaultValue = "0") int page, => 윗줄은 이줄과 같다.
            @RequestParam(defaultValue = "3") int size, // blist를 요청한 곳에서 size를 넘기는데 이줄에서 int len으로 받으면 변수가 일치하지 않으니까 defaultValue=3이 int len변수에 들어간다.
            @RequestParam(required = false) String keyword,
            Model model){

        System.out.println("blist Get 요청");
        System.out.println("bookService:" + bookService); // BookService 객체 생성은 언제되지?
        // => Spring Boot에서 Service 인터페이스의 객체 생성은
        // Spring 컨테이너에서 관리되는 **빈(Bean)**의 생성 과정에서 이루어집니다.
        // Spring의 의존성 주입(Dependency Injection, DI) 기능을 통해 Service 객체가 자동으로 생성되고 관리됩니다.
        // 굳이 설명하지는 말자.

        System.out.println("keyword : " + keyword);
        System.out.println("page : " + page);
        System.out.println("size : " + size);

        long totalCount = bookService.count();
        System.out.println("전체 행수 : " + totalCount);
        Page<Book> bookList = bookService.getBookEntity(page, size, keyword);
        //Page와 Slice인터페이스 정리 맨 아래 있음
        System.out.println("bookList.getContent():"+bookList.getContent()); // 조회된 실제 데이터 목록을 List<T> 형태로 반환합니다.
        System.out.println("bookList.getSize():"+bookList.getSize()); // 한 페이지에 보여줄 데이터의 개수(페이지 크기)를 반환합니다. 위 getBookEntity(page, size, keyword)에서 2번째 인자값이 Page의 getSize()로 가져오는 값이다.
        System.out.println("bookList.getPageable():"+bookList.getPageable()); // 한 페이지에 보여줄 데이터의 개수(페이지 크기)를 반환합니다. 위 getBookEntity(page, size, keyword)에서 2번째 인자값이 Page의 getSize()로 가져오는 값이다.
        System.out.println("bookList.getNumberOfElements():"+bookList.getNumberOfElements()); // 현재 페이지에 로드된 실제 데이터의 개수를 반환합니다. (계속 3이다가 마지막 페이지는 1이 될수 있다, 마지막 페이지의 경우 getSize()보다 작을 수 있습니다.)
        System.out.println("bookList.getTotalElements():"+bookList.getTotalElements()); // 전체 데이터수
        System.out.println("bookList.getNumber() : " + bookList.getNumber()); // 선택한 페이지번호(1페이지 선택하면 0)
        System.out.println("bookList.getTotalPages() : " + bookList.getTotalPages()); // 전체 페이지수(또는 검색어가 포함된 페이지수)

        model.addAttribute("bookList", bookList);
        //model.addAttribute("totalCount", totalCount);
        model.addAttribute("keyword", keyword);
        model.addAttribute("page", page);
        model.addAttribute("size", size);

        // 윗줄에서 bookList전체를 넘기니까 아래 3줄은 안써도 되지 않을까?
        model.addAttribute("totalCount", totalCount); // 전체 레코드 수 출력하고 싶으면 이줄 있어야 한다.
//        model.addAttribute("getTotalElementsCount", bookList.getTotalElements());
//        model.addAttribute("bookgetNumber", bookList.getNumber()); // bookList안에 getNumber정보가 담겨있으니까 이줄은 굳이 안넘겨도 된다.

        return "/book/select"; // 해당 위치에 파일이 없으면 이런 에러 발생함 => template might not exist or might not be accessible by any of the configured Template Resolvers
    }


    @GetMapping(value = "/book/insert")
    public String insertBook(Model model, @ModelAttribute("bookBean") BkBean bkBean ){
//        위의 @ModelAttribute("bookBean") BkBean bkBean 이줄 대신 아랫줄 가능
        //model.addAttribute("bookBean",new BkBean());
//        어떤 방식으로든 넘겨줘야 한다. 생략하면 'bookstore' cannot be found on null 에러 발생
        return "/book/insert";
    }

    @PostMapping(value = "book/insert")
    public String insertPS(@ModelAttribute("bookBean") @Valid BkBean bookBean, BindingResult bindingResult
            , Model model){

//        위 매개변수 BkBean bookBean을 Book bookBean으로 받으면 유효성 검사를 할수없다.

        String result = "redirect:/";
        if (bindingResult.hasErrors()) {
            //model.addAttribute("bookBean",bookBean); // 이줄 생략 가능
            return  "/book/insert";
        }

        System.out.println("book/insert post요청1 : "+ bookBean.getNo()); // 0
//        Book book=Book.insertBook(bookBean);
//        bookService.saveBook(book);
        // 윗줄 또는 아랫줄
        Book book = bookService.beanToEntity(bookBean);
        bookService.saveBook(book); // bookBean의 no에는 값이 없어서 null이다. primary key가 null이면 insert되고 , primary key에 값이 담기면 update가 된다. pk가 0일때에도 insert가 되는것 같은데..
        // 윗줄 또는 아랫줄
//        bookService.saveBook2(bookBean);

        System.out.println("book/insert post요청2 : "+ bookBean.getNo()); // 0 => 여기도 삽입된 레코드의 번호를 가져온게 아니니까 0이다.
        return result;  ////
    }

    /*
    <a th:href="@{/book/detail(no=${book.no})}"  th:text="${book.title}"></a> 요청시 이쪽으로 넘어옴

    @GetMapping(value = "/book/detail")
    public String detailBook(Model model, @RequestParam("no") int no){*/ /*무조건 1페이지로 돌아가기*/

    /*아래코드는 <a th:href="@{|/book/detail/${book.no}?page=${page}&size=${size}&keyword=${keyword}|}" th:text="${book.title}"></a> 이렇게 요청했을 때*/
    /*@GetMapping("/book/detail/{no}")
    public String detail(@PathVariable int no,
                         @RequestParam(required = false) Integer page,
                         @RequestParam(required = false) Integer size,
                         @RequestParam(required = false) String keyword,
                         Model model) {*/ /*잘됨*/


    /*아래코드는  <a th:href="@{/book/detail(no=${book.no}, page=${page}, size=${size}, keyword=${keyword})}" th:text="${book.title}"></a> 이렇게 요청했을 때*/
    @GetMapping("/book/detail")
    public String detail(@RequestParam("no") int no,
                         @RequestParam(required = false) Integer page,
                         @RequestParam(required = false) Integer size,
                         @RequestParam(required = false) String keyword,
                         Model model) { /*잘됨*/

        //Book book = bookService.findByNo(no);

//        Optional<Book> book = bookService.findByNo(no);

        Book book = bookService.findByNo(no);

        model.addAttribute("book",book);
        model.addAttribute("page",page);
        model.addAttribute("size",size);
        model.addAttribute("keyword",keyword);

        return "book/detail";
    }
/*
    위의 detail()에서는 findByNo()를 통해서 Book Entity를  받아서 사용한다. (BkBean으로 받아서 Book entity로 바꾸면 에러남 )
    아래의 updateGet()에서는 Book Entity를 BookBean을 바꿔서 사용하는 이유가 뭘까??
*/
    /*<a th:href="@{'/book/update/' + ${book.no}}">수정</a>
    위처럼 요청했을 때 아래 코드 실행함*/

    //@GetMapping(value = "/book/update/{no}") // {no}와 아랫줄 @PathVariable("no")가 일치해야함
    //public String updateGet(@PathVariable("no") int no, Model model){
        // PathVariable("no")의 ("no") 생략해도 잘된다. @PathVariable int no ("no")만 써도 됨
        // ("no")생략하면 /{no}와 int no가 일치해야한다.

    /*<a th:href="@{|/book/update/${book.no}?page=${page}&size=${size}&keyword=${keyword}|}">수정</a>*/ /*안됨*/

    /*<a th:href="@{/book/update(no=${book.no}, page=${page}, size=${size}, keyword=${keyword})}">수정</a>
    위처럼 요청했을 때 아래 코드 실행함*/
    /*@GetMapping("/book/update")
    public String updateGet(@RequestParam(required = false) Integer no,
                         @RequestParam(required = false) Integer page,
                         @RequestParam(required = false) Integer size,
                         @RequestParam(required = false) String keyword,
                         Model model) {*/ /*잘됨*/

    /*<a th:href="@{'/book/update/' + ${book.no} + '/' + ${page} + '/' + ${size} + '/' + ${keyword}}">수정</a>
    위처럼 요청했을 때 아래 코드 실행함*/
   /* @GetMapping("/book/update/{no}/{page}/{size}/{keyword}")
    public String updateBook(@PathVariable int no,
                             @PathVariable int page,
                             @PathVariable int size,
                             @PathVariable String keyword,
                             Model model) {*/  /*잘됨 => 이것은 검색어가 없을때는 안된다. */

    /* 검색어가 있을때나 없을때나 모두 잘 되게 하려면 아래 코드로 해야한다.keyword만 파라미터로 넘긴다. */
    @GetMapping("/book/update/{no}/{page}/{size}")
    public String updatePage(@PathVariable("no") int no,
                             @PathVariable("page") int page,
                             @PathVariable("size") int size,
                             @RequestParam(value = "keyword", required = false) String keyword,
                             Model model) {


        System.out.println("update get no:"+no);
//        String encodedKeyword = keyword != null ? URLEncoder.encode(keyword, StandardCharsets.UTF_8) : "";
//        model.addAttribute("keyword", encodedKeyword);

        /*if (keyword != null) {
            keyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
        }*/

       model.addAttribute("keyword",keyword);
        model.addAttribute("page",page);
        model.addAttribute("size",size);

        Book book = bookService.findByNo(no);
        System.out.println(book.getTitle());
        model.addAttribute("bookBean",book);
//        model.addAttribute("page",page);
//        model.addAttribute("size",size);
//        model.addAttribute("keyword",keyword);

        //String[] kindArr = {"유료","무료"}; // 이렇게 배열로 만들고 model로 설정해서 수정 form에 띄우던가 아니면 저 아래 kind() 메서드 처럼 하면 된다.
        String[] bookstoreArr = {"교보문고","알라딘","yes24","인터파크"}; // 이것을 html에서 선언할수는 없는것 같다. jsp가 아니니까..
        //model.addAttribute("kindArr",kindArr);
        model.addAttribute("bookstoreArr",bookstoreArr);
        return "book/update";
    }

    //수정 폼에 띄울 내용 설정
    @ModelAttribute("kindArr")
    public List<String> kind(){ // 수정 폼에 띄울 유료, 무료는 이렇게 해서 kindArr 모델 속성으로 설정하던가 위 updateGet() 메서드에서 배열로 만들고 model 속성 설정해서 사용하면 된다.
        // 어디서도 kind()라고 호출하는 곳은 없다. 위의 model설정 이름(kindArr)를 update.html에서 보고 자동으로 이 메서드를 호출하는 것 같다.
      List<String> kindList = new LinkedList<String>();
        kindList.add("유료");
        kindList.add("무료");
/*
        아래처럼 Map으로 하면 유료=유료 무료=무료로 나온다.
        Map<String, String> kindMap = new LinkedHashMap<String, String>(); // 공,코,액,애 순으로 나온다.
        //Map<String, String> genres = new HashMap<>(); // 코,공,애,액 순으로 나온다.

        //HashMap은 put을 할 때 key의 순서가 지켜지지 않는다. 입력한 순서대로 들어가지 않는다.
        //LinkedHashMap은 put을 통해 입력된 순서대로 Key가 보장된다. 입력한 순서대로 들어간다.
        kindMap.put("유료", "유료");
        kindMap.put("무료", "무료");
*/
        return kindList; // 리턴을 꼭 해야한다.!!! 안하면 유료, 무료가 안나온다.
    }

    @PostMapping(value="/book/update")
    public String updatePost(@ModelAttribute("bookBean")  @Valid BkBean bookBean,
                             BindingResult bindingResult,
                             Model model,
                             @RequestParam(name = "page",defaultValue = "0") int page,
                             @RequestParam(name = "size",defaultValue = "3") int size,
                             @RequestParam(name = "keyword",required = false) String keyword){

        String[] kindArr = {"유료","무료"};
        String[] bookstoreArr = {"교보문고","알라딘","yes24","인터파크"};
        //model.addAttribute("kindArr",kindArr);
        model.addAttribute("bookstoreArr",bookstoreArr);
        model.addAttribute("page",page);
        model.addAttribute("size",size);
        model.addAttribute("keyword",keyword);

        if(bindingResult.hasErrors()){

            model.addAttribute("bookBean",bookBean);
            return "book/update";
        }

        Book book = Book.beanToEntity(bookBean); // insert요청할 때와 update요청할 때 모두 insertBook()을 호출하는데 한번은 insert가 되고 한번은 update가 되는 이유는??
        // primary key값이 table에 없으면 insert이고 없으면 update인가? 테스트 해보자.
/*
        JpaRepository의 save()를 호출하면 내부적으로 o.s.d.jpa.repository.support.SimpleDataJpaRepository의 save()를 호출한다.
        SimpleDataJpaRepository의 save()는
        isNew()메서드를 가지고 있고 새로운 데이터이면 persist()를 새로운 데이터가 아니면 merge()를 호출한다.
        PK가 있으면 update, 없으면 insert입니다. (물론 null이어도 insert입니다.)
        pk가 0일때에도 insert가 되는것 같은데..
*/
        bookService.saveBook(book); // bookBean의 no에는 들어온 값이 있다. primary key에 해당하는 변수가 null이면 insert되고 , primary key에 해당하는 변수에 값이 담기면 update가 된다.

        //return "redirect:/";
        //return "redirect:/blist?page="+page+"&size="+size+"&keyword="+keyword;


        String encodedKeyword = keyword != null ? URLEncoder.encode(keyword, StandardCharsets.UTF_8) : "";
        return "redirect:/blist?page="+page+"&size="+size+"&keyword="+encodedKeyword; // 여기는 인코딩 해줘야한다.
    }

    // <a th:href="@{/book/delete(no = ${book.no})}" 요청시..
    //@GetMapping(value = "/book/delete")
    //public String delete(@RequestParam("no") int no){

    /*<a th:href="@{/book/delete(no = ${book.no}, page=${page}, size=${size}, keyword=${keyword})}" th:text="삭제" onclick="return deleteConfirm()"></a>
            위처럼 요청했을 때*/
    @GetMapping(value = "/book/delete")
    public String delete(@RequestParam("no") int no,
                         @RequestParam(name = "page",defaultValue = "0") int page,
                         @RequestParam(name = "size",defaultValue = "3") int size,
                         @RequestParam(name = "keyword",required = false) String keyword) {

        System.out.println("@RequestParam(\"no\")");
        bookService.deleteByNo(no);

        // 전체 페이지 수 계산
        Page<Book> bookPage = bookService.getBookEntity(page, size, keyword);
        int totalPages = bookPage.getTotalPages();
        System.out.println("totalPages:"+totalPages); // 마지막 레코드 1개 삭제하면 totalPages:0

        //return "redirect:/";
        // 요청한 페이지가 전체 페이지 수보다 크면 이전 페이지로
        if (page >= totalPages && totalPages > 0) { //  && totalPages > 0 없으면 마지막 1개 남은거 지울 때 에러난다.
            // if(bookList.getNumberOfElements()==0){ 이것도 되나 해보자.
            page = totalPages - 1;
            // 마지막 레코드 1개 삭제하면 totalPages:0
            // 위의 totalPages > 0 조건이 없으면   page = totalPages - 1; 는 page = -1이 된다.
            // Page index must not be less than zero] with root cause 에러 발생한다.
            // 그래서 totalPages > 0 이럴때에만 page = totalPages - 1; 할수 있도록 해야한다.
        }
        String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
        return "redirect:/blist?page="+page+"&size="+size+"&keyword="+encodedKeyword;
    }

    // 여러개 넘기는 것을 받을때.. 아래 코드 에러남
    /*@GetMapping(value = "/book/delete1")
   public String delete1(@RequestParam("no") int no,
                         @RequestParam("nb") int nb){
       System.out.println("@RequestParam(\"no\")");
       System.out.println("no:"+no);
       System.out.println("nb:"+nb);
       bookService.deleteByNo(no);

       return "redirect:/";
   }*/

     // <a th:href="@{'/book/delete/' + ${book.no}}" 요청시..
    @GetMapping(value = "/book/delete/{no}")
    public String delete(@PathVariable("no") int no, Model model){
        System.out.println("@PathVariable(\"no\")");
        System.out.println("no:"+no);
        bookService.deleteByNo(no);

        return "redirect:/";
    }

    // 여러개 넘기는 것을 받을때.. 아래 코드 에러남
    /*
    @GetMapping(value = "/book/delete2/{no}")
    public String delete2(@PathVariable("no") int no,
                          @RequestParam("nb") int nb, Model model){
        System.out.println("@PathVariable(\"no\")");
        System.out.println("no:"+no);
        System.out.println("nb:"+nb);
        bookService.deleteByNo(no);

        return "redirect:/blist?page="+nb;
    }
    */

    @PostMapping(value = "/book/checkDelete")
    public String checkDelete(@RequestParam("row") int[] row){
        for(int i=0; i<row.length; i++){
            bookService.deleteByNum(row[i]); // 잘됨
            bookService.deleteByNo(row[i]); // 잘됨
            //bookRepository.deleteById(row[i]); // 윗줄 대신 이줄은 안되나? 위에  @Autowired  private final BookRepository bookRepository; 추가하고.. => 이렇게 하면 해야할 작업이 많아진다.

        }
        return "redirect:/";
    }

}
/*

1. Page 인터페이스
Page 인터페이스는 전체 페이지 정보를 포함한 결과를 반환합니다.
주로 페이징을 처리할 때 사용되며, 페이지 정보 외에도 데이터의 전체 크기(total elements)와 페이지 수(total pages),
현재 페이지의 크기(page size) 등 다양한 정보를 제공합니다.

주요 메서드:
getContent(): 현재 페이지에 해당하는 데이터를 반환합니다. (즉, 실제 데이터 목록)
getTotalElements(): 전체 데이터 수를 반환합니다. (페이지의 총 개수를 계산할 때 필요)
getTotalPages(): 전체 페이지 수를 반환합니다. (전체 데이터가 몇 페이지에 걸쳐 있는지)
getNumber(): 현재 페이지 번호를 반환합니다.
getSize(): 페이지당 데이터의 개수를 반환합니다.
hasNext(): 다음 페이지가 존재하는지 여부를 반환합니다.
hasPrevious(): 이전 페이지가 존재하는지 여부를 반환합니다.

2.
Slice 인터페이스는 Page와 유사하지만 전체 데이터의 개수에 대한 정보를 제공하지 않습니다.
대신 Slice는 현재 페이지에 포함된 데이터와 함께 현재 페이지 이후에 데이터가 존재하는지 여부(hasNext())만 제공합니다.
Slice는 전체 데이터 개수와 페이지 수를 구하는 데 필요한 전체 데이터를 알 필요가 없을 때 유용합니다.
예를 들어, 단순히 데이터를 페이지 단위로 나누어 보여주는 것만 필요하고, 전체 데이터 개수나 전체 페이지 수가 필요하지 않은 경우에 사용됩니다.

주요 메서드:
getContent(): 현재 페이지에 해당하는 데이터를 반환합니다. (즉, 실제 데이터 목록)
hasNext(): 다음 페이지가 존재하는지 여부를 반환합니다.
getNumber(): 현재 페이지 번호를 반환합니다.
getSize(): 페이지당 데이터의 개수를 반환합니다.
getNumberOfElements() : 현재 페이지에서 실제 반환된 데이터의 개수를 알려줍니다. 페이지가 요청된 크기(page size)와 항상 일치하지 않기 때문에, 반환된 데이터의 개수만 필요할 때 유용합니다.
*/
