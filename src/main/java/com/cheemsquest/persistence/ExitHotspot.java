package com.cheemsquest.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExitHotspot {

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal x;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal y;
}
