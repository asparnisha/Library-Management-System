package service;

import exception.InvalidMemberException;
import exception.MemberNotFoundException;
import model.Member;
import storage.FileManager;
import util.Validation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Business logic for managing Members.
 */
public class MemberService {

    private final List<Member> members;
    private final FileManager fileManager;

    public MemberService(FileManager fileManager) {
        this.fileManager = fileManager;
        this.members = new ArrayList<>(fileManager.loadMembers());
    }

    public void saveMembers() {
        fileManager.saveMembers(members);
    }

    /**
     * Adds a new member after validating email, phone, and uniqueness of ID.
     */
    public void addMember(Member member) throws InvalidMemberException {
        for (Member m : members) {
            if (m.getMemberId() == member.getMemberId()) {
                throw new InvalidMemberException("A member with ID " + member.getMemberId() + " already exists.");
            }
        }
        if (!Validation.isValidEmail(member.getEmail())) {
            throw new InvalidMemberException("Invalid email format: " + member.getEmail());
        }
        if (!Validation.isValidPhone(member.getPhone())) {
            throw new InvalidMemberException("Invalid phone number: " + member.getPhone());
        }
        members.add(member);
        saveMembers();
    }

    public Member getMemberById(int memberId) throws MemberNotFoundException {
        for (Member m : members) {
            if (m.getMemberId() == memberId) {
                return m;
            }
        }
        throw new MemberNotFoundException("No member found with ID: " + memberId);
    }

    public void updateMember(Member updatedMember) throws MemberNotFoundException, InvalidMemberException {
        Member existing = getMemberById(updatedMember.getMemberId());
        if (!Validation.isValidEmail(updatedMember.getEmail())) {
            throw new InvalidMemberException("Invalid email format: " + updatedMember.getEmail());
        }
        if (!Validation.isValidPhone(updatedMember.getPhone())) {
            throw new InvalidMemberException("Invalid phone number: " + updatedMember.getPhone());
        }
        existing.setName(updatedMember.getName());
        existing.setEmail(updatedMember.getEmail());
        existing.setPhone(updatedMember.getPhone());
        existing.setAddress(updatedMember.getAddress());
        saveMembers();
    }

    public void deleteMember(int memberId) throws MemberNotFoundException {
        Member member = getMemberById(memberId);
        members.remove(member);
        saveMembers();
    }

    public List<Member> getAllMembers() {
        List<Member> sorted = new ArrayList<>(members);
        Collections.sort(sorted); // uses Member's Comparable (by name)
        return sorted;
    }

    /** Search members by name (case-insensitive, partial match). */
    public List<Member> searchByName(String query) {
        List<Member> results = new ArrayList<>();
        String q = query.toLowerCase().trim();
        for (Member m : members) {
            if (m.getName().toLowerCase().contains(q)) {
                results.add(m);
            }
        }
        return results;
    }

    /**
     * Validates member login credentials.
     * Throws InvalidMemberException if the ID doesn't exist or the password is wrong.
     */
    public Member login(int memberId, String password) throws InvalidMemberException {
        for (Member m : members) {
            if (m.getMemberId() == memberId) {
                if (m.getPassword().equals(password)) {
                    return m;
                }
                throw new InvalidMemberException("Incorrect password.");
            }
        }
        throw new InvalidMemberException("No member found with ID: " + memberId);
    }
}
