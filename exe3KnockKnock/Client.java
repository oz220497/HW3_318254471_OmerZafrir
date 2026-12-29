package exe3KnockKnock;

import java.util.Objects;

public class Client {
    private String username;
    private String password;
    private String academicStatus; // student / teacher / other
    private int yearsAtRuppin;

    public Client(String username, String password, String academicStatus, int yearsAtRuppin) {
        this.username = username;
        this.password = password;
        this.academicStatus = academicStatus;
        this.yearsAtRuppin = yearsAtRuppin;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAcademicStatus() {
        return academicStatus;
    }

    public void setAcademicStatus(String academicStatus) {
        this.academicStatus = academicStatus;
    }

    public int getYearsAtRuppin() {
        return yearsAtRuppin;
    }

    public void setYearsAtRuppin(int yearsAtRuppin) {
        this.yearsAtRuppin = yearsAtRuppin;
    }

    public boolean checkPassword(String candidatePassword) {
        return Objects.equals(this.password, candidatePassword);
    }

    public String toCsvRow() {
        return username + "," + password + "," + academicStatus + "," + yearsAtRuppin;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Client)) return false;
        Client other = (Client) o;
        return Objects.equals(this.username, other.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username);
    }
}