import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One tuition lesson: a subject on a given date and time slot, with a limit of
 * four students. A lesson keeps its own bookings and reviews.
 *
 * @author Chandrakanth Chilukuri
 */
public class Lesson {
    public static final int MAX_CAPACITY = 4;

    private final String lessonId;
    private final Subject subject;
    private final LocalDate date;
    private final SessionDay day;
    private final TimeSlot timeSlot;
    private final int capacity;
    private final List<Booking> bookings;
    private final List<Review> reviews;

    /**
     * Create a lesson with the standard capacity of four students.
     *
     * @param lessonId a unique id, e.g. "ENG-W1-SAT-AM"
     * @param subject  the subject taught
     * @param date     the calendar date of the lesson
     * @param day      the day of the weekend
     * @param timeSlot the time slot (morning or afternoon)
     */
    public Lesson(String lessonId, Subject subject, LocalDate date,
                  SessionDay day, TimeSlot timeSlot) {
        if (lessonId == null || lessonId.trim().isEmpty()) {
            throw new IllegalArgumentException("Lesson id must not be empty.");
        }
        if (subject == null || date == null || day == null || timeSlot == null) {
            throw new IllegalArgumentException("Lesson needs a subject, date, day and slot.");
        }
        this.lessonId = lessonId.trim();
        this.subject = subject;
        this.date = date;
        this.day = day;
        this.timeSlot = timeSlot;
        this.capacity = MAX_CAPACITY;
        this.bookings = new ArrayList<Booking>();
        this.reviews = new ArrayList<Review>();
    }

    /** @return the unique lesson id */
    public String getLessonId() {
        return lessonId;
    }

    /** @return the subject taught */
    public Subject getSubject() {
        return subject;
    }

    /** @return the calendar date of the lesson */
    public LocalDate getDate() {
        return date;
    }

    /** @return the day of the weekend */
    public SessionDay getDay() {
        return day;
    }

    /** @return the time slot */
    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    /** @return the maximum number of students (4) */
    public int getCapacity() {
        return capacity;
    }

    /**
     * The number of students currently holding a place; cancelled bookings do
     * not count because their place has been released.
     *
     * @return the count of active bookings
     */
    public int getBookedCount() {
        int count = 0;
        for (Booking b : bookings) {
            if (b.isActive()) {
                count++;
            }
        }
        return count;
    }

    /** @return the number of students who have been checked in */
    public int getAttendedCount() {
        int count = 0;
        for (Booking b : bookings) {
            if (b.getStatus() == BookingStatus.ATTENDED) {
                count++;
            }
        }
        return count;
    }

    /** @return true if there is at least one free place */
    public boolean hasSpace() {
        return getBookedCount() < capacity;
    }

    /**
     * Add a booking to this lesson. Called by TuitionCentre after the capacity
     * and conflict checks have passed.
     *
     * @param booking the booking to add
     */
    public void addBooking(Booking booking) {
        bookings.add(booking);
    }

    /**
     * Remove a booking from this lesson (used when changing or cancelling).
     *
     * @param booking the booking to remove
     */
    public void removeBooking(Booking booking) {
        bookings.remove(booking);
    }

    /**
     * Add a review for this lesson.
     *
     * @param review the review to add
     */
    public void addReview(Review review) {
        reviews.add(review);
    }

    /** @return a read-only view of the bookings on this lesson */
    public List<Booking> getBookings() {
        return Collections.unmodifiableList(bookings);
    }

    /** @return a read-only view of the reviews for this lesson */
    public List<Review> getReviews() {
        return Collections.unmodifiableList(reviews);
    }

    /** @return the average of all ratings, or 0.0 if there are no reviews */
    public double getAverageRating() {
        if (reviews.isEmpty()) {
            return 0.0;
        }
        int total = 0;
        for (Review r : reviews) {
            total += r.getRating();
        }
        return (double) total / reviews.size();
    }

    /**
     * Two lessons clash if they are on the same date and time slot. This is the
     * basis of the rule that a student cannot hold two bookings at the same time.
     *
     * @param other the lesson to compare with
     * @return true if both lessons share the same date and slot
     */
    public boolean isSameSession(Lesson other) {
        if (other == null) {
            return false;
        }
        return date.equals(other.date) && timeSlot == other.timeSlot;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Lesson)) {
            return false;
        }
        return lessonId.equalsIgnoreCase(((Lesson) other).lessonId);
    }

    @Override
    public int hashCode() {
        return lessonId.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return lessonId + " | " + date + " " + day + " " + timeSlot
                + " | " + subject.getName()
                + " | " + getBookedCount() + "/" + capacity + " booked";
    }
}
