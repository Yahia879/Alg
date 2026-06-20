package library;

public class WaitingRequest implements Comparable<WaitingRequest> {
    private String studentName;
    private boolean isGraduating;
    private long timestamp;

    public WaitingRequest(String studentName, boolean isGraduating) {
        this.studentName = studentName;
        this.isGraduating = isGraduating;
        this.timestamp = System.nanoTime();
    }

    public String getStudentName() {
        return studentName;
    }

    public boolean isGraduating() {
        return isGraduating;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public int compareTo(WaitingRequest other) {
        if (this.isGraduating && !other.isGraduating) {
            return -1; 
        }
        if (!this.isGraduating && other.isGraduating) {
            return 1;
        }
        return Long.compare(this.timestamp, other.timestamp); 
    }

    @Override
    public String toString() {
        return "WaitingRequest{" +
                "Name='" + studentName + '\'' +
                ", Graduating=" + isGraduating +
                '}';
    }
}
