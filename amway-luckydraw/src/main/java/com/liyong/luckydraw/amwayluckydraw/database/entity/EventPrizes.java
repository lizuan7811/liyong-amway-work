package com.liyong.luckydraw.amwayluckydraw.database.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * @description: TODO
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 08:07
 **/
@Entity
@Table(name = "event_prizes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventPrizes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "event_id")
    private Long eventId;

    @Column(name = "prize_id")
    private Long prizeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prize_id", insertable = false, updatable = false)
    private Prizes prize;

    @Column(name = "stock_total")
    private Integer stockTotal;

    @Column(name = "stock_remaining")
    private Integer stockRemaining;

    @Column(name = "probability_bp")
    private Integer probabilityBp;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

}
