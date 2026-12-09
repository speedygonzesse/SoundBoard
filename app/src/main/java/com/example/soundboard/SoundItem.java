package com.example.soundboard;

public class SoundItem {
    private final String id;
    private final String title;
    private final int colorResId;
    private final int toneType;
    private final int rawResId;
    private final String filePath;
    private final boolean isAddButton;

    // Special constructor for "+" Add Sound button
    public static SoundItem createAddButton() {
        return new SoundItem("ADD_BUTTON", "Add Sound", R.color.card_bg, -1, 0, null, true);
    }

    // Constructor for default tone sounds
    public SoundItem(String id, String title, int colorResId, int toneType) {
        this(id, title, colorResId, toneType, 0, null, false);
    }

    // Constructor for raw resource sounds
    public SoundItem(String id, String title, int colorResId, int toneType, int rawResId) {
        this(id, title, colorResId, toneType, rawResId, null, false);
    }

    // Constructor for file path sounds (audio files or recordings)
    public SoundItem(String id, String title, int colorResId, String filePath) {
        this(id, title, colorResId, -1, 0, filePath, false);
    }

    public SoundItem(String id, String title, int colorResId, int toneType, int rawResId, String filePath, boolean isAddButton) {
        this.id = id;
        this.title = title;
        this.colorResId = colorResId;
        this.toneType = toneType;
        this.rawResId = rawResId;
        this.filePath = filePath;
        this.isAddButton = isAddButton;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getColorResId() {
        return colorResId;
    }

    public int getToneType() {
        return toneType;
    }

    public int getRawResId() {
        return rawResId;
    }

    public String getFilePath() {
        return filePath;
    }

    public boolean isAddButton() {
        return isAddButton;
    }
}
