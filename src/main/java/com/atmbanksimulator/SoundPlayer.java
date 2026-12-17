package com.atmbanksimulator;

import javax.sound.sampled.*;
import java.net.URL;

public class SoundPlayer {

    private static com.atmbanksimulator.View view;
    private static final String BASE_PATH = "/Audio/";

    private static Clip currentClip; // <-- track current sound

    public static void setView(View v) {
        view = v;
    }
        public static void playSequential(String soundName) {
            try {
                String fullPath = BASE_PATH + soundName + ".wav";
                URL url = SoundPlayer.class.getResource(fullPath);

                if (url == null) {
                    System.out.println("Sound not found: " + fullPath);
                    return;
                }

                AudioInputStream audioStream = AudioSystem.getAudioInputStream(url);
                Clip clip = AudioSystem.getClip();
                clip.open(audioStream);

                clip.start();

// Wait until the clip actually starts
                while (!clip.isRunning()) {
                    Thread.sleep(5);
                }

// Then wait until it finishes
                while (clip.isRunning()) {
                    Thread.sleep(10);
                }

                clip.close();

            } catch (Exception e) {
                System.out.println("Error playing sound: " + e.getMessage());
            }
        }
    public static synchronized void play(String soundName) {
        System.out.println("Playing sound: " + soundName);

        if (view != null && !view.isVoiceAssistEnabled()) {
            return;
        }

        new Thread(() -> {
            try {
                // Stop previous sound if playing
                if (currentClip != null && currentClip.isRunning()) {
                    currentClip.stop();
                    currentClip.close();
                }

                String fullPath = BASE_PATH + soundName + ".wav";
                URL url = SoundPlayer.class.getResource(fullPath);

                if (url == null) {
                    System.out.println("Sound not found: " + fullPath);
                    return;
                }

                AudioInputStream audioStream = AudioSystem.getAudioInputStream(url);
                Clip clip = AudioSystem.getClip();
                clip.open(audioStream);

                currentClip = clip; // <-- set as current

                clip.start();

            } catch (Exception e) {
                System.out.println("Error playing sound: " + e.getMessage());
            }
        }).start();

    }
}
