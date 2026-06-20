import java.time.LocalDate;

/**
 * Sets up the sample data and runs through all the features so they can be seen
 * working (and recorded for the video). Sample data: 4 subjects, 10 students and
 * 8 weekends of timetable.
 *
 * @author Chandrakanth Chilukuri
 */
public class Runner {

    // The first weekend starts Saturday 6 June 2026; four weekends later the
    // Sunday is 28 June 2026. These bound the "after four weekends" report.
    private static final LocalDate FIRST_SATURDAY = LocalDate.of(2026, 6, 6);
    private static final LocalDate FOURTH_WEEKEND_END = LocalDate.of(2026, 6, 28);

    public static void main(String[] args) {
        TuitionCentre centre = new TuitionCentre();
        setUpSubjects(centre);
        setUpStudents(centre);
        setUpTimetable(centre);

        ReportGenerator reports = new ReportGenerator(centre);

        System.out.println("Excel Academy Tuition Centre - booking system");
        System.out.println("Subjects: " + centre.getSubjects().size()
                + ", Students: " + centre.getStudents().size()
                + ", Lessons: " + centre.getLessons().size());

        showTimetable(centre);
        bookingDemo(centre);
        changeDemo(centre);
        cancelDemo(centre);
        attendAndReviewDemo(centre);
        errorDemo(centre);
        moreActivityForReports(centre);

        // Reports after the first four weekends, as required by the brief.
        System.out.println();
        System.out.println("Reports after four weekends (" + FIRST_SATURDAY + " to " + FOURTH_WEEKEND_END + ")");
        System.out.println("======================================================");
        System.out.println(reports.generateLessonReport(FIRST_SATURDAY, FOURTH_WEEKEND_END));
        System.out.println(reports.generateHighestIncomeReport(FIRST_SATURDAY, FOURTH_WEEKEND_END));

        // Whole-period reports across all eight weekends.
        System.out.println();
        System.out.println("Reports across all eight weekends");
        System.out.println("=================================");
        System.out.println(reports.generateLessonReport());
        System.out.println(reports.generateHighestIncomeReport());
    }

    // ---- sample data ----

    private static void setUpSubjects(TuitionCentre centre) {
        centre.addSubject(new Subject("English", 25.00));
        centre.addSubject(new Subject("Math", 30.00));
        centre.addSubject(new Subject("Verbal Reasoning", 28.00));
        centre.addSubject(new Subject("Non-verbal Reasoning", 32.00));
    }

    private static void setUpStudents(TuitionCentre centre) {
        centre.addStudent(new Student("S01", "Aisha Khan", Gender.FEMALE,
                LocalDate.of(2014, 3, 9), "12 Oak Road, Hatfield", "07700 900111"));
        centre.addStudent(new Student("S02", "Ben Carter", Gender.MALE,
                LocalDate.of(2013, 7, 21), "5 Elm Street, St Albans", "07700 900222"));
        centre.addStudent(new Student("S03", "Chloe Evans", Gender.FEMALE,
                LocalDate.of(2014, 11, 2), "88 Pine Avenue, Welwyn", "07700 900333"));
        centre.addStudent(new Student("S04", "Daniel Okoro", Gender.MALE,
                LocalDate.of(2013, 1, 30), "3 Birch Close, Hatfield", "07700 900444"));
        centre.addStudent(new Student("S05", "Ella Wright", Gender.FEMALE,
                LocalDate.of(2014, 6, 14), "27 Maple Drive, Potters Bar", "07700 900555"));
        centre.addStudent(new Student("S06", "Faisal Ahmed", Gender.MALE,
                LocalDate.of(2013, 9, 5), "19 Cedar Lane, Hatfield", "07700 900666"));
        centre.addStudent(new Student("S07", "Grace Lin", Gender.FEMALE,
                LocalDate.of(2014, 2, 18), "41 Willow Way, St Albans", "07700 900777"));
        centre.addStudent(new Student("S08", "Harry Patel", Gender.MALE,
                LocalDate.of(2013, 12, 24), "7 Ash Grove, Welwyn", "07700 900888"));
        centre.addStudent(new Student("S09", "Isla Murphy", Gender.FEMALE,
                LocalDate.of(2014, 8, 11), "63 Hazel Road, Hatfield", "07700 900999"));
        centre.addStudent(new Student("S10", "Jacob Reid", Gender.MALE,
                LocalDate.of(2013, 4, 3), "2 Rowan Court, Potters Bar", "07700 901000"));
    }

    // Eight weekends. Each weekend: English Sat morning, Math Sat afternoon,
    // Verbal Reasoning Sun morning, Non-verbal Reasoning Sun afternoon.
    private static void setUpTimetable(TuitionCentre centre) {
        for (int w = 0; w < 8; w++) {
            LocalDate sat = FIRST_SATURDAY.plusDays(7L * w);
            LocalDate sun = sat.plusDays(1);
            int n = w + 1;
            centre.addLesson(new Lesson("ENG-W" + n + "-SAT-AM",
                    centre.findSubjectByName("English"), sat, SessionDay.SATURDAY, TimeSlot.MORNING));
            centre.addLesson(new Lesson("MAT-W" + n + "-SAT-PM",
                    centre.findSubjectByName("Math"), sat, SessionDay.SATURDAY, TimeSlot.AFTERNOON));
            centre.addLesson(new Lesson("VR-W" + n + "-SUN-AM",
                    centre.findSubjectByName("Verbal Reasoning"), sun, SessionDay.SUNDAY, TimeSlot.MORNING));
            centre.addLesson(new Lesson("NVR-W" + n + "-SUN-PM",
                    centre.findSubjectByName("Non-verbal Reasoning"), sun, SessionDay.SUNDAY, TimeSlot.AFTERNOON));
        }
    }

    // ---- demonstration ----

    private static void showTimetable(TuitionCentre centre) {
        System.out.println();
        System.out.println("1. Timetable (English lessons across the 8 weekends)");
        System.out.print(centre.viewTimetableBySubject("English"));
    }

    private static void bookingDemo(TuitionCentre centre) {
        System.out.println();
        System.out.println("2. Book a lesson");
        Booking booking = centre.bookLesson("S01", "ENG-W1-SAT-AM");
        System.out.println("Booked: " + booking);
        System.out.println("Lesson now: " + centre.findLessonById("ENG-W1-SAT-AM"));
    }

    private static void changeDemo(TuitionCentre centre) {
        System.out.println();
        System.out.println("3. Change a booking (same subject, different weekend)");
        Booking booking = centre.bookLesson("S02", "ENG-W1-SAT-AM");
        System.out.println("Before: " + booking);
        centre.changeBooking(booking.getBookingId(), "ENG-W2-SAT-AM");
        System.out.println("After:  " + booking);
    }

    private static void cancelDemo(TuitionCentre centre) {
        System.out.println();
        System.out.println("4. Cancel a booking");
        Booking booking = centre.bookLesson("S03", "MAT-W1-SAT-PM");
        System.out.println("Booked, seats used: " + centre.findLessonById("MAT-W1-SAT-PM").getBookedCount());
        centre.cancelBooking(booking.getBookingId());
        System.out.println("Cancelled, seats used: " + centre.findLessonById("MAT-W1-SAT-PM").getBookedCount());
    }

    private static void attendAndReviewDemo(TuitionCentre centre) {
        System.out.println();
        System.out.println("5. Check in and review");
        Booking booking = centre.bookLesson("S04", "VR-W1-SUN-AM");
        centre.checkIn(booking.getBookingId());
        System.out.println("Checked in: " + booking);
        Review review = centre.addReview("S04", "VR-W1-SUN-AM", 5, "Very clear teaching.");
        System.out.println("Review: " + review);
    }

    // Show that the wrong actions are blocked. Each one prints the reason.
    private static void errorDemo(TuitionCentre centre) {
        System.out.println();
        System.out.println("6. Things that should not be allowed");

        // Fill a lesson, then try a fifth booking.
        centre.bookLesson("S05", "NVR-W1-SUN-PM");
        centre.bookLesson("S06", "NVR-W1-SUN-PM");
        centre.bookLesson("S07", "NVR-W1-SUN-PM");
        centre.bookLesson("S08", "NVR-W1-SUN-PM");
        try {
            centre.bookLesson("S09", "NVR-W1-SUN-PM");
        } catch (IllegalStateException e) {
            System.out.println("Overbook a full lesson: " + e.getMessage());
        }

        // Book the same session twice (a time clash).
        centre.bookLesson("S10", "VR-W2-SUN-AM");
        try {
            centre.bookLesson("S10", "VR-W2-SUN-AM");
        } catch (IllegalStateException e) {
            System.out.println("Clashing booking: " + e.getMessage());
        }

        // Try to change to a different subject.
        Booking english = centre.bookLesson("S10", "ENG-W3-SAT-AM");
        try {
            centre.changeBooking(english.getBookingId(), "MAT-W3-SAT-PM");
        } catch (IllegalStateException e) {
            System.out.println("Change subject: " + e.getMessage());
        }

        // Review a lesson the student did not attend.
        try {
            centre.addReview("S10", "ENG-W3-SAT-AM", 4, "Not attended");
        } catch (IllegalStateException e) {
            System.out.println("Review without attending: " + e.getMessage());
        }

        // Rating outside 1..5.
        Booking attended = centre.bookLesson("S09", "ENG-W4-SAT-AM");
        centre.checkIn(attended.getBookingId());
        try {
            centre.addReview("S09", "ENG-W4-SAT-AM", 6, "Too high");
        } catch (IllegalArgumentException e) {
            System.out.println("Rating of 6: " + e.getMessage());
        }
    }

    // More bookings, attendances and reviews within the first four weekends so
    // both reports have meaningful numbers in them.
    private static void moreActivityForReports(TuitionCentre centre) {
        attendAndReview(centre, "S01", "ENG-W2-SAT-AM", 4, "Good session.");
        attendAndReview(centre, "S02", "ENG-W3-SAT-AM", 5, "Excellent.");
        attendAndReview(centre, "S03", "ENG-W4-SAT-AM", 3, "Ok.");
        attendAndReview(centre, "S04", "MAT-W2-SAT-PM", 4, "Helpful.");
        attendAndReview(centre, "S05", "MAT-W3-SAT-PM", 5, "Loved it.");
        attendAndReview(centre, "S06", "VR-W2-SUN-AM", 4, "Clear.");
        attendAndReview(centre, "S07", "NVR-W2-SUN-PM", 5, "Brilliant.");
        attendAndReview(centre, "S08", "NVR-W3-SUN-PM", 4, "Engaging.");

        // A couple of later bookings (weekends 6 and 7) so the four-weekend
        // report visibly differs from the all-weekends report.
        centre.bookLesson("S09", "ENG-W6-SAT-AM");
        centre.bookLesson("S10", "MAT-W7-SAT-PM");
    }

    private static void attendAndReview(TuitionCentre centre, String studentId,
                                        String lessonId, int rating, String comment) {
        Booking booking = centre.bookLesson(studentId, lessonId);
        centre.checkIn(booking.getBookingId());
        centre.addReview(studentId, lessonId, rating, comment);
    }
}
