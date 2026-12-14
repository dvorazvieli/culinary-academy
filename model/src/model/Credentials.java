package model;

import java.util.Objects;

/**
 * Represents user authentication credentials.
 */
public class Credentials implements Comparable<Credentials> {
    private long id;
    private String userName;
    private String password;

    public Credentials() {}

    public Credentials(long id, String userName, String password) {
        this.id = id;
        this.userName = userName;
        this.password = password;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Credentials that = (Credentials) o;
        return id == that.id && Objects.equals(userName, that.userName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userName);
    }

    @Override
    public int compareTo(Credentials o) {
        return Long.compare(this.id, o.id);
    }

    @Override
    public String toString() {
        return "Credentials{userName='" + userName + "'}";
    }
}