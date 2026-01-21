package org.example.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.enums.Role;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAdminOrBankUserRequest {
    private UUID bankId;
    private String userName;
    private Role role;
    private String region;
    private String phoneNumber;
    private String email;
    private String password;
    private String repeatPassword;
}
