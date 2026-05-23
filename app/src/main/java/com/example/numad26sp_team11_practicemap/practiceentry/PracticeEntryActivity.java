package com.example.numad26sp_team11_practicemap.practiceentry;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.numad26sp_team11_practicemap.R;
import com.example.numad26sp_team11_practicemap.model.ScoreSection;
import com.example.numad26sp_team11_practicemap.viewmodel.PdfScoreViewModel;
import com.example.numad26sp_team11_practicemap.viewmodel.SectionViewModel;

public class PracticeEntryActivity extends AppCompatActivity {

    private int sectionId;
    private int scoreId;
    private SectionViewModel sectionViewModel;
    private PdfScoreViewModel scoreViewModel;
    private TextView textLastPracticed;
    private EditText inputInterval;
    private EditText inputNotes;
    private ScoreSection currentSection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_practice_entry);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sectionId = getIntent().getIntExtra("section_id", -1);
        scoreId = getIntent().getIntExtra("score_id", -1);

        sectionViewModel = new ViewModelProvider(this).get(SectionViewModel.class);
        scoreViewModel = new ViewModelProvider(this).get(PdfScoreViewModel.class);


        TextView textScoreDefault = findViewById(R.id.text_score_default);
        textLastPracticed = findViewById(R.id.text_last_practiced);
        inputInterval = findViewById(R.id.input_interval);
        Button btnPracticedToday = findViewById(R.id.btn_practiced_today);
        Button btnSave = findViewById(R.id.btn_save);
        CheckBox checkboxCompleted = findViewById(R.id.checkbox_completed);
        inputNotes = findViewById(R.id.input_notes);

        // Disable/enable fields when checkbox changes:
        checkboxCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            textLastPracticed.setEnabled(!isChecked);
            inputInterval.setEnabled(!isChecked);
            btnPracticedToday.setEnabled(!isChecked);
        });


        scoreViewModel.getScoreById(scoreId).observe(this, score -> {
            if (score != null) {
                textScoreDefault.setText("Score default: Every " + score.practiceInterval + " days");
                inputInterval.setHint(String.valueOf(score.practiceInterval));
            }
        });

        sectionViewModel.getSectionById(sectionId).observe(this, section -> {
            if (section != null) {
                currentSection = section;
                checkboxCompleted.setChecked(section.isCompleted);

                // Disable date/interval fields if already completed
                textLastPracticed.setEnabled(!section.isCompleted);
                inputInterval.setEnabled(!section.isCompleted);

                String lastPracticed = "Never";
                if (section.isCompleted) {
                    lastPracticed = "Completed";
                } else if (section.lastPracticedDate != null) {
                    lastPracticed = section.lastPracticedDate;
                }
                textLastPracticed.setText(lastPracticed);
                if (section.practiceInterval != null) {
                    inputInterval.setText(String.valueOf(section.practiceInterval));
                }
                if (section.notes != null) {
                    inputNotes.setText(section.notes);
                }
            }
        });

        textLastPracticed.setOnClickListener(v -> {
            java.time.LocalDate today = java.time.LocalDate.now();
            DatePickerDialog picker = new DatePickerDialog(this, (view, year, month, day) -> {
                java.time.LocalDate selected = java.time.LocalDate.of(year, month + 1, day);
                textLastPracticed.setText(selected.toString()); // set text to selected date
            }, today.getYear(), today.getMonthValue() - 1, today.getDayOfMonth());
            picker.getDatePicker().setMaxDate(System.currentTimeMillis());
            picker.show();
        });


        btnPracticedToday.setOnClickListener(v -> {
            String today = java.time.LocalDate.now().toString();
            textLastPracticed.setText(today);
        });


        btnSave.setOnClickListener(v -> {
            if (currentSection == null) return;

            currentSection.isCompleted = checkboxCompleted.isChecked();

            if (!currentSection.isCompleted) {
                // Only update interval/date if not marking as completed
                String intervalText = inputInterval.getText().toString();
                // FREQUENCY VALIDATION
                if (!intervalText.isEmpty()) {
                    try {
                        int interval = Integer.parseInt(intervalText);
                        if (interval <= 0) {
                            inputInterval.setError("Must be a positive number");
                            return;
                        }
                        currentSection.practiceInterval = interval;
                    } catch (NumberFormatException e) {
                        inputInterval.setError("Invalid number");
                        return;
                    }
                } else {
                    currentSection.practiceInterval = null;
                }
                // LAST PRACTICED DATE UPDATE
                currentSection.lastPracticedDate = textLastPracticed.getText().toString().equals("Never")
                        ? null
                        : textLastPracticed.getText().toString();
            }

            currentSection.notes = inputNotes.getText().toString().trim().isEmpty()
                    ? null
                    : inputNotes.getText().toString().trim();

            sectionViewModel.updateSection(currentSection);
            finish();
        });

    }
}