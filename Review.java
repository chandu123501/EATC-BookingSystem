/**
 * A student's review and rating of a lesson they attended. The rating must be
 * between 1 (very dissatisfied) and 5 (very satisfied).
 *
 * @author Chandrakanth Chilukuri
 */
public class Review {
    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 5;

    private final Student student;
    private final Lesson lesson;
    private final int rating;
    private final String comment;

    /**
     * Create a review. The rating is checked here so an out-of-range value can
     * never be stored.
     *
     * @param student the student writing the review
     * @param lesson  the lesson being reviewed
     * @param rating  a rating from 1 to 5
     * @param comment a written comment (null is stored as an empty string)
     */
    public Review(Student student, Lesson lesson, int rating, String comment) {
        if (student == null || lesson == null) {
            throw new IllegalArgumentException("Review needs a student and a lesson.");
        }
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
        this.student = student;
        this.lesson = lesson;
        this.rating = rating;
        this.comment = (comment == null) ? "" : comment.trim();
    }

    /** @return the student who wrote the review */
    public Student getStudent() {
        return student;
    }

    /** @return the lesson being reviewed */
    public Lesson getLesson() {
        return lesson;
    }

    /** @return the rating, from 1 to 5 */
    public int getRating() {
        return rating;
    }

    /** @return the written comment (never null) */
    public String getComment() {
        return comment;
    }

    @Override
    public String toString() {
        return student.getStudentId() + " rated " + rating + "/5: '" + comment + "'";
    }
}
