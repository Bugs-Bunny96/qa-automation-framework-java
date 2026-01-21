package org.example.DB;

import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class User {
    private UUID id;
    private UUID bankId;
    private String userName;
    private String userRole;
    private String region;
    private String phoneNumber;
    private String email;
    private String userPassword;
    private String userStatus;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}