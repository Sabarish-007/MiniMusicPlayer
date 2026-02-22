package com.example.minimusicplayer;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView songName;
    private SeekBar seekBar;
    private ImageButton btnPlay, btnNext, btnPrev, btnStop;

    private MediaPlayer mediaPlayer;
    private int currentSongIndex = 0;

    // ONLY 3 SONGS
    private int[] songs = {
            R.raw.song1,
            R.raw.song2,
            R.raw.song3
    };

    private String[] songTitles = {
            "Song 1",
            "Song 2",
            "Song 3"
    };

    private Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        songName = findViewById(R.id.songName);
        seekBar = findViewById(R.id.seekBar);
        btnPlay = findViewById(R.id.btnPlay);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);
        btnStop = findViewById(R.id.btnStop);

        loadSong();

        // PLAY / PAUSE
        btnPlay.setOnClickListener(v -> {
            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    btnPlay.setImageResource(android.R.drawable.ic_media_play);
                } else {
                    mediaPlayer.start();
                    btnPlay.setImageResource(android.R.drawable.ic_media_pause);
                    updateSeekBar();
                }
            }
        });

        // STOP (reset to beginning)
        btnStop.setOnClickListener(v -> {
            if (mediaPlayer != null) {
                mediaPlayer.pause();
                mediaPlayer.seekTo(0);
                btnPlay.setImageResource(android.R.drawable.ic_media_play);
                seekBar.setProgress(0);
            }
        });

        // NEXT SONG
        btnNext.setOnClickListener(v -> {
            currentSongIndex = (currentSongIndex + 1) % songs.length;
            loadSong();
        });

        // PREVIOUS SONG
        btnPrev.setOnClickListener(v -> {
            currentSongIndex = (currentSongIndex - 1 + songs.length) % songs.length;
            loadSong();
        });

        // SEEK BAR CHANGE
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    // LOAD SONG METHOD
    private void loadSong() {

        if (mediaPlayer != null) {
            mediaPlayer.release();
        }

        mediaPlayer = MediaPlayer.create(this, songs[currentSongIndex]);
        songName.setText(songTitles[currentSongIndex]);

        seekBar.setMax(mediaPlayer.getDuration());
        seekBar.setProgress(0);

        mediaPlayer.start();
        btnPlay.setImageResource(android.R.drawable.ic_media_pause);

        updateSeekBar();

        // Auto move to next song when finished
        mediaPlayer.setOnCompletionListener(mp -> {
            currentSongIndex = (currentSongIndex + 1) % songs.length;
            loadSong();
        });
    }

    // UPDATE SEEK BAR
    private void updateSeekBar() {

        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            seekBar.setProgress(mediaPlayer.getCurrentPosition());

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    updateSeekBar();
                }
            }, 500);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}