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
@Table(name = "Videos")
public class Video {
    @Id
    @Size(max = 50)
    @Nationalized
    @Column(name = "Id", nullable = false, length = 50)
    private String id;

    @Size(max = 255)
    @NotNull
    @Nationalized
    @Column(name = "Title", nullable = false)
    private String title;

    @Size(max = 255)
    @Nationalized
    @Column(name = "Poster")
    private String poster;

    @ColumnDefault("0")
    @Column(name = "Views")
    private Integer views;

    @Nationalized
    @Lob
    @Column(name = "Description")
    private String description;

    @ColumnDefault("1")
    @Column(name = "Active")
    private Boolean active;

    @OneToMany(mappedBy = "video")
    private List<Favorite> favorites;
    @OneToMany(mappedBy = "video")
    private List<Share> shares;
}