package com.example.soundboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class SoundRepository {
    private static final String TAG = "SoundRepository";
    private static final String PREF_NAME = "soundboard_prefs";
    private static final String KEY_CUSTOM_SOUNDS = "custom_sounds_json";
    private static final String KEY_DELETED_IDS = "deleted_sound_ids";

    private final Context context;
    private final SharedPreferences prefs;

    public SoundRepository(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = this.context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public List<SoundItem> loadCustomSounds() {
        List<SoundItem> list = new ArrayList<>();
        String jsonStr = prefs.getString(KEY_CUSTOM_SOUNDS, null);
        if (jsonStr == null) return list;

        try {
            JSONArray array = new JSONArray(jsonStr);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String id = obj.getString("id");
                String title = obj.getString("title");
                int colorResId = obj.getInt("colorResId");
                String filePath = obj.getString("filePath");

                list.add(new SoundItem(id, title, colorResId, filePath));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading custom sounds", e);
        }
        return list;
    }

    public void saveCustomSounds(List<SoundItem> soundItems) {
        try {
            JSONArray array = new JSONArray();
            for (SoundItem item : soundItems) {
                if (item.isAddButton() || item.getFilePath() == null) continue;

                JSONObject obj = new JSONObject();
                obj.put("id", item.getId());
                obj.put("title", item.getTitle());
                obj.put("colorResId", item.getColorResId());
                obj.put("filePath", item.getFilePath());
                array.put(obj);
            }
            prefs.edit().putString(KEY_CUSTOM_SOUNDS, array.toString()).apply();
        } catch (Exception e) {
            Log.e(TAG, "Error saving custom sounds", e);
        }
    }

    public Set<String> getDeletedSoundIds() {
        return prefs.getStringSet(KEY_DELETED_IDS, new HashSet<>());
    }

    public void markSoundAsDeleted(String soundId) {
        Set<String> deleted = new HashSet<>(getDeletedSoundIds());
        deleted.add(soundId);
        prefs.edit().putStringSet(KEY_DELETED_IDS, deleted).apply();
    }

    public String copyAudioUriToInternalStorage(Uri uri) {
        try {
            String fileName = "sound_" + UUID.randomUUID().toString() + ".mp3";
            File destFile = new File(context.getFilesDir(), fileName);

            try (InputStream inputStream = context.getContentResolver().openInputStream(uri);
                 FileOutputStream outputStream = new FileOutputStream(destFile)) {

                if (inputStream == null) return null;
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }
            return destFile.getAbsolutePath();
        } catch (Exception e) {
            Log.e(TAG, "Error copying audio file", e);
            return null;
        }
    }

    public File createNewRecordingFile() {
        String fileName = "rec_" + UUID.randomUUID().toString() + ".m4a";
        return new File(context.getFilesDir(), fileName);
    }
}
