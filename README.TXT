PROJECT TITLE: Excel Academy Tuition Centre (EATC) Booking System

PURPOSE OF PROJECT:
7COM1025 coursework. A small Java program for managing weekend tuition
lesson bookings. Students can book, change, cancel and attend lessons and
leave a review with a rating. The centre can print a report of the number
of students per lesson with the average rating, and the subject that
generated the most income.

VERSION / DATE: June 2026

AUTHOR: Chandrakanth Chilukuri (25022689)

HOW TO START THIS PROJECT:
Open this folder in BlueJ and click Compile. Right-click Runner and run
main() to see all the features demonstrated. To run the tests, right-click
TuitionCentreTest and choose Test All. To build the jar, use
Project > Create Jar File and choose Runner as the main class.

CLASSES:
  TuitionCentre  - holds the data and all the booking rules
  Student        - a student and their details
  Subject        - a subject and its price
  Lesson         - one lesson (max 4 students)
  Booking        - links a student to a lesson
  Review         - a rating (1-5) and comment
  ReportGenerator- builds the two reports
  Runner         - sample data and the demonstration
  Gender, SessionDay, TimeSlot, BookingStatus - enums
  TuitionCentreTest - the JUnit tests

NOTES:
Everything is kept in memory (no database needed). The main rules are:
each lesson holds at most 4 students, a student cannot have two lessons at
the same time, a booking can only be changed to another lesson of the same
subject, and a review can only be left after attending.
