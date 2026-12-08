package com.cheemsquest.domain;

public record HealView(String message, int healed, int cost, int hp, int maxHp, int gold) {
}
