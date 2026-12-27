package com.example.registration.user;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Enter your first name.")
    @Size(max = 50, message = "Use 50 characters or fewer.")
    private String firstName;

    @NotBlank(message = "Enter your last name.")
    @Size(max = 50, message = "Use 50 characters or fewer.")
    private String lastName;

    @NotBlank(message = "Enter your email address.")
    @Email(message = "Enter a valid email address.")
    @Size(max = 254, message = "Use 254 characters or fewer.")
    private String email;

    /** Optional. */
    @Pattern(regexp = "^$|^\\+?[0-9 ()-]{7,19}$", message = "Enter a valid phone number.")
    private String phone;

    /** BCrypt only reads the first 72 bytes, hence the upper limit. */
    @NotNull(message = "Choose a password.")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*[0-9]).{8,72}$",
            message = "Use 8 to 72 characters with at least one letter and one number.")
    private String password;

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
