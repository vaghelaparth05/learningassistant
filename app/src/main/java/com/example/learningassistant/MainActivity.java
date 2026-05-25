package com.example.learningassistant;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;

import java.util.ArrayList;

public class MainActivity extends Activity {
    GeminiHelper geminiHelper;
    Handler handler;

    String studentName = "Student";
    String email = "";
    String selectedTopic = "Algorithms";
    int lastScore = 0;

    ArrayList<String> interests = new ArrayList<>();
    ArrayList<String> history = new ArrayList<>();
    ArrayList<String> screenStack = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        geminiHelper = new GeminiHelper();
        handler = new Handler(Looper.getMainLooper());
        showLogin(false);
    }

    void animateRoot(int rootId) {
        LinearLayout root = findViewById(rootId);
        root.setAlpha(0f);
        root.animate().alpha(1f).setDuration(250).start();
    }

    void push(String screen) {
        screenStack.add(screen);
    }

    void showLogin(boolean saveBack) {
        if (saveBack) push("login");
        setContentView(R.layout.activity_login);

        EditText username = findViewById(R.id.loginUsername);
        Button loginButton = findViewById(R.id.loginButton);
        Button createAccountButton = findViewById(R.id.createAccountButton);

        loginButton.setOnClickListener(v -> {
            String name = username.getText().toString().trim();
            if (!name.isEmpty()) {
                studentName = name;
            }
            showHome(true);
        });

        createAccountButton.setOnClickListener(v -> showSetup(true));

        animateRoot(R.id.loginRoot);
    }

    void showSetup(boolean saveBack) {
        if (saveBack) push("setup");
        setContentView(R.layout.activity_setup);

        EditText username = findViewById(R.id.setupUsername);
        EditText emailInput = findViewById(R.id.setupEmail);
        EditText confirmEmail = findViewById(R.id.setupConfirmEmail);
        EditText password = findViewById(R.id.setupPassword);
        EditText confirmPassword = findViewById(R.id.setupConfirmPassword);
        TextView message = findViewById(R.id.setupMessage);
        Button createButton = findViewById(R.id.createNewAccountButton);

        createButton.setOnClickListener(v -> {
            String name = username.getText().toString().trim();
            String userEmail = emailInput.getText().toString().trim();
            String userConfirmEmail = confirmEmail.getText().toString().trim();
            String userPassword = password.getText().toString();
            String userConfirmPassword = confirmPassword.getText().toString();

            if (!name.isEmpty()) {
                studentName = name;
            }

            if (userEmail.isEmpty() || userPassword.isEmpty()) {
                message.setText("Please enter email and password.");
                return;
            }

            if (!userEmail.equals(userConfirmEmail)) {
                message.setText("Email does not match.");
                return;
            }

            if (!userPassword.equals(userConfirmPassword)) {
                message.setText("Password does not match.");
                return;
            }

            email = userEmail;
            showInterests(true);
        });

        animateRoot(R.id.setupRoot);
    }

    void showInterests(boolean saveBack) {
        if (saveBack) push("interests");
        setContentView(R.layout.activity_interests);

        CheckBox cbAlgorithms = findViewById(R.id.cbAlgorithms);
        CheckBox cbDataStructures = findViewById(R.id.cbDataStructures);
        CheckBox cbWebDevelopment = findViewById(R.id.cbWebDevelopment);
        CheckBox cbTesting = findViewById(R.id.cbTesting);
        CheckBox cbCyberSecurity = findViewById(R.id.cbCyberSecurity);
        Button nextButton = findViewById(R.id.interestsNextButton);

        cbAlgorithms.setChecked(true);

        nextButton.setOnClickListener(v -> {
            interests.clear();

            if (cbAlgorithms.isChecked()) {
                interests.add("Algorithms");
            }

            if (cbDataStructures.isChecked()) {
                interests.add("Data Structures");
            }

            if (cbWebDevelopment.isChecked()) {
                interests.add("Web Development");
            }

            if (cbTesting.isChecked()) {
                interests.add("Testing");
            }

            if (cbCyberSecurity.isChecked()) {
                interests.add("Cyber Security");
            }

            if (interests.isEmpty()) {
                interests.add("Algorithms");
            }

            selectedTopic = interests.get(0);
            showHome(true);
        });

        animateRoot(R.id.interestsRoot);
    }

    void showHome(boolean saveBack) {
        if (saveBack) push("home");
        setContentView(R.layout.activity_home);

        TextView homeTitle = findViewById(R.id.homeTitle);
        TextView taskCard = findViewById(R.id.taskCard);
        Button openTaskButton = findViewById(R.id.openTaskButton);

        homeTitle.setText("Hello,\n" + studentName);
        taskCard.setText("Generated Task 1\nSmall assessment based on your interest: " + selectedTopic);

        openTaskButton.setOnClickListener(v -> showTask(true));

        animateRoot(R.id.homeRoot);
    }

    void showTask(boolean saveBack) {
        if (saveBack) push("task");
        setContentView(R.layout.activity_task);

        TextView taskTopic = findViewById(R.id.taskTopic);
        RadioGroup q1Group = findViewById(R.id.q1Group);
        RadioGroup q2Group = findViewById(R.id.q2Group);
        Button hintButton = findViewById(R.id.generateHintButton);
        Button submitButton = findViewById(R.id.submitTaskButton);
        TextView promptText = findViewById(R.id.taskPromptText);
        TextView responseText = findViewById(R.id.taskResponseText);
        TextView statusText = findViewById(R.id.taskStatusText);

        taskTopic.setText("Generated by AI for: " + selectedTopic);

        hintButton.setOnClickListener(v -> {
            String prompt = "Give one short hint for this student question without giving the full answer: Which option is most important when solving a programming problem?";
            promptText.setText("Prompt:\n" + prompt);
            responseText.setText("Waiting for response...");
            statusText.setText("Loading hint...");
            askLlm(prompt, responseText, statusText);
        });

        submitButton.setOnClickListener(v -> {
            lastScore = 0;

            if (q1Group.getCheckedRadioButtonId() == R.id.q1Correct) {
                lastScore++;
            }

            if (q2Group.getCheckedRadioButtonId() == R.id.q2Correct) {
                lastScore++;
            }

            history.add("Generated Task 1 score: " + lastScore + "/2");
            showResults(true);
        });

        animateRoot(R.id.taskRoot);
    }

    void showResults(boolean saveBack) {
        if (saveBack) push("results");
        setContentView(R.layout.activity_results);

        TextView scoreText = findViewById(R.id.scoreText);
        TextView promptText = findViewById(R.id.resultsPromptText);
        TextView responseText = findViewById(R.id.resultsResponseText);
        TextView statusText = findViewById(R.id.resultsStatusText);
        Button explainButton = findViewById(R.id.explainAnswersButton);
        Button continueButton = findViewById(R.id.continueButton);

        scoreText.setText("Score: " + lastScore + "/2");

        explainButton.setOnClickListener(v -> {
            String prompt = "The student scored " + lastScore + " out of 2. Explain why the correct answers are correct and how the student can improve. Keep it simple.";
            promptText.setText("Prompt:\n" + prompt);
            responseText.setText("Waiting for response...");
            statusText.setText("Loading explanation...");
            askLlm(prompt, responseText, statusText);
        });

        continueButton.setOnClickListener(v -> showHome(true));

        animateRoot(R.id.resultsRoot);
    }

    void askLlm(String prompt, TextView responseText, TextView statusText) {
        geminiHelper.askGemini(prompt, new GeminiCallback() {
            @Override
            public void onSuccess(String result) {
                handler.post(() -> {
                    responseText.setText("Response:\n" + result);
                    statusText.setText("Completed");
                });
            }

            @Override
            public void onFailure(String error) {
                handler.post(() -> {
                    responseText.setText("Response:\n" + error);
                    statusText.setText("Failed");
                });
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (screenStack.size() <= 1) {
            finish();
            return;
        }

        screenStack.remove(screenStack.size() - 1);
        String previous = screenStack.get(screenStack.size() - 1);

        if (previous.equals("login")) {
            showLogin(false);
        } else if (previous.equals("setup")) {
            showSetup(false);
        } else if (previous.equals("interests")) {
            showInterests(false);
        } else if (previous.equals("home")) {
            showHome(false);
        } else if (previous.equals("task")) {
            showTask(false);
        } else if (previous.equals("results")) {
            showResults(false);
        } else {
            showLogin(false);
        }
    }
}