package com.whatsappbot.domain.entity;

import com.whatsappbot.domain.enums.ProcessStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
public class ShuferalUserData {

    @Id
    private String id;

    private String password;

    private String emailAddress;

    @Enumerated(EnumType.STRING)
    private ProcessStatus processStatus;
    @Column(columnDefinition = "TEXT")
    private String context;

}
