INSERT INTO events (id, name, max_draws_per_user)
VALUES (1, '週年慶轉盤', 10)
    ON CONFLICT (id) DO NOTHING;

INSERT INTO prizes (id, name) VALUES
                                  (1, '一獎'), (2, '二獎'), (3, '三獎')
    ON CONFLICT (id) DO NOTHING;

INSERT INTO event_prizes (event_id, prize_id, stock_total, stock_remaining, probability_bp) VALUES
                                                                                                (1, 1, 10, 10, 100),
                                                                                                (1, 2, 50, 50, 500),
                                                                                                (1, 3, 100, 100, 1000)
    ON CONFLICT (event_id, prize_id) DO NOTHING;