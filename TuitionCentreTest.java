import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

import java.time.LocalDate;

/**
 * Tests for the booking system. Every rule has at least one test that it works
 * and one test that the wrong input is rejected. A fresh centre is built before
 * each test so the tests do not affect each other.
 *
 * @author Chandrakanth Chilukuri
 */
public class TuitionCentreTest {
    private TuitionCentre centre;
    private ReportGenerator reports;

    private static final LocalDate SAT_1 = LocalDate.of(2026, 6, 6);
    private static final LocalDate SAT_2 = LocalDate.of(2026, 6, 13);

    @Before
    public void setUp() {
        centre = new TuitionCentre();
        reports = new ReportGenerator(centre);

        centre.addSubject(new Subject("English", 25.00));
        centre.addSubject(new Subject("Math", 30.00));

        for (int i = 1; i <= 6; i++) {
            String id = String.format("S%02d", i);
            centre.addStudent(new Student(id, "Student " + i, Gender.OTHER,
                    LocalDate.of(2014, 1, 1), "Address " + i, "07700 9000" + i));
        }

        // ENG1 and ENG2 are English in different sessions; MAT1 is Math.
        centre.addLesson(new Lesson("ENG1", centre.findSubjectByName("English"),
                SAT_1, SessionDay.SATURDAY, TimeSlot.MORNING));
        centre.addLesson(new Lesson("ENG2", centre.findSubjectByName("English"),
                SAT_2, SessionDay.SATURDAY, TimeSlot.MORNING));
        centre.addLesson(new Lesson("MAT1", centre.findSubjectByName("Math"),
                SAT_1, SessionDay.SATURDAY, TimeSlot.AFTERNOON));
    }

    // ---- booking ----

    @Test
    public void bookLessonCreatesActiveBooking() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        assertNotNull(booking);
        assertEquals("S01", booking.getStudent().getStudentId());
        assertEquals(BookingStatus.BOOKED, booking.getStatus());
        assertTrue(booking.isActive());
        assertEquals(1, centre.findLessonById("ENG1").getBookedCount());
    }

    @Test(expected = IllegalArgumentException.class)
    public void bookWithUnknownStudentThrows() {
        centre.bookLesson("UNKNOWN", "ENG1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void bookWithUnknownLessonThrows() {
        centre.bookLesson("S01", "NOPE");
    }

    @Test(expected = IllegalStateException.class)
    public void bookFullLessonThrows() {
        centre.bookLesson("S01", "ENG1");
        centre.bookLesson("S02", "ENG1");
        centre.bookLesson("S03", "ENG1");
        centre.bookLesson("S04", "ENG1");   // full (capacity 4)
        centre.bookLesson("S05", "ENG1");   // throws
    }

    @Test
    public void lessonFillsToExactlyFour() {
        centre.bookLesson("S01", "ENG1");
        centre.bookLesson("S02", "ENG1");
        centre.bookLesson("S03", "ENG1");
        centre.bookLesson("S04", "ENG1");
        assertEquals(4, centre.findLessonById("ENG1").getBookedCount());
        assertFalse(centre.findLessonById("ENG1").hasSpace());
    }

    @Test(expected = IllegalStateException.class)
    public void bookSameSessionTwiceThrows() {
        centre.bookLesson("S01", "ENG1");
        centre.bookLesson("S01", "ENG1");   // same student, same time
    }

    @Test
    public void studentMayBookDifferentSessions() {
        centre.bookLesson("S01", "ENG1");   // Saturday morning
        Booking second = centre.bookLesson("S01", "MAT1");   // Saturday afternoon
        assertNotNull(second);
        assertEquals(2, countActiveBookings("S01"));
    }

    // ---- change ----

    @Test
    public void changeBookingMovesSeatAndKeepsId() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        String id = booking.getBookingId();
        centre.changeBooking(id, "ENG2");

        assertEquals("ENG2", booking.getLesson().getLessonId());
        assertEquals(BookingStatus.CHANGED, booking.getStatus());
        assertEquals(0, centre.findLessonById("ENG1").getBookedCount());
        assertEquals(1, centre.findLessonById("ENG2").getBookedCount());
        assertEquals(id, booking.getBookingId());   // id unchanged
    }

    @Test(expected = IllegalStateException.class)
    public void changeToDifferentSubjectThrows() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        centre.changeBooking(booking.getBookingId(), "MAT1");   // English -> Math
    }

    @Test(expected = IllegalStateException.class)
    public void changeToSameLessonThrows() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        centre.changeBooking(booking.getBookingId(), "ENG1");
    }

    @Test(expected = IllegalStateException.class)
    public void changeToFullLessonThrows() {
        centre.bookLesson("S01", "ENG2");
        centre.bookLesson("S02", "ENG2");
        centre.bookLesson("S03", "ENG2");
        centre.bookLesson("S04", "ENG2");   // ENG2 full
        Booking booking = centre.bookLesson("S05", "ENG1");
        centre.changeBooking(booking.getBookingId(), "ENG2");
    }

    @Test(expected = IllegalStateException.class)
    public void changeCancelledBookingThrows() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        centre.cancelBooking(booking.getBookingId());
        centre.changeBooking(booking.getBookingId(), "ENG2");
    }

    @Test(expected = IllegalArgumentException.class)
    public void changeUnknownBookingThrows() {
        centre.changeBooking("B999", "ENG2");
    }

    // ---- cancel ----

    @Test
    public void cancelReleasesSeat() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        centre.cancelBooking(booking.getBookingId());
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertFalse(booking.isActive());
        assertEquals(0, centre.findLessonById("ENG1").getBookedCount());
    }

    @Test(expected = IllegalStateException.class)
    public void cancelTwiceThrows() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        centre.cancelBooking(booking.getBookingId());
        centre.cancelBooking(booking.getBookingId());
    }

    @Test
    public void seatFreedByCancelCanBeReused() {
        centre.bookLesson("S01", "ENG1");
        centre.bookLesson("S02", "ENG1");
        centre.bookLesson("S03", "ENG1");
        Booking fourth = centre.bookLesson("S04", "ENG1");   // full
        centre.cancelBooking(fourth.getBookingId());          // free a seat
        Booking reused = centre.bookLesson("S05", "ENG1");
        assertNotNull(reused);
        assertEquals(4, centre.findLessonById("ENG1").getBookedCount());
    }

    // ---- check-in ----

    @Test
    public void checkInMarksAttended() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        centre.checkIn(booking.getBookingId());
        assertEquals(BookingStatus.ATTENDED, booking.getStatus());
        assertEquals(1, centre.findLessonById("ENG1").getAttendedCount());
    }

    @Test(expected = IllegalStateException.class)
    public void checkInCancelledBookingThrows() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        centre.cancelBooking(booking.getBookingId());
        centre.checkIn(booking.getBookingId());
    }

    @Test(expected = IllegalStateException.class)
    public void checkInTwiceThrows() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        centre.checkIn(booking.getBookingId());
        centre.checkIn(booking.getBookingId());
    }

    // ---- reviews ----

    @Test
    public void reviewAfterAttendSucceeds() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        centre.checkIn(booking.getBookingId());
        Review review = centre.addReview("S01", "ENG1", 5, "Excellent");
        assertNotNull(review);
        assertEquals(5, review.getRating());
        assertEquals(1, centre.findLessonById("ENG1").getReviews().size());
    }

    @Test(expected = IllegalStateException.class)
    public void reviewWithoutAttendThrows() {
        centre.bookLesson("S01", "ENG1");   // booked but not attended
        centre.addReview("S01", "ENG1", 4, "Should be rejected");
    }

    @Test(expected = IllegalArgumentException.class)
    public void reviewForUnknownStudentThrows() {
        centre.addReview("UNKNOWN", "ENG1", 4, "No such student");
    }

    @Test(expected = IllegalArgumentException.class)
    public void reviewRatingTooHighThrows() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        centre.checkIn(booking.getBookingId());
        centre.addReview("S01", "ENG1", 6, "Out of range");
    }

    @Test(expected = IllegalArgumentException.class)
    public void reviewRatingTooLowThrows() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        centre.checkIn(booking.getBookingId());
        centre.addReview("S01", "ENG1", 0, "Out of range");
    }

    @Test
    public void ratingBoundaryValuesAreAccepted() {
        Booking b1 = centre.bookLesson("S01", "ENG1");
        centre.checkIn(b1.getBookingId());
        assertEquals(1, centre.addReview("S01", "ENG1", 1, "Lowest").getRating());

        Booking b2 = centre.bookLesson("S02", "ENG1");
        centre.checkIn(b2.getBookingId());
        assertEquals(5, centre.addReview("S02", "ENG1", 5, "Highest").getRating());
    }

    @Test
    public void averageRatingIsComputedAcrossReviews() {
        Booking b1 = centre.bookLesson("S01", "ENG1");
        centre.checkIn(b1.getBookingId());
        centre.addReview("S01", "ENG1", 4, "Good");
        Booking b2 = centre.bookLesson("S02", "ENG1");
        centre.checkIn(b2.getBookingId());
        centre.addReview("S02", "ENG1", 2, "Average");
        assertEquals(3.0, centre.findLessonById("ENG1").getAverageRating(), 0.001);
    }

    // ---- income and reports ----

    @Test
    public void incomeIsSumOfActiveBookingPrices() {
        centre.bookLesson("S01", "ENG1");   // 25
        centre.bookLesson("S02", "ENG1");   // 25
        centre.bookLesson("S03", "ENG2");   // 25
        assertEquals(75.0, centre.calculateIncomeForSubject("English"), 0.001);
        assertEquals(0.0, centre.calculateIncomeForSubject("Math"), 0.001);
    }

    @Test
    public void cancelledBookingIsExcludedFromIncome() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        assertEquals(25.0, centre.calculateIncomeForSubject("English"), 0.001);
        centre.cancelBooking(booking.getBookingId());
        assertEquals(0.0, centre.calculateIncomeForSubject("English"), 0.001);
    }

    @Test
    public void incomeForDateRangeOnlyCountsLessonsInRange() {
        centre.bookLesson("S01", "ENG1");   // 6 June, English 25
        centre.bookLesson("S02", "ENG2");   // 13 June, English 25
        // Range covering only 6 June includes ENG1 but not ENG2.
        assertEquals(25.0, centre.calculateIncomeForSubject("English", SAT_1, SAT_1), 0.001);
        // Range covering both weekends includes both.
        assertEquals(50.0, centre.calculateIncomeForSubject("English", SAT_1, SAT_2), 0.001);
    }

    @Test
    public void lessonReportContainsLessonDetails() {
        centre.bookLesson("S01", "ENG1");
        String report = reports.generateLessonReport();
        assertTrue(report.contains("ENG1"));
        assertTrue(report.contains("English"));
    }

    @Test
    public void dateRangeLessonReportExcludesLessonsOutsideRange() {
        String report = reports.generateLessonReport(SAT_1, SAT_1);   // only 6 June
        assertTrue(report.contains("ENG1"));
        assertTrue(report.contains("MAT1"));
        assertFalse(report.contains("ENG2"));   // 13 June, outside the range
    }

    @Test
    public void highestIncomeReportPicksBusiestSubject() {
        centre.bookLesson("S01", "ENG1");   // English 25
        centre.bookLesson("S02", "ENG1");   // English 25
        centre.bookLesson("S03", "ENG2");   // English 25  = 75
        centre.bookLesson("S04", "MAT1");   // Math    30  = 30
        String report = reports.generateHighestIncomeReport();
        assertTrue(report.contains("Highest income subject: English"));
    }

    // ---- registration and object validation ----

    @Test(expected = IllegalArgumentException.class)
    public void duplicateStudentIdRejected() {
        centre.addStudent(new Student("S01", "Clash", Gender.OTHER,
                LocalDate.of(2014, 1, 1), "Address", "07700 900000"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void duplicateSubjectRejected() {
        centre.addSubject(new Subject("English", 99.0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void subjectRejectsNegativePrice() {
        new Subject("Science", -5.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void studentRejectsEmptyName() {
        new Student("S99", "", Gender.MALE, LocalDate.of(2014, 1, 1), "Addr", "07700 900000");
    }

    // ---- further edge cases ----

    @Test(expected = IllegalStateException.class)
    public void changeAttendedBookingThrows() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        centre.checkIn(booking.getBookingId());          // now attended
        centre.changeBooking(booking.getBookingId(), "ENG2");
    }

    @Test
    public void reviewWithEmptyCommentIsAllowed() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        centre.checkIn(booking.getBookingId());
        Review review = centre.addReview("S01", "ENG1", 4, "");
        assertNotNull(review);
        assertEquals("", review.getComment());
    }

    @Test
    public void cancelThenRebookSameSessionIsAllowed() {
        Booking booking = centre.bookLesson("S01", "ENG1");
        centre.cancelBooking(booking.getBookingId());
        Booking again = centre.bookLesson("S01", "ENG1");   // no longer a conflict
        assertNotNull(again);
        assertEquals(1, centre.findLessonById("ENG1").getBookedCount());
    }

    @Test
    public void lessonWithNoReviewsHasZeroAverage() {
        centre.bookLesson("S01", "ENG1");
        assertEquals(0.0, centre.findLessonById("ENG1").getAverageRating(), 0.001);
        assertTrue(centre.findLessonById("ENG1").getReviews().isEmpty());
    }

    // ---- helper ----

    private int countActiveBookings(String studentId) {
        int count = 0;
        for (Booking b : centre.getBookings()) {
            if (b.isActive() && b.getStudent().getStudentId().equalsIgnoreCase(studentId)) {
                count++;
            }
        }
        return count;
    }
}
