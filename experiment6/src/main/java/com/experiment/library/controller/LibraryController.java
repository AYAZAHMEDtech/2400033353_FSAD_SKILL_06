package com.experiment.library.controller;

import com.experiment.library.model.Book;
import com.experiment.library.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║         LibraryController – Spring MVC Demo                  ║
 * ║                                                              ║
 * ║  Demonstrates all major Spring MVC request-handling          ║
 * ║  annotations on a simple Library system.                     ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Annotation quick-reference used in this file:
 *
 *  @RestController      → Combines @Controller + @ResponseBody.
 *                         Every method returns data (JSON) directly,
 *                         not a view name.
 *
 *  @RequestMapping      → Base URL prefix for ALL endpoints in this
 *                         class: "/library"
 *
 *  @GetMapping          → Handles HTTP GET requests.
 *  @PostMapping         → Handles HTTP POST requests.
 *
 *  @PathVariable        → Binds a URI segment  /books/{id}  → int id
 *  @RequestParam        → Binds a query string /search?keyword=java
 *  @RequestBody         → Deserialises the JSON request body into a Book
 *
 *  ResponseEntity<T>    → Wraps the response body + HTTP status code.
 */
@RestController
@RequestMapping("/library")
public class LibraryController {

    private final LibraryService libraryService;

    @Autowired
    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    // ══════════════════════════════════════════════════════════════
    //  TASK 2 – /welcome
    //  Simple GET endpoint returning a plain greeting string.
    // ══════════════════════════════════════════════════════════════

    /**
     * GET /library/welcome
     *
     * Returns a welcome message.
     * No parameters required.
     *
     * @return  200 OK  with welcome string
     *
     * Postman: GET http://localhost:8080/library/welcome
     */
    @GetMapping("/welcome")
    public ResponseEntity<Map<String, String>> welcome() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("message",     "Welcome to the Spring MVC Library System!");
        response.put("description", "Use the endpoints below to explore the library.");
        response.put("endpoints",   "/welcome | /count | /price | /books | /books/{id} | /search | /author/{name} | /addbook | /viewbooks");
        return ResponseEntity.ok(response);
    }

    // ══════════════════════════════════════════════════════════════
    //  TASK 3 – /count
    //  Returns the total number of books in the library.
    // ══════════════════════════════════════════════════════════════

    /**
     * GET /library/count
     *
     * Returns total book count.
     *
     * @return  200 OK  { "totalBooks": 10 }
     *
     * Postman: GET http://localhost:8080/library/count
     */
    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> getCount() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("totalBooks",     libraryService.getTotalCount());
        response.put("availableBooks", libraryService.getAvailableBooks().size());
        response.put("genres",         libraryService.getAllGenres().size());
        return ResponseEntity.ok(response);
    }

    // ══════════════════════════════════════════════════════════════
    //  TASK 4 – /price
    //  Returns price statistics (avg, min, max).
    // ══════════════════════════════════════════════════════════════

    /**
     * GET /library/price
     *
     * Returns price statistics across all books.
     *
     * @return  200 OK  { "averagePrice": "$29.99", "highestPrice": "...", "lowestPrice": "..." }
     *
     * Postman: GET http://localhost:8080/library/price
     */
    @GetMapping("/price")
    public ResponseEntity<Map<String, Object>> getPriceStats() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("averagePrice",  String.format("$%.2f", libraryService.getAveragePrice()));
        response.put("highestPrice",  String.format("$%.2f", libraryService.getHighestPrice()));
        response.put("lowestPrice",   String.format("$%.2f", libraryService.getLowestPrice()));
        response.put("currency",      "USD");
        return ResponseEntity.ok(response);
    }

    // ══════════════════════════════════════════════════════════════
    //  TASK 5 – /books
    //  Returns the full list of books.
    //  Optional query params: genre, available
    // ══════════════════════════════════════════════════════════════

    /**
     * GET /library/books
     * GET /library/books?genre=Fiction
     * GET /library/books?available=true
     *
     * Returns all books. Optional filter by genre or availability.
     *
     * @param genre      (optional) filter by genre
     * @param available  (optional) filter by availability flag
     * @return  200 OK  list of books
     *
     * Postman:
     *   GET http://localhost:8080/library/books
     *   GET http://localhost:8080/library/books?genre=Fiction
     *   GET http://localhost:8080/library/books?available=true
     */
    @GetMapping("/books")
    public ResponseEntity<Map<String, Object>> getAllBooks(
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Boolean available) {

        List<Book> books;

        if (genre != null) {
            books = libraryService.getBooksByGenre(genre);
        } else if (Boolean.TRUE.equals(available)) {
            books = libraryService.getAvailableBooks();
        } else {
            books = libraryService.getAllBooks();
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("count", books.size());
        response.put("books", books);
        return ResponseEntity.ok(response);
    }

    // ══════════════════════════════════════════════════════════════
    //  TASK 6 – /books/{id}  using @PathVariable
    //  Fetches a single book by its numeric ID in the URL path.
    // ══════════════════════════════════════════════════════════════

    /**
     * GET /library/books/{id}
     *
     * Fetches a single book by ID.
     *
     * @PathVariable int id  – Spring extracts the integer from the URL path.
     *
     * @return  200 OK   with the book object, OR
     *          404 Not Found  if no book matches the ID
     *
     * Postman:
     *   GET http://localhost:8080/library/books/1   → found
     *   GET http://localhost:8080/library/books/99  → 404
     */
    @GetMapping("/books/{id}")
    public ResponseEntity<?> getBookById(@PathVariable int id) {
        return libraryService.getBookById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                                "error",   "Book not found",
                                "message", "No book exists with ID: " + id
                        )));
    }

    // ══════════════════════════════════════════════════════════════
    //  TASK 7 – /search  using @RequestParam
    //  Accepts a ?keyword= query parameter to filter books by title.
    // ══════════════════════════════════════════════════════════════

    /**
     * GET /library/search?keyword={keyword}
     *
     * Searches books by title keyword (case-insensitive, partial match).
     *
     * @RequestParam String keyword – Spring binds the query string value.
     *               defaultValue   – used if the param is omitted.
     *
     * @return  200 OK  matching books (empty list if none found)
     *
     * Postman:
     *   GET http://localhost:8080/library/search?keyword=code
     *   GET http://localhost:8080/library/search?keyword=the
     *   GET http://localhost:8080/library/search           ← uses default ""
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchBooks(
            @RequestParam(defaultValue = "") String keyword) {

        if (keyword.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error",   "Missing parameter",
                    "message", "Please provide ?keyword=<search term>"
            ));
        }

        List<Book> results = libraryService.searchByTitle(keyword);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("keyword", keyword);
        response.put("count",   results.size());
        response.put("results", results);
        return ResponseEntity.ok(response);
    }

    // ══════════════════════════════════════════════════════════════
    //  TASK 8 – /author/{name}  using @PathVariable
    //  Fetches all books by a given author name in the path.
    // ══════════════════════════════════════════════════════════════

    /**
     * GET /library/author/{name}
     *
     * Returns all books by the given author (partial, case-insensitive).
     *
     * @PathVariable String name – author name from the URL path segment.
     *
     * @return  200 OK  list of books (empty list if none found)
     *
     * Postman:
     *   GET http://localhost:8080/library/author/Robert
     *   GET http://localhost:8080/library/author/George Orwell
     *   GET http://localhost:8080/library/author/Harper
     */
    @GetMapping("/author/{name}")
    public ResponseEntity<Map<String, Object>> getBooksByAuthor(
            @PathVariable String name) {

        List<Book> books = libraryService.getBooksByAuthor(name);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("author", name);
        response.put("count",  books.size());
        response.put("books",  books);

        if (books.isEmpty()) {
            response.put("message", "No books found for author: " + name);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(response);
    }

    // ══════════════════════════════════════════════════════════════
    //  TASK 9 – /addbook  using @PostMapping + @RequestBody
    //  Accepts a JSON body, deserialises it into a Book, and saves it.
    // ══════════════════════════════════════════════════════════════

    /**
     * POST /library/addbook
     *
     * Adds a new book to the library.
     *
     * @PostMapping  – handles HTTP POST method.
     * @RequestBody  – Spring deserialises the JSON payload into Book.
     * @Valid        – triggers Bean Validation on the Book fields.
     *
     * @return  201 Created  with the saved book object
     *
     * Postman:
     *   POST http://localhost:8080/library/addbook
     *   Headers: Content-Type: application/json
     *   Body (raw JSON):
     *   {
     *     "title":     "Effective Java",
     *     "author":    "Joshua Bloch",
     *     "genre":     "Technology",
     *     "price":     45.99,
     *     "year":      2018,
     *     "available": true
     *   }
     */
    @PostMapping("/addbook")
    public ResponseEntity<Map<String, Object>> addBook(@Valid @RequestBody Book book) {
        Book saved = libraryService.addBook(book);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Book added successfully!");
        response.put("book",    saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ══════════════════════════════════════════════════════════════
    //  TASK 10 – /viewbooks
    //  A formatted "catalogue view" with summary stats + full list.
    // ══════════════════════════════════════════════════════════════

    /**
     * GET /library/viewbooks
     *
     * Returns a full catalogue view: stats summary + complete book list.
     *
     * @return  200 OK  with stats and sorted book list
     *
     * Postman: GET http://localhost:8080/library/viewbooks
     */
    @GetMapping("/viewbooks")
    public ResponseEntity<Map<String, Object>> viewBooks() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("libraryName", "Spring MVC Library");
        response.put("stats",       libraryService.getLibraryStats());
        response.put("genres",      libraryService.getAllGenres());
        response.put("catalogue",   libraryService.getAllBooks());
        return ResponseEntity.ok(response);
    }

    // ══════════════════════════════════════════════════════════════
    //  EXTRA – /books/filter  using multiple @RequestParam
    // ══════════════════════════════════════════════════════════════

    /**
     * GET /library/books/filter?minPrice=10&maxPrice=50
     *
     * Filters books by price range using two @RequestParam values.
     *
     * Postman:
     *   GET http://localhost:8080/library/books/filter?minPrice=10&maxPrice=30
     */
    @GetMapping("/books/filter")
    public ResponseEntity<Map<String, Object>> filterByPrice(
            @RequestParam(defaultValue = "0")    Double minPrice,
            @RequestParam(defaultValue = "9999") Double maxPrice) {

        List<Book> books = libraryService.getBooksByPriceRange(minPrice, maxPrice);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("minPrice", "$" + minPrice);
        response.put("maxPrice", "$" + maxPrice);
        response.put("count",    books.size());
        response.put("books",    books);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /library/stats
     * Returns aggregated library statistics.
     *
     * Postman: GET http://localhost:8080/library/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(libraryService.getLibraryStats());
    }
}
