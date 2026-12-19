package com.liyong.luckydraw.amwayluckydraw.database.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @description: TODO
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 08:13
 **/
@Entity(name = "draw_records")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class DrawRecords {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Long id;

    @Column(name="user_id")
    private Long userId;

    @Column(name="event_id")
    private Long eventId;

    @Column(name="prize_id")
    private Long prizeId;

    @Column(name="draw_index")
    private Long drawIndex;

    @Column(name="result_type")
    private String resultType;

    @Column(name="idempotency_key")
    private String idempotencyKey;

    @Column(name="created_at")
    private LocalDateTime createdAt;
}
