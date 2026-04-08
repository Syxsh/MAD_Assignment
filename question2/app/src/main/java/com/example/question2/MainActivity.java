package com.example.question2;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;
    private Button btnPlay, btnPause, btnStop;
    private TextView tvAudioStatus;

    private VideoView videoView;
    private Button btnStreamVideo;
    private EditText etVideoUrl;
    private TextView tvVideoStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initAudioPlayer();
        initVideoPlayer();
    }

    // ==========================================
    // PART A - Play audio file from disk
    // ==========================================
    private void initAudioPlayer() {
        btnPlay = findViewById(R.id.btnPlay);
        btnPause = findViewById(R.id.btnPause);
        btnStop = findViewById(R.id.btnStop);
        tvAudioStatus = findViewById(R.id.tvAudioStatus);

        // Load audio from raw resource (stored on disk in res/raw/)
        mediaPlayer = MediaPlayer.create(this, R.raw.sample_audio);
        tvAudioStatus.setText("Audio ready");

        mediaPlayer.setOnCompletionListener(mp ->
                tvAudioStatus.setText("Playback complete")
        );

        btnPlay.setOnClickListener(v -> {
            if (mediaPlayer != null) {
                mediaPlayer.start();
                tvAudioStatus.setText("Playing...");
            }
        });

        btnPause.setOnClickListener(v -> {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                tvAudioStatus.setText("Paused");
            }
        });

        btnStop.setOnClickListener(v -> {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                mediaPlayer.seekTo(0);
                tvAudioStatus.setText("Stopped");
            }
        });
    }

    // ==========================================
    // PART B - Stream video from URL
    // ==========================================
    private void initVideoPlayer() {
        videoView = findViewById(R.id.videoView);
        btnStreamVideo = findViewById(R.id.btnStreamVideo);
        etVideoUrl = findViewById(R.id.etVideoUrl);
        tvVideoStatus = findViewById(R.id.tvVideoStatus);

        MediaController mediaController = new MediaController(this);
        mediaController.setAnchorView(videoView);
        videoView.setMediaController(mediaController);

        btnStreamVideo.setOnClickListener(v -> {
            String url = etVideoUrl.getText().toString().trim();
            if (url.isEmpty()) {
                Toast.makeText(this, "Enter a video URL", Toast.LENGTH_SHORT).show();
                return;
            }

            tvVideoStatus.setText("Buffering...");
            videoView.setVideoURI(Uri.parse(url));

            videoView.setOnPreparedListener(mp -> {
                tvVideoStatus.setText("Playing");
                videoView.start();
            });

            videoView.setOnErrorListener((mp, what, extra) -> {
                tvVideoStatus.setText("Error");
                Toast.makeText(this, "Cannot play this URL", Toast.LENGTH_SHORT).show();
                return true;
            });

            videoView.setOnCompletionListener(mp ->
                    tvVideoStatus.setText("Completed")
            );
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }
}