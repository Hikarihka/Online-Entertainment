package com.hao.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;
import java.util.Date;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name = "Favorites")
public class Favorite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Quan hệ nhiều Favorite - 1 Video
    @ManyToOne
    @JoinColumn(name = "VideoId")
    private Video video;

    // Quan hệ nhiều Favorite - 1 User
    @ManyToOne
    @JoinColumn(name = "UserId")
    private User user;

    @Column(name = "LikeDate")
    @Temporal(TemporalType.TIMESTAMP)
    private Date likeDate = new Date();
}