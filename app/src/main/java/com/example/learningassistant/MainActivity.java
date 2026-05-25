package com.example.learningassistant;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends Activity {
    GeminiHelper geminiHelper;
    Handler handler;

    String studentName = "Student";
    String email = "student@example.com";
    String selectedTopic = "Algorithms";
    String accountPlan = "Free";

    int lastScore = 0;
    int totalQuestions = 0;
    int correctAnswers = 0;
    int incorrectAnswers = 0;

    ArrayList<String> interests = new ArrayList<>();
    ArrayList<String> history = new ArrayList<>();
    ArrayList<String> screenStack = new ArrayList<>();

    OnBackInvokedCallback backCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        geminiHelper = new GeminiHelper();
        handler = new Handler(Looper.getMainLooper());

        screenStack.clear();
        screenStack.add("login");

        setupSystemBackButton();
        showLogin(false);
    }

    void setupSystemBackButton() {
        if (Build.VERSION.SDK_INT >= 33) {
            backCallback = () -> goBack();

            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                    backCallback
            );
        }
    }

    void animateRoot(int rootId) {
        LinearLayout root = findViewById(rootId);
        root.setAlpha(0f);
        root.animate().alpha(1f).setDuration(250).start();
    }

    void push(String screen) {
        if (screenStack.size() == 0 || !screenStack.get(screenStack.size() - 1).equals(screen)) {
            screenStack.add(screen);
        }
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
        TextView accountTypeText = findViewById(R.id.accountTypeText);
        TextView taskCard = findViewById(R.id.taskCard);

        Button openTaskButton = findViewById(R.id.openTaskButton);
        Button profileButton = findViewById(R.id.profileButton);
        Button historyButton = findViewById(R.id.historyButton);
        Button upgradeButton = findViewById(R.id.upgradeButton);

        homeTitle.setText("Hello,\n" + studentName);
        accountTypeText.setText("Account: " + accountPlan);
        taskCard.setText("Generated Task 1\nSmall assessment based on your interest: " + selectedTopic);

        openTaskButton.setOnClickListener(v -> showTask(true));
        profileButton.setOnClickListener(v -> showProfile(true));
        historyButton.setOnClickListener(v -> showHistory(true));
        upgradeButton.setOnClickListener(v -> showUpgrade(true));

        animateRoot(R.id.homeRoot);
    }

    void showTask(boolean saveBack) {
        if (saveBack) push("task");
        setContentView(R.layout.activity_task);

        Button backButton = findViewById(R.id.taskBackButton);
        TextView taskTopic = findViewById(R.id.taskTopic);
        RadioGroup q1Group = findViewById(R.id.q1Group);
        RadioGroup q2Group = findViewById(R.id.q2Group);
        Button hintButton = findViewById(R.id.generateHintButton);
        Button submitButton = findViewById(R.id.submitTaskButton);
        TextView promptText = findViewById(R.id.taskPromptText);
        TextView responseText = findViewById(R.id.taskResponseText);
        TextView statusText = findViewById(R.id.taskStatusText);

        taskTopic.setText("Generated by AI for: " + selectedTopic);

        backButton.setOnClickListener(v -> goBack());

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

            totalQuestions = totalQuestions + 2;
            correctAnswers = correctAnswers + lastScore;
            incorrectAnswers = totalQuestions - correctAnswers;

            history.add("Generated Task 1 | Topic: " + selectedTopic + " | Score: " + lastScore + "/2");

            showResults(true);
        });

        animateRoot(R.id.taskRoot);
    }

    void showResults(boolean saveBack) {
        if (saveBack) push("results");
        setContentView(R.layout.activity_results);

        Button backButton = findViewById(R.id.resultsBackButton);
        TextView scoreText = findViewById(R.id.scoreText);
        TextView promptText = findViewById(R.id.resultsPromptText);
        TextView responseText = findViewById(R.id.resultsResponseText);
        TextView statusText = findViewById(R.id.resultsStatusText);
        Button explainButton = findViewById(R.id.explainAnswersButton);
        Button continueButton = findViewById(R.id.continueButton);

        scoreText.setText("Score: " + lastScore + "/2");

        backButton.setOnClickListener(v -> goBack());

        explainButton.setOnClickListener(v -> {
            String prompt = "The student scored " + lastScore + " out of 2. Explain why the correct answers are correct and how the student can improve. Keep it simple.";
            promptText.setText("Prompt:\n" + prompt);
            responseText.setText("Waiting for response...");
            statusText.setText("Loading explanation...");
            askLlm(prompt, responseText, statusText);
        });

        continueButton.setOnClickListener(v -> goToHomeFromResults());

        animateRoot(R.id.resultsRoot);
    }

    void showProfile(boolean saveBack) {
        if (saveBack) push("profile");
        setContentView(R.layout.activity_profile);

        Button backButton = findViewById(R.id.profileBackButton);
        TextView profileNameText = findViewById(R.id.profileNameText);
        TextView profileEmailText = findViewById(R.id.profileEmailText);
        TextView profileTotalText = findViewById(R.id.profileTotalText);
        TextView profileCorrectText = findViewById(R.id.profileCorrectText);
        TextView profileWrongText = findViewById(R.id.profileWrongText);
        TextView profilePlanText = findViewById(R.id.profilePlanText);
        Button shareProfileButton = findViewById(R.id.shareProfileButton);

        profileNameText.setText(studentName);
        profileEmailText.setText(email);
        profileTotalText.setText("Total Questions\n" + totalQuestions);
        profileCorrectText.setText("Correctly Answered\n" + correctAnswers);
        profileWrongText.setText("Incorrect Answers: " + incorrectAnswers);
        profilePlanText.setText("Account Plan: " + accountPlan);

        backButton.setOnClickListener(v -> goBack());

        shareProfileButton.setOnClickListener(v -> shareProfile());

        animateRoot(R.id.profileRoot);
    }

    void showHistory(boolean saveBack) {
        if (saveBack) push("history");
        setContentView(R.layout.activity_history);

        Button backButton = findViewById(R.id.historyBackButton);
        Button clearHistoryButton = findViewById(R.id.clearHistoryButton);
        TextView historyListText = findViewById(R.id.historyListText);

        historyListText.setText(getHistoryText());

        backButton.setOnClickListener(v -> goBack());

        clearHistoryButton.setOnClickListener(v -> {
            history.clear();
            historyListText.setText(getHistoryText());
            Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show();
        });

        animateRoot(R.id.historyRoot);
    }

    void showUpgrade(boolean saveBack) {
        if (saveBack) push("upgrade");
        setContentView(R.layout.activity_upgrade);

        Button backButton = findViewById(R.id.upgradeBackButton);
        Button starterButton = findViewById(R.id.starterPurchaseButton);
        Button intermediateButton = findViewById(R.id.intermediatePurchaseButton);
        Button advancedButton = findViewById(R.id.advancedPurchaseButton);
        TextView paymentBoxText = findViewById(R.id.paymentBoxText);
        TextView purchaseStatusText = findViewById(R.id.purchaseStatusText);

        backButton.setOnClickListener(v -> goBack());

        starterButton.setOnClickListener(v -> purchasePlan("Starter", paymentBoxText, purchaseStatusText));
        intermediateButton.setOnClickListener(v -> purchasePlan("Intermediate", paymentBoxText, purchaseStatusText));
        advancedButton.setOnClickListener(v -> purchasePlan("Advanced", paymentBoxText, purchaseStatusText));

        animateRoot(R.id.upgradeRoot);
    }

    void purchasePlan(String plan, TextView paymentBoxText, TextView purchaseStatusText) {
        paymentBoxText.setText("Google Pay style payment\nPlan: " + plan + "\nStatus: Processing...");
        purchaseStatusText.setText("Please wait...");

        handler.postDelayed(() -> {
            accountPlan = plan;
            purchaseStatusText.setText("Purchase successful. Account upgraded to " + plan + ".");
            paymentBoxText.setText("Payment completed\nSelected plan: " + plan);
            history.add("Purchased " + plan + " account upgrade");
            Toast.makeText(this, "Upgrade successful", Toast.LENGTH_SHORT).show();
        }, 1200);
    }

    void shareProfile() {
        String profileText =
                "Learning Assistant Profile\n" +
                        "Name: " + studentName + "\n" +
                        "Email: " + email + "\n" +
                        "Account: " + accountPlan + "\n" +
                        "Main Interest: " + selectedTopic + "\n" +
                        "Total Questions: " + totalQuestions + "\n" +
                        "Correct Answers: " + correctAnswers + "\n" +
                        "Incorrect Answers: " + incorrectAnswers;

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "My Learning Assistant Profile");
        intent.putExtra(Intent.EXTRA_TEXT, profileText);

        startActivity(Intent.createChooser(intent, "Share Profile"));
    }

    String getHistoryText() {
        if (history.isEmpty()) {
            return "No learning history yet.";
        }

        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < history.size(); i++) {
            builder.append(i + 1).append(". ").append(history.get(i)).append("\n\n");
        }

        return builder.toString();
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

    void goToHomeFromResults() {
        screenStack.clear();
        screenStack.add("login");
        screenStack.add("home");
        showHome(false);
    }

    void goBack() {
        Toast.makeText(this, "Back pressed. Stack: " + screenStack.toString(), Toast.LENGTH_SHORT).show();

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
        } else if (previous.equals("profile")) {
            showProfile(false);
        } else if (previous.equals("history")) {
            showHistory(false);
        } else if (previous.equals("upgrade")) {
            showUpgrade(false);
        } else {
            showHome(false);
        }
    }

    @Override
    public void onBackPressed() {
        goBack();
    }

    @Override
    protected void onDestroy() {
        if (Build.VERSION.SDK_INT >= 33 && backCallback != null) {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(backCallback);
        }

        super.onDestroy();
    }
}