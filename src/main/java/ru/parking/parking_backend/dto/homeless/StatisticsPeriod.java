package ru.parking.parking_backend.dto.homeless;

public enum StatisticsPeriod {
    DAY("День"),
    WEEK("Неделя"),
    MONTH("Месяц");

    private final String text;

    StatisticsPeriod(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }
}
