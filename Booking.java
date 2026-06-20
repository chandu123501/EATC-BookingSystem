/**
 * Links a student to a lesson and keeps track of the booking status. When a
 * booking is changed the lesson reference is updated but the id stays the same.
 *
 * @author Chandrakanth Chilukuri
 */
public class Booking {
    private final String bookingId;
    private final Student student;
    private Lesson lesson;
    private BookingStatus status;

    /**
     * Create a booking with the initial status BOOKED.
     *
     * @param bookingId a unique id, e.g. "B001"
     * @param student   the student the booking is for
     * @param lesson    the lesson booked
     */
    public Booking(String bookingId, Student student, Lesson lesson) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking id must not be empty.");
        }
        if (student == null || lesson == null) {
            throw new IllegalArgumentException("Booking needs a student and a lesson.");
        }
        this.bookingId = bookingId.trim();
        this.student = student;
        this.lesson = lesson;
        this.status = BookingStatus.BOOKED;
    }

    /** @return the unique booking id */
    public String getBookingId() {
        return bookingId;
    }

    /** @return the student the booking is for */
    public Student getStudent() {
        return student;
    }

    /** @return the lesson the booking currently applies to */
    public Lesson getLesson() {
        return lesson;
    }

    /**
     * Move the booking to a different lesson (used when changing a booking).
     *
     * @param lesson the new lesson
     */
    public void setLesson(Lesson lesson) {
        this.lesson = lesson;
    }

    /** @return the current status of the booking */
    public BookingStatus getStatus() {
        return status;
    }

    /**
     * Update the booking status.
     *
     * @param status the new status
     */
    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    /** @return true while the booking still holds a place (not cancelled) */
    public boolean isActive() {
        return status != BookingStatus.CANCELLED;
    }

    @Override
    public String toString() {
        return bookingId + " | " + student.getStudentId()
                + " | " + lesson.getLessonId() + " | " + status;
    }
}
