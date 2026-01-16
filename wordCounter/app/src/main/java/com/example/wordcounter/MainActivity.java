package com.example.wordcounter;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import com.example.wordcounter.databinding.ActivityMainBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private SharedPreferences sharedbenPref;
    private static final String PREF_NAME = "WordCounterPrefs";
    private static final String KEY_SAVED_TEXT = "saved_text";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize ViewBinding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize SharedPreferences
        sharedbenPref = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        // Set up interactions
        setupTextWatcher();
        setupButtons();
        setupBackPressHandler();

        // Restore saved text
        restoreText();
    }

    private void restoreText() {
        String savedText = sharedbenPref.getString(KEY_SAVED_TEXT, "");
        if (!savedText.isEmpty()) {
            binding.etInput.setText(savedText);
            // Move cursor to end
            binding.etInput.setSelection(savedText.length());
            // Calculate stats immediately
            calculateStats(savedText);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveText();
    }

    private void saveText() {
        String currentText = binding.etInput.getText().toString();
        sharedbenPref.edit().putString(KEY_SAVED_TEXT, currentText).apply();
    }

    private void setupTextWatcher() {
        binding.etInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateStats(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Not needed
            }
        });
    }

    private void setupButtons() {
        binding.btnClear.setOnClickListener(v -> {
            binding.etInput.setText("");
            // Clear from prefs as well
            sharedbenPref.edit().remove(KEY_SAVED_TEXT).apply();
            calculateStats("");
        });
    }

    private void setupBackPressHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showExitConfirmationDialog();
            }
        });
    }

    private void showExitConfirmationDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Exit App")
                .setMessage("\nAre you sure you want to exit?")
                .setNegativeButton("Cancel", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setPositiveButton("Exit", (dialog, which) -> {
                    finish();
                })
                .show();
    }

    private void calculateStats(String text) {
        if (text == null || text.trim().isEmpty()) {
            updateUI(0, 0, 0, 0);
            return;
        }

        String trimmedText = text.trim();

        // Count Characters
        int charCount = text.length();

        // Count Words
        String[] words = trimmedText.split("\\s+");
        int wordCount = words.length;
        if (trimmedText.isEmpty()) {
            wordCount = 0;
        }

        // Count Sentences using Regex to match punctuation (. ! ?)
        int sentenceCount = 0;
        Pattern pattern = Pattern.compile("[.!?]+");
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            sentenceCount++;
        }

        // Calculate Reading Time (Average 200 WPM)
        int readingTimeSeconds = (int) Math.ceil(wordCount * 0.3);

        updateUI(wordCount, charCount, sentenceCount, readingTimeSeconds);
    }

    private void updateUI(int wordCount, int charCount, int sentenceCount, int readingTimeSeconds) {
        binding.tvWordCount.setText(String.valueOf(wordCount));
        binding.tvCharCount.setText(String.valueOf(charCount));
        binding.tvSentenceCount.setText(String.valueOf(sentenceCount));

        if (readingTimeSeconds < 60) {
            binding.tvReadingTime.setText(readingTimeSeconds + "s");
        } else {
            int minutes = readingTimeSeconds / 60;
            binding.tvReadingTime.setText("~" + minutes + " min");
        }
    }
}
