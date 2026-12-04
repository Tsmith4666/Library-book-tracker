# Library Book Tracker

Java console app that tracks book copies, shelf availability, and which student has each copy, using arrays only.

Solo project for a programming course at the University of North Carolina at Pembroke, Fall 2026.

See the full project report in [docs/Library_Copy_Tracker_Report.pdf](docs/Library_Copy_Tracker_Report.pdf).

## Features
- Menu-driven interface
- Stores up to 30 unique books with total and available copy counts
- Display, search by book ID, borrow, return, and sort books
- Rules enforced: a copy must be available, each student can hold at most 3 books, and a book can only be returned by a student who borrowed it
- Blocks a student from borrowing a second copy of a book they already hold
- Reports totals of available and borrowed copies, and the most frequently borrowed book

## How it works
All data is kept in memory in arrays (no database or file storage), so records reset when the program closes. Book data uses parallel arrays, and active borrows are stored in record arrays sized so they can never overflow.

## Testing
The program was tested with 20 automated test cases covering normal and invalid input, and all 20 passed. Details are in the report.

## How to run
1. Install the Java JDK.
2. Compile: `java LibraryTracker.java`
3. Run: `java LibraryTracker`

## Author
Tracey Smith
