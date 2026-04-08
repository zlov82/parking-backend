package ru.parking.parking_backend.exception;

public class PlateRecognizedException extends RuntimeException{
    public PlateRecognizedException(String message) {
        super(message);
    }
}
