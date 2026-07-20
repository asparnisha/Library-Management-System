package model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a library Member.
 *
 * Demonstrates:
 *  - Encapsulation
 *  - Constructor overloading
 *  - java.time.LocalDate usage
 *  - Comparable (natural ordering by name)
 */
public class Member implements Comparable<Member> {

    private int memberId;
    private String name;
    private String email;
    private String phone;
    private String address;
    private LocalDate registrationDate;
    private String password; // simple credential used for member login

    /**
     * Full constructor - used when loading a record from file.
     */
    public Member(int memberId, String name, String email, String phone, String address,
                  LocalDate registrationDate, String password) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.registrationDate = registrationDate;
        this.password = password;
    }

    /**
     * Overloaded constructor - used when the admin registers a brand-new
     * member; registration date defaults to today. (Method/constructor overloading.)
     */
    public Member(int memberId, String name, String email, String phone, String address, String password) {
        this(memberId, name, email, phone, address, LocalDate.now(), password);
    }

    // ----------------- Getters and Setters -----------------

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Converts this Member into a single delimited line for file storage.
     */
    public String toFileString() {
        return memberId + "|" + name + "|" + email + "|" + phone + "|" + address + "|"
                + registrationDate + "|" + password;
    }

    /**
     * Rebuilds a Member object from a delimited file line produced by toFileString().
     */
    public static Member fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        return new Member(
                Integer.parseInt(p[0].trim()),
                p[1].trim(),
                p[2].trim(),
                p[3].trim(),
                p[4].trim(),
                LocalDate.parse(p[5].trim()),
                p[6].trim()
        );
    }

    @Override
    public String toString() {
        return String.format(
                "ID: %-5d | %-22s | %-25s | Phone: %-12s | Registered: %s",
                memberId, name, email, phone, registrationDate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Member)) return false;
        Member member = (Member) o;
        return memberId == member.memberId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId);
    }

    /**
     * Natural ordering: alphabetically by name.
     */
    @Override
    public int compareTo(Member other) {
        return this.name.compareToIgnoreCase(other.name);
    }
}
