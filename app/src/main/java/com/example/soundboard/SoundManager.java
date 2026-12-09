package com.example.soundboard;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.media.ToneGenerator;
import android.text.TextUtils;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class SoundManager {
    private final Context context;
    private ToneGenerator toneGenerator;
    private SoundPool soundPool;
    private final Map<Integer, Integer> loadedRawSounds = new HashMap<>();
    private final Map<String, Integer> loadedFileSounds = new HashMap<>();

    public SoundManager(Context context) {
        this.context = context.getApplicationContext();
        try {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);
        } catch (Exception e) {
            toneGenerator = null;
        }

        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(10)
                .setAudioAttributes(audioAttributes)
                .build();
    }

    public void loadSound(int rawResId) {
        if (rawResId != 0 && !loadedRawSounds.containsKey(rawResId) && soundPool != null) {
            int soundId = soundPool.load(context, rawResId, 1);
            loadedRawSounds.put(rawResId, soundId);
        }
    }

    public void loadSound(String filePath) {
        if (!TextUtils.isEmpty(filePath) && !loadedFileSounds.containsKey(filePath) && soundPool != null) {
            File file = new File(filePath);
            if (file.exists()) {
                int soundId = soundPool.load(filePath, 1);
                loadedFileSounds.put(filePath, soundId);
            }
        }
    }

    public void playSound(SoundItem item) {
        if (item == null || item.isAddButton()) return;

        if (!TextUtils.isEmpty(item.getFilePath())) {
            String path = item.getFilePath();
            if (!loadedFileSounds.containsKey(path)) {
                loadSound(path);
            }
            Integer soundId = loadedFileSounds.get(path);
            if (soundId != null && soundId != 0 && soundPool != null) {
                soundPool.play(soundId, 1.0f, 1.0f, 1, 0, 1.0f);
            }
        } else if (item.getRawResId() != 0) {
            if (!loadedRawSounds.containsKey(item.getRawResId())) {
                loadSound(item.getRawResId());
            }
            Integer soundId = loadedRawSounds.get(item.getRawResId());
            if (soundId != null && soundId != 0 && soundPool != null) {
                soundPool.play(soundId, 1.0f, 1.0f, 1, 0, 1.0f);
            }
        } else if (toneGenerator != null && item.getToneType() >= 0) {
            toneGenerator.startTone(item.getToneType(), 250);
        }
    }

    public void release() {
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
        loadedRawSounds.clear();
        loadedFileSounds.clear();
    }
}
