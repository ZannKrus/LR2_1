package com.example.lr2_1;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;
import androidx.appcompat.app.AppCompatActivity;

public class RecipeDetailActivity extends AppCompatActivity {

    private MediaPlayer audioPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LocaleHelper.setLocale(this, LocaleHelper.getLanguage(this));
        setContentView(R.layout.activity_recipe_detail);

        String recipeId = getIntent().getStringExtra("RECIPE_ID");
        int titleId = getIntent().getIntExtra("TITLE_ID", 0);
        int ingredientsId = getIntent().getIntExtra("INGREDIENTS_ID", 0);
        int stepsId = getIntent().getIntExtra("STEPS_ID", 0);

        TextView title = findViewById(R.id.detailTitle);
        TextView ingredients = findViewById(R.id.detailIngredients);
        TextView steps = findViewById(R.id.detailSteps);
        TextView labelIngredients = findViewById(R.id.detailLabelIngredients);
        TextView labelSteps = findViewById(R.id.detailLabelSteps);
        Button btnBack = findViewById(R.id.btnBack);

        if (titleId != 0) title.setText(titleId);
        if (ingredientsId != 0) ingredients.setText(ingredientsId);
        if (stepsId != 0) steps.setText(stepsId);

        labelIngredients.setText(R.string.ingredients_label);
        labelSteps.setText(R.string.steps_label);
        btnBack.setOnClickListener(v -> finish());

        setupMedia(recipeId);
    }

    private void setupMedia(String recipeId) {
        if (recipeId == null) return;

        LinearLayout layoutAudio = findViewById(R.id.layoutAudio);
        Button btnPlayAudio = findViewById(R.id.btnPlayAudio);
        Button btnStopAudio = findViewById(R.id.btnStopAudio);
        View layoutVideo = findViewById(R.id.layoutVideo);
        VideoView videoView = findViewById(R.id.videoView);

        String lang = LocaleHelper.getLanguage(this);
        String audioFileName = recipeId + "_audio_" + lang;

        int audioResId = getResources().getIdentifier(audioFileName, "raw", getPackageName());

        if (audioResId != 0) {
            layoutAudio.setVisibility(View.VISIBLE);

            btnPlayAudio.setOnClickListener(v -> {
                if (audioPlayer == null) {
                    audioPlayer = MediaPlayer.create(this, audioResId);
                    audioPlayer.setOnCompletionListener(mp -> {
                        mp.release();
                        audioPlayer = null;
                    });
                }
                if (!audioPlayer.isPlaying()) {
                    audioPlayer.start();
                }
            });

            btnStopAudio.setOnClickListener(v -> stopAudio());
        }

        String videoFileName = recipeId + "_vid";
        int videoResId = getResources().getIdentifier(videoFileName, "raw", getPackageName());

        if (videoResId != 0) {
            layoutVideo.setVisibility(View.VISIBLE);
            String videoPath = "android.resource://" + getPackageName() + "/" + videoResId;
            videoView.setVideoURI(Uri.parse(videoPath));

            MediaController mediaController = new MediaController(this);
            videoView.setMediaController(mediaController);
            mediaController.setAnchorView(videoView);
        }
    }

    private void stopAudio() {
        if (audioPlayer != null) {
            if (audioPlayer.isPlaying()) {
                audioPlayer.stop();
            }
            audioPlayer.release();
            audioPlayer = null;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (audioPlayer != null && audioPlayer.isPlaying()) {
            audioPlayer.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAudio();
    }
}