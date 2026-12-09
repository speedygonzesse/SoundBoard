package com.example.soundboard;

import android.content.Context;
import android.media.MediaRecorder;
import android.os.Build;
import android.util.Log;

import java.io.File;

public class AudioRecorderManager {
    private static final String TAG = "AudioRecorderManager";
    private MediaRecorder mediaRecorder;
    private boolean isRecording = false;

    public boolean startRecording(Context context, File outputFile) {
        try {
            stopRecording();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                mediaRecorder = new MediaRecorder(context);
            } else {
                mediaRecorder = new MediaRecorder();
            }

            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            mediaRecorder.setOutputFile(outputFile.getAbsolutePath());

            mediaRecorder.prepare();
            mediaRecorder.start();
            isRecording = true;
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error starting recording", e);
            releaseRecorder();
            return false;
        }
    }

    public boolean stopRecording() {
        if (isRecording && mediaRecorder != null) {
            try {
                mediaRecorder.stop();
            } catch (Exception e) {
                Log.e(TAG, "Error stopping recording", e);
            } finally {
                releaseRecorder();
            }
            return true;
        }
        return false;
    }

    public boolean isRecording() {
        return isRecording;
    }

    private void releaseRecorder() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.release();
            } catch (Exception e) {
                Log.e(TAG, "Error releasing recorder", e);
            }
            mediaRecorder = null;
        }
        isRecording = false;
    }
}
