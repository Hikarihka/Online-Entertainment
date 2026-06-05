package com.hao.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

import java.util.List;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name = "Users")
public class User {
    @Id
    @Size(max = 50)
    @Nationalized
    @Column(name = "Id", nullable = false, length = 50)
    private String id;

    @Size(max = 50)
    @NotNull
    @Nationalized
    @Column(name = "Password", nullable = false, length = 50)
    private String password;

    @Size(max = 100)
    @NotNull
    @Nationalized
    @Column(name = "Email", nullable = false, length = 100)
    private String email;

    @Size(max = 100)
    @NotNull
    @Nationalized
    @Column(name = "Fullname", nullable = false, length = 100)
    private String fullname;

    @ColumnDefault("0")
    @Column(name = "Admin")
    private Boolean admin;

    @ColumnDefault("1")
    @Column(name = "Active")
    private Boolean active;

    @OneToMany(mappedBy = "user")
    private List<Favorite> favorites;
}