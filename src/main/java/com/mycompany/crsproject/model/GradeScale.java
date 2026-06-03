package com.mycompany.crsproject.model;

public enum GradeScale {

    A(4.0),
    A_MINUS(3.7),
    B_PLUS(3.3),
    B(3.0),
    B_MINUS(2.7),
    C_PLUS(2.3),
    C(2.0),
    D(1.0),
    F(0.0);

    private final double point;

    GradeScale(double point) {
        // store grade point so GPA calculations are consistent everywhere
        this.point = point;
    }

    public double getPoint() {
        return point;
    }

    public static GradeScale fromLetter(String letter) {
        // convert common grade letters into enum values
        if (letter == null) throw new IllegalArgumentException("Grade letter cannot be null");

        return switch (letter.trim().toUpperCase()) {
            case "A" -> A;
            case "A-" -> A_MINUS;
            case "B+" -> B_PLUS;
            case "B" -> B;
            case "B-" -> B_MINUS;
            case "C+" -> C_PLUS;
            case "C" -> C;
            case "D" -> D;
            case "F" -> F;
            default -> throw new IllegalArgumentException("Invalid grade letter: " + letter);
        };
    }

    public String toDisplayString() {
        // keep display output as standard letter format
        return switch (this) {
            case A_MINUS -> "A-";
            case B_PLUS -> "B+";
            case B_MINUS -> "B-";
            case C_PLUS -> "C+";
            default -> name();
        };
    }

}
