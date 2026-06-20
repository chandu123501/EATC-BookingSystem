import java.time.LocalDate;
import java.util.List;

/**
 * Builds the two reports asked for in the brief: students and average rating
 * per lesson, and the subject that earned the most money. Each report has an
 * all-time version and a date-range version (used for the "after four weekends"
 * reports). Reporting is a separate class so it is kept apart from the booking
 * logic.
 *
 * @author Chandrakanth Chilukuri
 */
public class ReportGenerator {
    private final TuitionCentre centre;

    /**
     * Create a report generator for a tuition centre.
     *
     * @param centre the centre to report on
     */
    public ReportGenerator(TuitionCentre centre) {
        if (centre == null) {
            throw new IllegalArgumentException("Centre must not be null.");
        }
        this.centre = centre;
    }

    /**
     * Report 1, all lessons: how many students per lesson and the average rating.
     *
     * @return the formatted report
     */
    public String generateLessonReport() {
        return generateLessonReport(LocalDate.MIN, LocalDate.MAX);
    }

    /**
     * Report 1 for lessons that fall within a date range (inclusive). This is
     * the version used to report on a specific period such as the first four
     * weekends.
     *
     * @param from the first date to include
     * @param to   the last date to include
     * @return the formatted report for that period
     */
    public String generateLessonReport(LocalDate from, LocalDate to) {
        StringBuilder report = new StringBuilder();
        if (from == LocalDate.MIN && to == LocalDate.MAX) {
            report.append("Lesson report (students and average rating)\n");
        } else {
            report.append("Lesson report for ").append(from).append(" to ").append(to)
                  .append(" (students and average rating)\n");
        }
        for (Lesson lesson : centre.getLessons()) {
            LocalDate d = lesson.getDate();
            if (d.isBefore(from) || d.isAfter(to)) {
                continue;
            }
            String avg = lesson.getReviews().isEmpty()
                    ? "N/A" : String.format("%.2f", lesson.getAverageRating());
            report.append(lesson.getLessonId())
                  .append(" | ").append(lesson.getSubject().getName())
                  .append(" | ").append(lesson.getDate()).append(" ").append(lesson.getTimeSlot())
                  .append(" | students: ").append(lesson.getBookedCount()).append("/").append(lesson.getCapacity())
                  .append(" | attended: ").append(lesson.getAttendedCount())
                  .append(" | avg rating: ").append(avg)
                  .append("\n");
        }
        return report.toString();
    }

    /**
     * Report 2, all sessions: which subject generated the most income.
     *
     * @return the formatted report
     */
    public String generateHighestIncomeReport() {
        return generateHighestIncomeReport(LocalDate.MIN, LocalDate.MAX);
    }

    /**
     * Report 2 for lessons that fall within a date range (inclusive): which
     * subject generated the most income in that period.
     *
     * @param from the first date to include
     * @param to   the last date to include
     * @return the formatted report for that period
     */
    public String generateHighestIncomeReport(LocalDate from, LocalDate to) {
        StringBuilder report = new StringBuilder();
        if (from == LocalDate.MIN && to == LocalDate.MAX) {
            report.append("Income report (highest-earning subject)\n");
        } else {
            report.append("Income report for ").append(from).append(" to ").append(to)
                  .append(" (highest-earning subject)\n");
        }

        List<Subject> subjects = centre.getSubjects();
        if (subjects.isEmpty()) {
            return report.append("No subjects set up.\n").toString();
        }

        Subject best = null;
        double highest = -1.0;
        for (Subject subject : subjects) {
            double income = centre.calculateIncomeForSubject(subject.getName(), from, to);
            report.append(subject.getName()).append(": £").append(String.format("%.2f", income)).append("\n");
            if (income > highest) {
                highest = income;
                best = subject;
            }
        }

        if (best == null || highest <= 0.0) {
            report.append("No income generated yet.\n");
        } else {
            report.append("Highest income subject: ").append(best.getName())
                  .append(" with £").append(String.format("%.2f", highest)).append("\n");
        }
        return report.toString();
    }
}
