package com.AutoService.SpareParts.Model;

import com.AutoService.SpareParts.Model.Audit.DateAudit;
import com.AutoService.SpareParts.validation.annotation.NullOrNotBlank;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.NaturalId;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "USER")
public class User extends DateAudit {


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
    @SequenceGenerator(name = "user_seq", allocationSize = 1)
    @Column(name = "USER_ID")
    private Long userId;

    @NaturalId
    @NotBlank(message = "User email cannot be null")
    @Email
    @Size(max = 40)
    @Column(name = "EMAIL", unique = true, nullable = false)
    private String email;

    @NullOrNotBlank(message = "Username can not be blank")
    @Size(max = 15)
    @Column(name = "USERNAME", unique = true)
    private String username;

    @NotNull(message = "Password cannot be null")
    @Size(max = 100)
    @JsonIgnore
    @Column(name = "PASSWORD", nullable = false)
    private String password;

    @NullOrNotBlank(message = "First name can not be blank")
    @Column(name = "FULL_NAME")
    private String fullName;

    @Column(name = "phone_number")
    private String phoneNumber;


    @NullOrNotBlank(message = "Last name can not be blank")
    @Column(name = "LAST_NAME")
    private String lastName;

    @Column(name = "IS_ACTIVE", nullable = false)
    private boolean active = true;

    @Column(name = "IS_EMAIL_VERIFIED", nullable = false)
    private boolean emailVerified = false;

    @Column(name = "SUSPICIOUS", nullable = false)
    private boolean suspicious = false;

    @Column(name = "LAST_LOGIN")
    private LocalDateTime lastLogin;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "USER_AUTHORITY",
            joinColumns = @JoinColumn(name = "USER_ID"),
            inverseJoinColumns = @JoinColumn(name = "ROLE_ID"))
    private Set<Role> roles = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Address> addresses = new ArrayList<>();

    // Constructors
    public User() {}

    public User(String fullName, String lastName, String username, String email, String password) {
        this.fullName = fullName;
        this.lastName = lastName;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    public User(User user) {
        this.userId = user.getUserId();
        this.username = user.getUsername();
        this.password = user.getPassword();
        this.fullName = user.getFullName();
        this.lastName = user.getLastName();
        this.phoneNumber = user.getPhoneNumber();
        this.email = user.getEmail();
        this.active = user.isActive();
        this.roles = user.getRoles();
        this.emailVerified = user.isEmailVerified();
        this.suspicious = user.isSuspicious();
        this.lastLogin = user.getLastLogin();
    }

    // Role helpers
    public void addRole(Role role) {
        roles.add(role);
    }

    public void addRoles(Set<Role> roles) {
        roles.forEach(this::addRole);
    }

    public void removeRole(Role role) {
        roles.remove(role);
    }

    // Address helpers
    public void addAddress(Address address) {
        addresses.add(address);
        address.setUser(this);
    }

    public void removeAddress(Address address) {
        addresses.remove(address);
        address.setUser(null);
    }



    public void markVerificationConfirmed() {
        this.emailVerified = true;
    }

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    public boolean isSuspicious() {
        return suspicious;
    }

    public void setSuspicious(boolean suspicious) {
        this.suspicious = suspicious;
    }

    public LocalDateTime getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    public List<Address> getAddresses() {
        return addresses;
    }

    public void setAddresses(List<Address> addresses) {
        this.addresses = addresses;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", email='" + email + '\'' +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", active=" + active +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", emailVerified=" + emailVerified +
                ", suspicious=" + suspicious +
                ", lastLogin=" + lastLogin +
                ", roles=" + roles +
                '}';
    }
}
