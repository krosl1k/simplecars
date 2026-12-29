package com.example.cars;

enum CarType {
    //     id        \u043d\u0430\u0437\u0432\u0430\u043d\u0438\u0435        \u0441\u043a\u043e\u0440\u043e\u0441\u0442\u044c  \u0440\u0430\u0437\u0433\u043e\u043d  \u043c\u0435\u0441\u0442  \u0446\u0432\u0435\u0442 \u043a\u0443\u0437\u043e\u0432\u0430
    SEDAN("sedan", "\u0421\u0435\u0434\u0430\u043d", 0.55F, 0.012F, 4, 0x2F5FA8),
    SPORT("sport", "\u0421\u043f\u043e\u0440\u0442\u043a\u0430\u0440", 0.85F, 0.022F, 2, 0xC0282D),
    PICKUP("pickup", "\u041f\u0438\u043a\u0430\u043f", 0.45F, 0.010F, 2, 0x3D6B38);

    final String id, title;
    final float maxSpeed, acceleration;
    final int seats, color;

    CarType(String id, String title, float maxSpeed, float acceleration, int seats, int color) {
        this.id = id;
        this.title = title;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.seats = seats;
        this.color = color;
    }

    static CarType of(int index) {
        return values()[index >= 0 && index < values().length ? index : 0];
    }
}
