# Library Management System (Core Java)

A console-based Library Management System built entirely in **Core Java** —
no database, no GUI framework. It supports Admin and Member roles, book and
member management, borrowing/returning with a due-date and fine system, and
persistent storage using plain text files.

Resume line this project supports:
> Designed a Library Management System in Java to manage books, members,
> borrowing, returns, and fine calculation. Utilized object-oriented
> programming, Java Collections, and persistent file storage.

## Features

**Admin**
- Secure login (username/password)
- Add / update / delete / view books
- Search books by ID, title, author, or category
- Add / update / delete / view members
- View currently borrowed books
- View overdue books
- View total fines collected

**Member**
- Login (Member ID + password)
- View available books
- Search books
- Borrow a book (max 3 at a time, 14-day borrow period)
- Return a book (auto fine calculation: ₹5/day after due date)
- View currently borrowed books
- View full borrowing history
- View pending fine on overdue books

## Folder Structure

```
library-management/
├── src/
│   ├── Main.java              # Application entry point / console menus
│   ├── SampleData.java        # Seeds 15 sample books + 10 sample members on first run
│   ├── model/
│   │   ├── Book.java
│   │   ├── Member.java
│   │   └── BorrowRecord.java
│   ├── service/
│   │   ├── BookService.java
│   │   ├── MemberService.java
│   │   └── BorrowService.java
│   ├── storage/
│   │   └── FileManager.java
│   ├── util/
│   │   ├── Validation.java
│   │   └── Menu.java
│   └── exception/
│       ├── BookNotFoundException.java
│       ├── MemberNotFoundException.java
│       ├── BookNotAvailableException.java
│       ├── BorrowLimitExceededException.java
│       └── InvalidMemberException.java
├── data/                      # Auto-created text files (persistent storage)
│   ├── books.txt
│   ├── members.txt
│   └── borrow_records.txt
└── README.md
```

## Technologies Used

- Java 17+ (Core Java, no external libraries)
- Object-Oriented Programming: encapsulation, constructor overloading,
  `Comparable` for sorting, custom checked exceptions
- Java Collections Framework: `ArrayList`
- `java.time.LocalDate` and `ChronoUnit` for due dates / overdue calculation
- File I/O: `BufferedReader` / `BufferedWriter` for pipe-delimited (`|`) text
  storage, so data survives an application restart

## How to Compile

From inside the `library-management` folder:

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
```

(On Windows PowerShell, replace the second line with:
`javac -d out (Get-ChildItem -Recurse -Filter *.java src).FullName`)

## How to Run

Still from the `library-management` folder (so the `data/` folder is created
alongside `src/`, not inside `out/`):

```bash
java -cp out Main
```

On first run, the app auto-seeds **15 sample books** and **10 sample
members** into `data/`. All member sample accounts use the password
`pass123`. The admin login is:

```
Username: admin
Password: admin123
```

## Sample Usage

```
========================================
      LIBRARY MANAGEMENT SYSTEM
========================================
1. Admin Login
2. Member Login
3. Exit
Enter your choice: 2
Member ID: 1
Password: pass123
Login successful. Welcome, Arjun Sharma!

---------------- MEMBER MENU ----------------
1. View Available Books
2. Search Book
3. Borrow Book
4. Return Book
5. View Borrowed Books
6. View Borrow History
7. View Pending Fine
8. Logout
Enter your choice: 3
Enter Book ID to borrow: 1
Book borrowed successfully! Due date: 2026-08-02
```

## Screenshots

*(Add screenshots of your terminal here once you've run the project locally,
e.g. `screenshots/admin-menu.png`, `screenshots/borrow-flow.png`.)*

## Notes

- Data files (`data/books.txt`, `data/members.txt`, `data/borrow_records.txt`)
  are created automatically the first time the app runs — no manual setup
  needed.
- Since there is no database, member login uses a simple password field
  stored alongside the member record (set when the admin creates the member).
- Fine rate and borrow period are configurable in one place:
  `BorrowRecord.FINE_PER_DAY` and `BorrowRecord.BORROW_PERIOD_DAYS`.
