package com.example.lr2_1;

import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecipeDetailActivity extends AppCompatActivity {

    private MediaPlayer audioPlayer;
    private MediaPlayer timerPlayer; // Плеер для звуков таймера
    private List<RecipeTimer> activeTimers = new ArrayList<>(); // Список активных таймеров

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
        setupTimers(recipeId); // Вызов настройки таймеров
    }

    private void setupTimers(String recipeId) {
        LinearLayout layoutTimers = findViewById(R.id.layoutTimers);
        layoutTimers.removeAllViews();
        activeTimers.clear();

        if (recipeId == null) return;

        // РЕЦЕПТ 1: Овсянка (2 независимых таймера, разные звуки)
        if (recipeId.equals("dish1")) {
            activeTimers.add(new RecipeTimer(layoutTimers, getString(R.string.timer_milk), 2 * 60 * 1000, false, R.raw.timer_sound_1));
            activeTimers.add(new RecipeTimer(layoutTimers, getString(R.string.timer_oats), 5 * 60 * 1000, false, R.raw.timer_sound_2));
        }
        // РЕЦЕПТ 2: Куриный суп (1 таймер, можно менять время)
        else if (recipeId.equals("dish2")) {
            activeTimers.add(new RecipeTimer(layoutTimers, getString(R.string.timer_chicken), 20 * 60 * 1000, true, R.raw.timer_sound_1));
        }
        // РЕЦЕПТ 3: Стейк (1 таймер)
        else if (recipeId.equals("dish3")) {
            activeTimers.add(new RecipeTimer(layoutTimers, getString(R.string.timer_steak), 4 * 60 * 1000, false, R.raw.timer_sound_2));
        }
    }

    // Внутренний класс для инкапсуляции логики одного таймера
    class RecipeTimer {
        CountDownTimer countDownTimer;
        boolean timerRunning;
        long startTimeInMillis;
        long timeLeftInMillis;
        int soundResId;

        TextView tvDisplay;
        Button btnStart, btnPause, btnReset;

        RecipeTimer(LinearLayout container, String title, long timeInMillis, boolean isEditable, int soundResId) {
            this.startTimeInMillis = timeInMillis;
            this.timeLeftInMillis = timeInMillis;
            this.soundResId = soundResId;

            View view = getLayoutInflater().inflate(R.layout.item_timer, container, false);
            container.addView(view);

            TextView tvTitle = view.findViewById(R.id.timerTitle);
            tvTitle.setText(title);

            tvDisplay = view.findViewById(R.id.timerDisplay);
            EditText etInput = view.findViewById(R.id.timerInput);
            Button btnSet = view.findViewById(R.id.btnSetTime);

            btnStart = view.findViewById(R.id.btnStartTimer);
            btnPause = view.findViewById(R.id.btnPauseTimer);
            btnReset = view.findViewById(R.id.btnResetTimer);

            // Настройка редактируемого таймера
            if (isEditable) {
                etInput.setVisibility(View.VISIBLE);
                btnSet.setVisibility(View.VISIBLE);
                btnSet.setOnClickListener(v -> {
                    String input = etInput.getText().toString();
                    if (!input.isEmpty()) {
                        long mins = Long.parseLong(input);
                        startTimeInMillis = mins * 60 * 1000;
                        timeLeftInMillis = startTimeInMillis;
                        updateCountDownText();
                    }
                });
            }

            // Обработчики кнопок таймера
            btnStart.setOnClickListener(v -> {
                if (!timerRunning) startTimer(); // Защита от двойного старта
            });
            btnPause.setOnClickListener(v -> pauseTimer());
            btnReset.setOnClickListener(v -> resetTimer());

            updateCountDownText();
        }

        void startTimer() {
            countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    timeLeftInMillis = millisUntilFinished;
                    updateCountDownText();
                }

                @Override
                public void onFinish() {
                    timerRunning = false;
                    timeLeftInMillis = 0;
                    updateCountDownText();
                    playTimerSound(soundResId);
                    btnStart.setEnabled(true); // Включаем кнопку после окончания
                }
            }.start();

            timerRunning = true;
            btnStart.setEnabled(false); // Отключаем старт во время работы (Защита от бага)
        }

        void pauseTimer() {
            if (timerRunning) {
                countDownTimer.cancel();
                timerRunning = false;
                btnStart.setEnabled(true); // Разблокируем старт
            }
        }

        void resetTimer() {
            if (timerRunning) {
                countDownTimer.cancel();
                timerRunning = false;
            }
            timeLeftInMillis = startTimeInMillis;
            updateCountDownText();
            btnStart.setEnabled(true); // Разблокируем старт
        }

        void updateCountDownText() {
            int minutes = (int) (timeLeftInMillis / 1000) / 60;
            int seconds = (int) (timeLeftInMillis / 1000) % 60;

            String timeLeftFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
            tvDisplay.setText(timeLeftFormatted);

            // Смена цвета если осталась меньше 1 минуты
            if (timeLeftInMillis > 0 && timeLeftInMillis <= 60000) {
                tvDisplay.setTextColor(Color.RED);
            } else {
                tvDisplay.setTextColor(Color.parseColor("#333333"));
            }
        }

        void cancel() {
            if (countDownTimer != null) countDownTimer.cancel();
        }
    }

    private void playTimerSound(int resId) {
        try {
            if (timerPlayer != null) {
                timerPlayer.release();
            }
            timerPlayer = MediaPlayer.create(this, resId);
            if (timerPlayer != null) {
                timerPlayer.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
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
        if (audioPlayer != null && audioPlayer.isPlaying()) audioPlayer.pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAudio();
        // Останавливаем все таймеры и освобождаем плеер при закрытии окна
        for (RecipeTimer timer : activeTimers) {
            timer.cancel();
        }
        if (timerPlayer != null) {
            timerPlayer.release();
            timerPlayer = null;
        }
    }
}