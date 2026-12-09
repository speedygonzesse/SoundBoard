package com.example.soundboard;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    private SoundManager soundManager;
    private SoundRepository soundRepository;
    private AudioRecorderManager recorderManager;

    private List<SoundItem> soundList;
    private SoundAdapter adapter;

    private ActivityResultLauncher<String> filePickerLauncher;
    private ActivityResultLauncher<String> permissionLauncher;

    // Temporary variables for the open dialog
    private String selectedAudioPath = null;
    private int selectedColorResId = R.color.sound_red;
    private TextView activeStatusTextView = null;
    private MaterialButton activeRecordButton = null;
    private File activeRecordingFile = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        soundManager = new SoundManager(this);
        soundRepository = new SoundRepository(this);
        recorderManager = new AudioRecorderManager();

        registerPickersAndPermissions();

        RecyclerView recyclerView = findViewById(R.id.recyclerViewSounds);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        soundList = createInitialSoundList();
        preloadSounds();

        adapter = new SoundAdapter(
                soundList,
                item -> {
                    if (item.isAddButton()) {
                        showAddSoundDialog();
                    } else {
                        soundManager.playSound(item);
                    }
                },
                (item, position) -> {
                    confirmDeleteSound(item, position);
                    return true;
                }
        );
        recyclerView.setAdapter(adapter);
    }

    private void registerPickersAndPermissions() {
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        String copiedPath = soundRepository.copyAudioUriToInternalStorage(uri);
                        if (copiedPath != null) {
                            selectedAudioPath = copiedPath;
                            if (activeStatusTextView != null) {
                                activeStatusTextView.setText(R.string.msg_file_selected);
                            }
                        }
                    }
                }
        );

        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        toggleRecording();
                    } else {
                        Toast.makeText(this, "Microphone permission is required to record audio.", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private List<SoundItem> createInitialSoundList() {
        Set<String> deletedIds = soundRepository.getDeletedSoundIds();
        List<SoundItem> list = new ArrayList<>();

        // Built-in synthetic sounds
        List<SoundItem> defaults = new ArrayList<>();
        defaults.add(new SoundItem("1", getString(R.string.sound_horn), R.color.sound_red, ToneGenerator.TONE_CDMA_HIGH_L));
        defaults.add(new SoundItem("2", getString(R.string.sound_laser), R.color.sound_blue, ToneGenerator.TONE_PROP_BEEP));
        defaults.add(new SoundItem("3", getString(R.string.sound_bell), R.color.sound_green, ToneGenerator.TONE_SUP_RINGTONE));
        defaults.add(new SoundItem("4", getString(R.string.sound_beep), R.color.sound_orange, ToneGenerator.TONE_CDMA_KEYPAD_VOLUME_KEY_LITE));
        defaults.add(new SoundItem("5", getString(R.string.sound_alarm), R.color.sound_purple, ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD));
        defaults.add(new SoundItem("6", getString(R.string.sound_whistle), R.color.sound_teal, ToneGenerator.TONE_PROP_PROMPT));
        defaults.add(new SoundItem("7", getString(R.string.sound_robot), R.color.sound_pink, ToneGenerator.TONE_CDMA_ABBR_ALERT));
        defaults.add(new SoundItem("8", getString(R.string.sound_chime), R.color.sound_yellow, ToneGenerator.TONE_PROP_ACK));

        for (SoundItem item : defaults) {
            if (!deletedIds.contains(item.getId())) {
                list.add(item);
            }
        }

        // Custom saved sounds
        for (SoundItem customItem : soundRepository.loadCustomSounds()) {
            if (!deletedIds.contains(customItem.getId())) {
                list.add(customItem);
            }
        }

        // Always end with the "+" Add Sound card
        list.add(SoundItem.createAddButton());

        return list;
    }

    private void preloadSounds() {
        for (SoundItem item : soundList) {
            if (item.isAddButton()) continue;
            if (item.getRawResId() != 0) {
                soundManager.loadSound(item.getRawResId());
            } else if (!TextUtils.isEmpty(item.getFilePath())) {
                soundManager.loadSound(item.getFilePath());
            }
        }
    }

    private void confirmDeleteSound(SoundItem item, int position) {
        if (item.isAddButton()) return;

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, item.getTitle()))
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> deleteSoundItem(item, position))
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void deleteSoundItem(SoundItem item, int position) {
        if (position < 0 || position >= soundList.size()) return;

        soundList.remove(position);
        adapter.notifyItemRemoved(position);

        if (!TextUtils.isEmpty(item.getFilePath())) {
            try {
                File audioFile = new File(item.getFilePath());
                if (audioFile.exists()) {
                    audioFile.delete();
                }
            } catch (Exception ignored) {
            }
            soundRepository.saveCustomSounds(soundList);
        }

        soundRepository.markSoundAsDeleted(item.getId());
        Toast.makeText(this, R.string.msg_sound_deleted, Toast.LENGTH_SHORT).show();
    }

    private void showAddSoundDialog() {
        selectedAudioPath = null;
        selectedColorResId = R.color.sound_red;

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_sound, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextInputEditText editTitle = dialogView.findViewById(R.id.editSoundTitle);
        LinearLayout colorContainer = dialogView.findViewById(R.id.layoutColorContainer);
        MaterialButton btnPickFile = dialogView.findViewById(R.id.btnPickFile);
        MaterialButton btnRecordAudio = dialogView.findViewById(R.id.btnRecordAudio);
        TextView txtAudioStatus = dialogView.findViewById(R.id.txtAudioStatus);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnCancel);
        MaterialButton btnSave = dialogView.findViewById(R.id.btnSave);

        activeStatusTextView = txtAudioStatus;
        activeRecordButton = btnRecordAudio;

        setupColorPalette(colorContainer);

        btnPickFile.setOnClickListener(v -> {
            if (recorderManager.isRecording()) {
                recorderManager.stopRecording();
                btnRecordAudio.setText(R.string.btn_record);
            }
            filePickerLauncher.launch("audio/*");
        });

        btnRecordAudio.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                toggleRecording();
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
            }
        });

        btnCancel.setOnClickListener(v -> {
            if (recorderManager.isRecording()) {
                recorderManager.stopRecording();
            }
            dialog.dismiss();
        });

        btnSave.setOnClickListener(v -> {
            String title = editTitle.getText() != null ? editTitle.getText().toString().trim() : "";
            if (TextUtils.isEmpty(title)) {
                Toast.makeText(this, R.string.msg_title_required, Toast.LENGTH_SHORT).show();
                return;
            }

            if (recorderManager.isRecording()) {
                recorderManager.stopRecording();
            }

            if (TextUtils.isEmpty(selectedAudioPath)) {
                Toast.makeText(this, R.string.msg_audio_required, Toast.LENGTH_SHORT).show();
                return;
            }

            SoundItem newSound = new SoundItem(
                    UUID.randomUUID().toString(),
                    title,
                    selectedColorResId,
                    selectedAudioPath
            );

            // Insert right before the "+" Add button
            int insertIndex = soundList.size() - 1;
            soundList.add(insertIndex, newSound);
            soundManager.loadSound(newSound.getFilePath());
            soundRepository.saveCustomSounds(soundList);
            adapter.notifyItemInserted(insertIndex);

            dialog.dismiss();
        });

        dialog.show();
    }

    private void toggleRecording() {
        if (recorderManager.isRecording()) {
            recorderManager.stopRecording();
            if (activeRecordButton != null) activeRecordButton.setText(R.string.btn_record);
            if (activeRecordingFile != null && activeRecordingFile.exists()) {
                selectedAudioPath = activeRecordingFile.getAbsolutePath();
                if (activeStatusTextView != null) activeStatusTextView.setText(R.string.msg_recorded);
            }
        } else {
            activeRecordingFile = soundRepository.createNewRecordingFile();
            boolean success = recorderManager.startRecording(this, activeRecordingFile);
            if (success) {
                if (activeRecordButton != null) activeRecordButton.setText(R.string.btn_stop_record);
                if (activeStatusTextView != null) activeStatusTextView.setText(R.string.msg_recording);
            } else {
                Toast.makeText(this, "Failed to start recording.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void setupColorPalette(LinearLayout container) {
        container.removeAllViews();
        int[] colors = new int[]{
                R.color.sound_red, R.color.sound_blue, R.color.sound_green,
                R.color.sound_orange, R.color.sound_purple, R.color.sound_teal,
                R.color.sound_yellow, R.color.sound_pink
        };

        List<MaterialCardView> colorCards = new ArrayList<>();

        for (int colorResId : colors) {
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(96, 96);
            params.setMargins(8, 8, 8, 8);
            card.setLayoutParams(params);
            card.setRadius(48);
            card.setCardBackgroundColor(ContextCompat.getColor(this, colorResId));
            card.setClickable(true);
            card.setFocusable(true);

            if (colorResId == selectedColorResId) {
                card.setStrokeWidth(6);
                card.setStrokeColor(ContextCompat.getColor(this, R.color.white));
            } else {
                card.setStrokeWidth(0);
            }

            card.setOnClickListener(v -> {
                selectedColorResId = colorResId;
                for (MaterialCardView c : colorCards) {
                    c.setStrokeWidth(0);
                }
                card.setStrokeWidth(6);
                card.setStrokeColor(ContextCompat.getColor(this, R.color.white));
            });

            colorCards.add(card);
            container.addView(card);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (recorderManager != null && recorderManager.isRecording()) {
            recorderManager.stopRecording();
        }
        if (soundManager != null) {
            soundManager.release();
        }
    }
}
