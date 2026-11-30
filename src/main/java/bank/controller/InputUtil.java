package bank.controller;

public final class InputUtil {
private InputUtil() { }

public static String text(String s) {
return s == null ? "" : s.trim();
}

public static boolean isBlank(String s) {
return text(s).isEmpty();
}

public static double parseMoney(String s, boolean blankMeansZero) {
if (isBlank(s)) {
if (blankMeansZero) {
return 0;
}
throw new IllegalArgumentException("Please enter an amount");
}
try {
double value = Double.parseDouble(text(s));
if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
throw new IllegalArgumentException("Enter a valid amount");
}
return value;
} catch (NumberFormatException e) {
throw new IllegalArgumentException("Enter a valid amount, for example 250.00");
}
}
}