import java.time.LocalDate;

/**
 * A student of the tuition centre. Holds the personal details required by the
 * brief: name, gender, date of birth, address and an emergency contact number.
 *
 * @author Chandrakanth Chilukuri
 */
public class Student {
    private final String studentId;
    private final String name;
    private final Gender gender;
    private final LocalDate dateOfBirth;
    private final String address;
    private final String emergencyContact;

    /**
     * Create a student record. All fields are required and validated here, so
     * an incomplete student can never exist in the system.
     *
     * @param studentId        a unique id, e.g. "S01"
     * @param name             the student's full name
     * @param gender           the student's gender
     * @param dateOfBirth      the student's date of birth
     * @param address          the student's home address
     * @param emergencyContact an emergency contact phone number
     */
    public Student(String studentId, String name, Gender gender,
                   LocalDate dateOfBirth, String address, String emergencyContact) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student id must not be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name must not be empty.");
        }
        if (gender == null || dateOfBirth == null) {
            throw new IllegalArgumentException("Gender and date of birth are required.");
        }
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Address must not be empty.");
        }
        if (emergencyContact == null || emergencyContact.trim().isEmpty()) {
            throw new IllegalArgumentException("Emergency contact must not be empty.");
        }
        this.studentId = studentId.trim();
        this.name = name.trim();
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.address = address.trim();
        this.emergencyContact = emergencyContact.trim();
    }

    /** @return the unique student id */
    public String getStudentId() {
        return studentId;
    }

    /** @return the student's full name */
    public String getName() {
        return name;
    }

    /** @return the student's gender */
    public Gender getGender() {
        return gender;
    }

    /** @return the student's date of birth */
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    /** @return the student's home address */
    public String getAddress() {
        return address;
    }

    /** @return the emergency contact phone number */
    public String getEmergencyContact() {
        return emergencyContact;
    }

    /**
     * Two students are equal when they have the same id.
     *
     * @param other the object to compare with
     * @return true if both are students with the same id
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Student)) {
            return false;
        }
        return studentId.equalsIgnoreCase(((Student) other).studentId);
    }

    @Override
    public int hashCode() {
        return studentId.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return studentId + " - " + name + " (" + gender + ", DoB " + dateOfBirth + ")";
    }
}
