package LibraryManagement;

import java.util.concurrent.atomic.AtomicLong;
import java.util.*;
import java.time.Duration;
import java.time.LocalDateTime;

/*
Problem 5: Library Management System
Beginner level
Problem statement

Design a Library Management System that allows members to search for books, borrow books, and return borrowed books.

The system should manage the library's book collection, track which books are available, and enforce borrowing rules.
Initial requirements
1. The library should maintain a collection of books.
2. Members should be able to search for books.
3. Members should be able to borrow available books.
4. Members should be able to return borrowed books.
5. The system should track book availability.
6. The system should enforce borrowing limits and borrowing durations.
7. The system should calculate fines for overdue books.
Out of scope for now
- Multiple library branches.
- Online payments.
- Authentication and authorization.
- Database persistence.
- Notifications and reminders.

Clarifying questions 

1. How does book inventory work?
We have a fixed collection of physical book copies.
- The library can have multiple copies of the same book.
- Each copy has its own unique ID.
- When a member borrows a copy, that copy becomes unavailable.
- When the member returns it, it becomes available again.
- Admins can add new copies to the library.
For now, no purchasing books or selling books.

2. Borrowing or purchasing?
Only borrowing and returning.
Members cannot purchase books. This is a library rental/borrowing system.

3. Fines and payments
Yes, fines apply when a book is returned late.
Let's establish these rules:
- Borrowing duration: 14 days.
- Fine: ₹5 per day overdue.
- Fine is calculated when the book is returned.
- Members must pay outstanding fines before borrowing another book.
- Payment methods: Cash, UPI, and Card.
Use the Strategy pattern for payment methods. You don't need to implement actual payment gateways; assume each strategy processes the payment and returns success or failure.

4. Borrowing limits and durations
Use these initial rules:
Rule	                                        Limit
Maximum books per member	                      3
Borrowing duration	                            14 days
Fine per overdue day	                        ₹5
Borrowing when fine is unpaid	                Not allowed

A member cannot borrow more than three books at a time.

5. Book genres/categories
Yes, books should have categories.

Keep it simple with an enum:
- FICTION
- NON_FICTION
- SCIENCE
- HISTORY
- TECHNOLOGY
- OTHER
No need to create separate classes for each genre.

6. Search functionality
Support these three search options:
1. Search by book title.
2. Search by author.
3. Search by genre/category.
Search should return matching books, including their availability.

For example, searching for Harry Potter should return the matching book records and indicate how many copies are available.
Final agreed scope
Requirements locked
Feature	Included
Add books/copies	Yes
Register members	Yes
Search by title, author, genre	Yes
Borrow books	Yes
Return books	Yes
Track individual copies	Yes
Borrowing limits	Yes
Overdue fines	Yes
Cash/UPI/Card payments	Yes — Strategy
Book purchasing	No
Multiple branches	No
One additional clarification: a book and a physical book copy are different things. For example, the library may have five physical copies of the same book. A member borrows one particular copy, not the abstract book itself.
*/

    class Idgenerator{ // Remeber this pattern for id generation , it is thread safe and can be used in distributed systems as well.
        private static AtomicLong bookCounter = new AtomicLong(0);
        private static AtomicLong copyCounter = new AtomicLong(0);
        private static AtomicLong authorCounter =new AtomicLong(0);
        public static long generateBookId() {
            return bookCounter.incrementAndGet();
        }
        public static long generateCopyId() {
            return copyCounter.incrementAndGet();
        }
        public static long generateAuthorid()
        {
            return authorCounter.incrementAndGet();
        }

    }
    enum Genre{
        FICTION,NON_FICTION,SCIENCE,HISTORY,TECHNOLOGY,OTHER
    }

    class Book{
        private String title;
        private String author;
        private Genre genre;
        private long id; // unique identifier for the book
        private double rentAmt;

        public Book(long id,String title, String author, Genre genre, double rentAmt) {
            this.id=Idgenerator.generateBookId();
            this.title = title;
            this.author = author;
            this.genre = genre;
            this.rentAmt=rentAmt;
        }

        public String getTitle() {
            return title;
        }   
        public String getAuthor() {
            return author;
        }
        public Genre getGenre() {
            return genre;
        }
        public long getId() {
            return id;
        }
        public double getAmt()
        {
            return rentAmt;
        }
    }

    class BookCopy{
        private long bookId; // reference to the book's unique ID
        private long copyId;
        
        private boolean isAvailable;

        public BookCopy(long bookId, long copyId)
        {
            this.bookId = bookId;
            this.copyId = copyId;
            this.isAvailable = true; // initially, the copy is available
        }

        public boolean getAvailability() { return isAvailable;}
        public long getId(){ return copyId;}
        public long getBookIdForCopy() { return bookId;}
    }

    // strategy for payment 

    interface PaymentStrategy {
        boolean pay(double amount);
    }

    class UPIPayment implements PaymentStrategy {
        private String upiId;
        public UPIPayment(String upiId) {
            this.upiId = upiId;
        }
        @Override
        public boolean pay(double amount) {
            System.out.println("Processing UPI payment of " + amount + " using UPI ID: " + upiId);
            return true; // Assume payment is successful
        }
    }

    class CreditCardPayment implements PaymentStrategy {
        private String cardNumber;
        public CreditCardPayment(String cardNumber) {
            this.cardNumber = cardNumber;
        }
        @Override
        public boolean pay(double amount) {
            System.out.println("Processing credit card payment of " + amount + " using card: " + cardNumber);
            return true; // Assume payment is successful
        }
    }

    class PaymentProcessor {
        private PaymentStrategy paymentStrategy;
        public void setPaymentProcessor(PaymentStrategy paymentStrategy) {
            this.paymentStrategy = paymentStrategy;
        }
        public boolean processPayment(double amount) {
            return paymentStrategy.pay(amount);
        }
    }

    class Author{
        private String name;
        private long authorId;
        
        public Author(String name, long authorId) {
            this.name = name;
            this.authorId = Idgenerator.generateAuthorid();
        }

        public String getAutherName()
        {
            return this.name;
        }
        public long getAutherId()
        {
            return this.authorId;
        }
    }

    class User{
        private long id;
        private String name;
        private Map<Long,LocalDateTime> bookCopyIds;

        public User(long id, String name,int booksBow)
        {
            this.id=id; this.name=name; this.bookCopyIds=new HashMap<>();
        }
        public String getUserName()
        {
            return this.name;
        }
        public long getUserId()
        {
            return this.id;
        }

        public boolean canBorrowBook()
        {
            if(bookCopyIds.size()>=3)
                return false;
            return true;
        }

        public void borrowBook(long bookCopyId,LocalDateTime timeBorrowed)
        {
            if(!canBorrowBook())
            {
                throw new IllegalStateException("User has enough books cannot borrow more!");
            }
            if(bookCopyIds.containsKey(bookCopyId))
            {
                throw new IllegalStateException("User had already borrowed this book please give new book");
            }
            bookCopyIds.put(bookCopyId, timeBorrowed);
        }
        public Duration returnBook(long bookCopyId,LocalDateTime timeReturned)
        {
            if(!bookCopyIds.containsKey(bookCopyId))
            {
                throw new IllegalStateException("User had already borrowed this book please give new book");
            }
            LocalDateTime borrowedLocalTime=bookCopyIds.get(bookCopyId);
            Duration elapsed= Duration.between(borrowedLocalTime, timeReturned);
            bookCopyIds.remove(bookCopyId);
            return elapsed;
        }
    }

    // Inventory class to store the book and its copy

    class Inventory{
        private Map<Long,Map<Long,BookCopy>> bookCopies;
        // key: book_id and value is a map of <bookCopyId,BookCopy>
        private Map<Long,Book> books;
        private BookSearch bookSearch;
        // key: bookId and value is Book Object.
        Inventory()
        {
            bookCopies=new HashMap<>();
            books=new HashMap<>();
            bookSearch=new BookSearch();
        }
        // This is mainly for inventory use case where a book can be added especially a new book
        public void addBook(Book book)
        {
            long id=book.getId();
            long copyId= Idgenerator.generateCopyId();
            if(!books.containsKey(id))
            {
                books.put(id,book);
                bookSearch.insertBook(book);// add to search dir only when we have the book in iventory
            }
            BookCopy bookCopy=new BookCopy(id, copyId);
            addBookCopy(id, copyId, bookCopy);
        }
        // adding a copy of the book or when a user returns the book
        public void addBookCopy(long id,long copyId,BookCopy bookCopy)
        {
            bookCopies.computeIfAbsent(id, bookId-> new HashMap<>()).put(copyId,bookCopy);
        }
        public void removeBook(Book book)
        {
            long id=book.getId();
            if(!books.containsKey(id))
            {
                System.out.println("Book already not present in inventory...");
                return;
            }
            Map<Long, BookCopy> copiesForBook = bookCopies.get(id);
            if (copiesForBook == null) {
                throw new IllegalArgumentException("No copies found for book ID: " + id);
            }

            for (BookCopy copy : copiesForBook.values()) {
                if (!copy.getAvailability()) {
                    throw new IllegalStateException("Book copy is not available.");
                }
            }
            bookCopies.remove(id); // remove all its copies 
            books.remove(id); // remove book from inventory
            boolean remove=bookSearch.removeBook(book);
            System.out.println("Removed book from search status: "+ remove);

        }
        public boolean removeBookCopy(long bookId, long copyId) {
            Map<Long, BookCopy> copiesForBook = bookCopies.get(bookId);

            if (copiesForBook == null) {
                throw new IllegalArgumentException("No copies found for book: " + bookId);
            }
            BookCopy copy = copiesForBook.get(copyId);
            if (copy == null) {
                throw new IllegalArgumentException("Copy " + copyId + " not found for book " + bookId);
            }

            if (!copy.getAvailability()) {
                throw new IllegalStateException("Cannot remove a borrowed copy: " + copyId);
            }
            copiesForBook.remove(copyId);
            if (copiesForBook.isEmpty()) {
                bookCopies.remove(bookId);
            }
            System.out.println("Removed copy " + copyId + " of book " + bookId);
            return true;
        }

        public Book searchBookById(long bookId)
        {
            return books.get(bookId);
        }


    }

    // A tree map DS to imlement a Book search (remember this pattern for searching)
    // Please mention the time complexity for lookups and insertions for each of the data structure.
    class BookSearch{ 
        private TreeMap<String,List<Book>> books;
        private EnumMap<Genre,List<Book>> genreBooks;
        private Map<String,List<Book>> authors;
        // key is string whihc is the title and not the id, this is because we are doing lookup of Title and not id

        BookSearch()
        {
            books=new TreeMap<>();
            genreBooks= new EnumMap<>(Genre.class);
            authors = new HashMap<>();
        }
        public void insertBook(Book book)
        {
            String key=book.getTitle().toLowerCase();
            Genre g=book.getGenre();
            String autherName=book.getAuthor();
            books.computeIfAbsent(key, k-> new ArrayList<>()).add(book);// insert the book if not present with this title
            genreBooks.computeIfAbsent(g, k -> new ArrayList<>()).add(book);
            authors.computeIfAbsent(autherName, k-> new ArrayList<>()).add(book);
        }
        public List<Book> searchByPrefix(String prefix)
        {
            String startKey=prefix.toLowerCase();
            String endKey=startKey+ Character.MAX_VALUE;

            List<Book> res=new ArrayList<>();
            for(List<Book> bookList:books.subMap(startKey,true,endKey,true).values())
            {
                res.addAll(bookList);
            }
            return res;
        }
        public List<Book> searchByGenre(Genre g)
        {
            List<Book> books=genreBooks.get(g);
            return books;
        }
        public List<Book> searchByAuthorname(String autherName)
        {
            List<Book> books=authors.get(autherName);
            return books;
        }
        // remove book from searching options 
        public boolean removeBook(Book book)
        {
            long id=book.getId();
            boolean removeFromTitle= removeFromIndex(books, book.getTitle(), id);
            boolean removeFromGenre= removeFromIndex(genreBooks, book.getGenre(), id);
            boolean removeFromAuthor= removeFromIndex(authors, book.getAuthor(), id);

            return removeFromAuthor || removeFromGenre || removeFromTitle;
        }
        // The helper works with the TreeMap, EnumMap, and ordinary Map because all implement Map<K, List<Book>>. 
        // It removes by book ID 
        private <K> boolean removeFromIndex(Map<K, List<Book>> index, K key, long bookId) 
        {
            List<Book> matchingBooks = index.get(key);
            if (matchingBooks == null) {
                return false;
            }
            boolean removed = matchingBooks.removeIf(indexedBook -> indexedBook.getId() == bookId);
            if (matchingBooks.isEmpty()) {
                index.remove(key);
            }
            return removed;
        }
    }

    class LibraryManager{
        private final static double overduePricePerDay=5.00;
        private final static long maxDuration=14;
        private BookSearch bookSearch;
        private Inventory inventory;
        private PaymentStrategy paymentStrategy;


        public LibraryManager()
        {
            bookSearch=new BookSearch();
            inventory=new Inventory();
        }
        public void addBookToInventory(Book book){ inventory.addBook(book); }
        public void removeBookFromInventory(Book book) { inventory.removeBook(book);}

        public void searchByPrefix(String prefix)
        {
            List<Book> bookList =bookSearch.searchByPrefix(prefix);
            System.out.println("Search by prefix results for prefix: "+ prefix);
            printBooks(bookList);
        }
        public void searchByAuthor(String author)
        {
            List<Book> bookList =bookSearch.searchByAuthorname(author);
            System.out.println("Search by Author name: "+ author);
            printBooks(bookList);
        }
        public void searchByGenre(Genre genre)
        {
            List<Book> bookList =bookSearch.searchByGenre(genre);
            System.out.println("Search by Gnere: "+ genre);
            printBooks(bookList);
        }
        public void printBooks(List<Book> books)
        {
            System.out.println("The books are:");
            for(Book b: books)
            {
                System.out.println("Book name: "+b.getTitle()+" Author: "+b.getAuthor()+ " Genre: "+b.getGenre()+ " Rent Amt:" +b.getAmt());
            }
        }

        public void borrowBook(BookCopy bookCopy,User user)
        {
            long bookId=bookCopy.getBookIdForCopy();
            long copyId=bookCopy.getId();
            boolean canBorrow=user.canBorrowBook();
            if(!canBorrow)
            {
                System.out.println("User canot add more boks , they already have max books");
                return;
            }
            boolean borrow=inventory.removeBookCopy(bookId, copyId);
            if(borrow && canBorrow)
            {
                LocalDateTime time =LocalDateTime.now();
                try {
                    user.borrowBook(copyId, time);
                } catch (IllegalStateException e) {
                    System.out.println("User is unable to borrow book");
                }
               
            }
            else{
                System.out.println("Cannot borror book from inventory");
            }
        }
        public void addBookAfterBorrowing(BookCopy bookCopy, User user)
        {
            // To get metadta for booking and fine collection :
            // 1 get all ids
            long bookId=bookCopy.getBookIdForCopy();
            long copyId=bookCopy.getId();
            // get the actual Book to determine the rent amt under 14 days
            Book book=inventory.searchBookById(bookId);
            double rent=book.getAmt();

            // duration and removing the book from the user
            Duration elapsed= user.returnBook(copyId,LocalDateTime.now());
            long days=elapsed.toDays();
            if (!elapsed.minusDays(days).isZero()) {
                days++; // increment the day if used for more extra hours
                // example if rented for 2 days and 5 hours charge for 3 days
            }
            if(days>maxDuration)
            {
                rent = rent + (days-maxDuration)*overduePricePerDay;
                // confirm if this is not lossy conversion
            }


        }

        public void paymentRent(double amount)
        {
            paymentStrategy.pay(amount);
        }

        

    }
public class LibraryManagement {

    public static  void main(String []args)
    {

    }

}
