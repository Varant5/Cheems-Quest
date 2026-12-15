package com.cheemsquest.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Shopkeeper {

    @Column(name = "shopkeeper_code")
    private String code;

    @Column(name = "shopkeeper_name")
    private String name;

    @Column(name = "shopkeeper_greeting")
    private String greeting;
}
