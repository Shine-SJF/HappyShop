package com.atmbanksimulator;

import java.util.ArrayList;
import java.util.List;

public class NumberSpeaker {

    private static boolean isSpeaking = false;

    public static synchronized void speak(int number) {
        if (isSpeaking) {
            return; // ignore if already speaking
        }

        isSpeaking = true;

        List<String> parts = splitNumber(number);

        new Thread(() -> {
            try {
                for (String part : parts) {
                    System.out.println("Playing: " + part); // debug (optional)
                    SoundPlayer.playSequential(part);
                }
            } finally {
                isSpeaking = false;
            }
        }).start();
    }

    private static List<String> splitNumber(int number) {
        List<String> parts = new ArrayList<>();

        if (number == 0) {
            parts.add("0");
            return parts;
        }

        int millions = number / 1_000_000;
        if (millions > 0) {
            parts.addAll(splitThreeDigits(millions));
            parts.add("million");
        }

        int thousands = (number % 1_000_000) / 1_000;
        if (thousands > 0) {
            parts.addAll(splitThreeDigits(thousands));
            parts.add("thousand");
        }

        int ones = number % 1_000;

        if (ones > 0) {
            if ((number >= 1000) && ones < 100) {
                parts.add("and");
            }
            parts.addAll(splitThreeDigits(ones));
        }

        return parts;
    }

    private static List<String> splitThreeDigits(int num) {
        List<String> parts = new ArrayList<>();

        if (num == 0) return parts;

        int hundreds = num / 100;
        int remainder = num % 100;

        if (hundreds > 0) {
            parts.add(String.valueOf(hundreds));
            parts.add("hundred");
            if (remainder > 0) {
                parts.add("and");
            }
        }

        if (remainder > 0) {
            if (remainder < 20) {
                parts.add(String.valueOf(remainder));
            } else {
                int tens = (remainder / 10) * 10;
                int ones = remainder % 10;
                parts.add(String.valueOf(tens));
                if (ones > 0) {
                    parts.add(String.valueOf(ones));
                }
            }
        }

        return parts;
    }
}