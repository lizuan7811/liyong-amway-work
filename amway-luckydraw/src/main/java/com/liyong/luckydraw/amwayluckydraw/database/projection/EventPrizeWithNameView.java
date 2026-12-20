package com.liyong.luckydraw.amwayluckydraw.database.projection;


public record EventPrizeWithNameView(
        Long id,
        Long eventId,
        Long prizeId,
        String prizeName,
        Integer stockTotal,
        Integer stockRemaining,
        Integer probabilityBp
) {}