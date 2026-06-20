import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The main class of the system. It holds all the students, subjects, lessons,
 * bookings and reviews, and contains the booking rules (capacity, time
 * conflicts, same-subject changes and so on). Keeping the rules in one place
 * means the other classes stay simple.
 *
 * @author Chandrakanth Chilukuri
 */
public class TuitionCentre {
    private final List<Student> students;
    private final List<Subject> subjects;
    private final List<Lesson> lessons;
    private final List<Booking> bookings;
    private final List<Review> reviews;
    private int bookingCounter;

    /** Create an empty tuition centre. */
    public TuitionCentre() {
        students = new ArrayList<Student>();
        subjects = new ArrayList<Subject>();
        lessons = new ArrayList<Lesson>();
        bookings = new ArrayList<Booking>();
        reviews = new ArrayList<Review>();
        bookingCounter = 1;
    }

    // --- setting up the data ---

    /**
     * Register a student.
     *
     * @param student the student to add (its id must be unique)
     */
    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student must not be null.");
        }
        if (findStudentById(student.getStudentId()) != null) {
            throw new IllegalArgumentException("Student id already exists: " + student.getStudentId());
        }
        students.add(student);
    }

    /**
     * Register a subject.
     *
     * @param subject the subject to add (its name must be unique)
     */
    public void addSubject(Subject subject) {
        if (subject == null) {
            throw new IllegalArgumentException("Subject must not be null.");
        }
        if (findSubjectByName(subject.getName()) != null) {
            throw new IllegalArgumentException("Subject already exists: " + subject.getName());
        }
        subjects.add(subject);
    }

    /**
     * Add a lesson to the timetable.
     *
     * @param lesson the lesson to add (its id must be unique)
     */
    public void addLesson(Lesson lesson) {
        if (lesson == null) {
            throw new IllegalArgumentException("Lesson must not be null.");
        }
        if (findLessonById(lesson.getLessonId()) != null) {
            throw new IllegalArgumentException("Lesson id already exists: " + lesson.getLessonId());
        }
        lessons.add(lesson);
    }

    // --- lookups ---

    /**
     * Find a student by id.
     *
     * @param studentId the id to look for
     * @return the matching student, or null if none
     */
    public Student findStudentById(String studentId) {
        if (studentId == null) {
            return null;
        }
        for (Student s : students) {
            if (s.getStudentId().equalsIgnoreCase(studentId.trim())) {
                return s;
            }
        }
        return null;
    }

    /**
     * Find a subject by name.
     *
     * @param name the name to look for
     * @return the matching subject, or null if none
     */
    public Subject findSubjectByName(String name) {
        if (name == null) {
            return null;
        }
        for (Subject s : subjects) {
            if (s.getName().equalsIgnoreCase(name.trim())) {
                return s;
            }
        }
        return null;
    }

    /**
     * Find a lesson by id.
     *
     * @param lessonId the id to look for
     * @return the matching lesson, or null if none
     */
    public Lesson findLessonById(String lessonId) {
        if (lessonId == null) {
            return null;
        }
        for (Lesson l : lessons) {
            if (l.getLessonId().equalsIgnoreCase(lessonId.trim())) {
                return l;
            }
        }
        return null;
    }

    /**
     * Find a booking by id.
     *
     * @param bookingId the id to look for
     * @return the matching booking, or null if none
     */
    public Booking findBookingById(String bookingId) {
        if (bookingId == null) {
            return null;
        }
        for (Booking b : bookings) {
            if (b.getBookingId().equalsIgnoreCase(bookingId.trim())) {
                return b;
            }
        }
        return null;
    }

    // --- main operations ---

    /**
     * Book a lesson for a student. Fails if the student or lesson is unknown,
     * the lesson is full, or the student already has a lesson at that time.
     *
     * @param studentId the student making the booking
     * @param lessonId  the lesson to book
     * @return the new booking
     */
    public Booking bookLesson(String studentId, String lessonId) {
        Student student = findStudentById(studentId);
        Lesson lesson = findLessonById(lessonId);

        if (student == null) {
            throw new IllegalArgumentException("Student not found: " + studentId);
        }
        if (lesson == null) {
            throw new IllegalArgumentException("Lesson not found: " + lessonId);
        }
        if (!lesson.hasSpace()) {
            throw new IllegalStateException("Lesson " + lessonId + " is full.");
        }
        if (hasTimeConflict(student, lesson)) {
            throw new IllegalStateException("Student already has a lesson at that time.");
        }

        Booking booking = new Booking(nextBookingId(), student, lesson);
        bookings.add(booking);
        lesson.addBooking(booking);
        return booking;
    }

    /**
     * Move a booking to another lesson. The new lesson must be the same subject
     * (students can't switch subject), must have space and must not clash. A
     * booking that has already been attended cannot be changed.
     *
     * @param bookingId   the booking to change
     * @param newLessonId the lesson to move it to
     * @return the updated booking
     */
    public Booking changeBooking(String bookingId, String newLessonId) {
        Booking booking = findBookingById(bookingId);
        Lesson newLesson = findLessonById(newLessonId);

        if (booking == null) {
            throw new IllegalArgumentException("Booking not found: " + bookingId);
        }
        if (newLesson == null) {
            throw new IllegalArgumentException("Lesson not found: " + newLessonId);
        }
        if (!booking.isActive()) {
            throw new IllegalStateException("Cannot change a cancelled booking.");
        }
        if (booking.getStatus() == BookingStatus.ATTENDED) {
            throw new IllegalStateException("Cannot change a booking that has already been attended.");
        }
        Lesson oldLesson = booking.getLesson();
        if (oldLesson.getLessonId().equalsIgnoreCase(newLesson.getLessonId())) {
            throw new IllegalStateException("Booking is already for that lesson.");
        }
        if (!oldLesson.getSubject().equals(newLesson.getSubject())) {
            throw new IllegalStateException("Cannot change to a different subject.");
        }
        if (!newLesson.hasSpace()) {
            throw new IllegalStateException("Target lesson " + newLessonId + " is full.");
        }
        if (hasTimeConflictExcludingBooking(booking.getStudent(), newLesson, booking)) {
            throw new IllegalStateException("Student already has another lesson at that time.");
        }

        oldLesson.removeBooking(booking);
        booking.setLesson(newLesson);
        booking.setStatus(BookingStatus.CHANGED);
        newLesson.addBooking(booking);
        return booking;
    }

    /**
     * Cancel a booking, which frees its place on the lesson.
     *
     * @param bookingId the booking to cancel
     */
    public void cancelBooking(String bookingId) {
        Booking booking = findBookingById(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found: " + bookingId);
        }
        if (!booking.isActive()) {
            throw new IllegalStateException("Booking is already cancelled.");
        }
        booking.getLesson().removeBooking(booking);
        booking.setStatus(BookingStatus.CANCELLED);
    }

    /**
     * Check a student in when they attend: changes the status from booked to
     * attended.
     *
     * @param bookingId the booking to check in
     */
    public void checkIn(String bookingId) {
        Booking booking = findBookingById(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found: " + bookingId);
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Cannot check in a cancelled booking.");
        }
        if (booking.getStatus() == BookingStatus.ATTENDED) {
            throw new IllegalStateException("Booking is already checked in.");
        }
        booking.setStatus(BookingStatus.ATTENDED);
    }

    /**
     * Add a review. Only allowed if the student actually attended the lesson.
     *
     * @param studentId the student leaving the review
     * @param lessonId  the lesson being reviewed
     * @param rating    a rating from 1 to 5
     * @param comment   a written comment
     * @return the new review
     */
    public Review addReview(String studentId, String lessonId, int rating, String comment) {
        Student student = findStudentById(studentId);
        Lesson lesson = findLessonById(lessonId);

        if (student == null) {
            throw new IllegalArgumentException("Student not found: " + studentId);
        }
        if (lesson == null) {
            throw new IllegalArgumentException("Lesson not found: " + lessonId);
        }
        if (!hasAttended(student, lesson)) {
            throw new IllegalStateException("Student can only review a lesson they attended.");
        }

        Review review = new Review(student, lesson, rating, comment);
        reviews.add(review);
        lesson.addReview(review);
        return review;
    }

    // --- timetable views ---

    /** @return a printable listing of the whole timetable */
    public String viewTimetable() {
        StringBuilder sb = new StringBuilder("Full timetable:\n");
        for (Lesson l : lessons) {
            sb.append(l).append("\n");
        }
        return sb.toString();
    }

    /**
     * @param day the day to list
     * @return a printable listing of the lessons on that day
     */
    public String viewTimetableByDay(SessionDay day) {
        StringBuilder sb = new StringBuilder("Timetable for " + day + ":\n");
        for (Lesson l : lessons) {
            if (l.getDay() == day) {
                sb.append(l).append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * @param subjectName the subject to list
     * @return a printable listing of the lessons for that subject
     */
    public String viewTimetableBySubject(String subjectName) {
        StringBuilder sb = new StringBuilder("Timetable for " + subjectName + ":\n");
        for (Lesson l : lessons) {
            if (l.getSubject().getName().equalsIgnoreCase(subjectName)) {
                sb.append(l).append("\n");
            }
        }
        return sb.toString();
    }

    // --- helpers used by the rules and reports ---

    /**
     * Whether the student already has an active booking at the same time.
     *
     * @param student      the student
     * @param targetLesson the lesson being booked
     * @return true if there is a clash
     */
    public boolean hasTimeConflict(Student student, Lesson targetLesson) {
        return hasTimeConflictExcludingBooking(student, targetLesson, null);
    }

    /**
     * As {@link #hasTimeConflict} but ignores one booking, so the booking being
     * changed does not count as clashing with itself.
     *
     * @param student      the student
     * @param targetLesson the lesson being booked or moved to
     * @param exclude      a booking to ignore (may be null)
     * @return true if there is a clash with a different active booking
     */
    public boolean hasTimeConflictExcludingBooking(Student student, Lesson targetLesson, Booking exclude) {
        for (Booking b : bookings) {
            if (b == exclude || !b.isActive()) {
                continue;
            }
            if (b.getStudent().equals(student) && b.getLesson().isSameSession(targetLesson)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether the student has an attended booking for the lesson.
     *
     * @param student the student
     * @param lesson  the lesson
     * @return true if the student attended that lesson
     */
    public boolean hasAttended(Student student, Lesson lesson) {
        for (Booking b : bookings) {
            if (b.getStudent().equals(student) && b.getLesson().equals(lesson)
                    && b.getStatus() == BookingStatus.ATTENDED) {
                return true;
            }
        }
        return false;
    }

    /**
     * Total income generated by a subject across all of its lessons. Each active
     * (non-cancelled) booking contributes the subject's price.
     *
     * @param subjectName the subject
     * @return the total income in pounds
     */
    public double calculateIncomeForSubject(String subjectName) {
        double total = 0.0;
        for (Booking b : bookings) {
            if (b.isActive() && b.getLesson().getSubject().getName().equalsIgnoreCase(subjectName)) {
                total += b.getLesson().getSubject().getPrice();
            }
        }
        return total;
    }

    /**
     * Income generated by a subject for lessons that fall within a date range
     * (inclusive). Used for the "after four weekends" reports.
     *
     * @param subjectName the subject
     * @param from        the first date to include
     * @param to          the last date to include
     * @return the income in pounds for that subject within the range
     */
    public double calculateIncomeForSubject(String subjectName, LocalDate from, LocalDate to) {
        double total = 0.0;
        for (Booking b : bookings) {
            if (!b.isActive()) {
                continue;
            }
            Lesson l = b.getLesson();
            if (l.getSubject().getName().equalsIgnoreCase(subjectName)
                    && !l.getDate().isBefore(from) && !l.getDate().isAfter(to)) {
                total += l.getSubject().getPrice();
            }
        }
        return total;
    }

    // --- accessors (read-only views so the lists can't be changed from outside) ---

    /** @return a read-only view of all students */
    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }

    /** @return a read-only view of all subjects */
    public List<Subject> getSubjects() {
        return Collections.unmodifiableList(subjects);
    }

    /** @return a read-only view of all lessons */
    public List<Lesson> getLessons() {
        return Collections.unmodifiableList(lessons);
    }

    /** @return a read-only view of all bookings */
    public List<Booking> getBookings() {
        return Collections.unmodifiableList(bookings);
    }

    /** @return a read-only view of all reviews */
    public List<Review> getReviews() {
        return Collections.unmodifiableList(reviews);
    }

    /** @return the next unique booking id, e.g. "B001" */
    private String nextBookingId() {
        return String.format("B%03d", bookingCounter++);
    }
}
