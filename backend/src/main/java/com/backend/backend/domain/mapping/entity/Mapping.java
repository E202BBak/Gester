package com.backend.backend.domain.mapping.entity;

import com.backend.backend.domain.auth.entity.Account;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
<<<<<<< HEAD

import com.backend.backend.domain.auth.entity.Account;
=======
>>>>>>> aee3d798a1a7a72b8741bf93bb62567d0c2e02c3
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Mapping {
    private Long id;
    private Account account;
    private String name;
    private Boolean isActive;
    private ChangeType changeType;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isDefault;

    public enum ChangeType {
        CREATE, UPDATE, APPLY_PRESET, RESET, ROLLBACK
    }
}
