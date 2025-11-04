package com.eduno.challenges;

import android.os.Handler;
import android.os.Looper;
import com.eduno.model.Challenge;
import com.eduno.model.Question;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

public class ChallengeRepository {
    private final List<Challenge> soloChallenges;
    private final List<Challenge> groupChallenges;
    private int userStreak;
    private Challenge dailyChallenge;
    private boolean isLoading;
    private String errorMessage;
    private final StateUpdateCallback stateUpdateCallback;

    // OpenAI API configuration
    private static final String OPENAI_API_KEY = "YOUR_OPENAI_API_KEY"; // Replace with your actual API key
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";

    public interface StateUpdateCallback {
        void onStateUpdate(ChallengeViewState newState);
    }

    public ChallengeRepository(StateUpdateCallback callback) {
        this.stateUpdateCallback = callback;
        this.soloChallenges = new ArrayList<>();
        this.groupChallenges = new ArrayList<>();
        this.userStreak = 0;
        this.isLoading = false;
        this.errorMessage = "";

        loadMockData();
    }

    private void loadMockData() {
        // Create mock solo challenges
        Challenge solo1 = new Challenge();
        solo1.setId("solo_1");
        solo1.setTitle("Mathematics Practice");
        solo1.setDescription("Brush up on your algebra and calculus skills");
        solo1.setTopic("Mathematics");
        solo1.setType("solo");
        solo1.setQuestionCount(10);
        solo1.setDifficulty("Easy");
        soloChallenges.add(solo1);

        Challenge solo2 = new Challenge();
        solo2.setId("solo_2");
        solo2.setTitle("Science Quiz");
        solo2.setDescription("Test your knowledge of physics, chemistry, and biology");
        solo2.setTopic("Science");
        solo2.setType("solo");
        solo2.setQuestionCount(15);
        solo2.setDifficulty("Medium");
        soloChallenges.add(solo2);

        // Create mock group challenges
        Challenge group1 = new Challenge();
        group1.setId("group_1");
        group1.setTitle("Team Math Challenge");
        group1.setDescription("Compete with your friends in mathematics");
        group1.setTopic("Mathematics");
        group1.setType("group");
        group1.setQuestionCount(20);
        group1.setDifficulty("Hard");
        group1.setParticipants(Arrays.asList("user1", "user2", "user3", "user4"));
        groupChallenges.add(group1);

        notifyStateChange();
    }

    public void generateAIDailyChallenge(String topic) {
        setLoading(true);
        setError("");

        // Generate AI questions for daily challenge
        generateAIQuestions(topic, "Medium", 5, "daily");
    }

    public void generateCustomChallenge(String topic, String difficulty, int questionCount, String challengeType) {
        setLoading(true);
        setError("");

        // Generate AI questions for custom challenge
        generateAIQuestions(topic, difficulty, questionCount, challengeType);
    }

    private void generateAIQuestions(String topic, String difficulty, int questionCount, String challengeType) {
        new Thread(() -> {
            try {
                // Create OpenAI API request
                JSONObject requestBody = new JSONObject();
                requestBody.put("model", "gpt-3.5-turbo");

                // Create system message with instructions
                String systemMessage = "You are an educational quiz generator. Create " + questionCount +
                        " multiple-choice questions about " + topic + " at " + difficulty + " difficulty level. " +
                        "Format each question as JSON with: questionText, options (array of 4 strings), correctAnswerIndex (0-3), and explanation.";

                JSONArray messages = new JSONArray();
                JSONObject systemMsg = new JSONObject();
                systemMsg.put("role", "system");
                systemMsg.put("content", systemMessage);
                messages.put(systemMsg);

                JSONObject userMsg = new JSONObject();
                userMsg.put("role", "user");
                userMsg.put("content", "Generate " + questionCount + " quiz questions about " + topic);
                messages.put(userMsg);

                requestBody.put("messages", messages);
                requestBody.put("max_tokens", 2000);
                requestBody.put("temperature", 0.7);

                // Make API call
                URL url = new URL(OPENAI_API_URL);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Authorization", "Bearer " + OPENAI_API_KEY);
                connection.setDoOutput(true);

                // Send request
                OutputStream os = connection.getOutputStream();
                os.write(requestBody.toString().getBytes());
                os.flush();
                os.close();

                // Read response
                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    // Parse response and create challenge
                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray choices = jsonResponse.getJSONArray("choices");
                    if (choices.length() > 0) {
                        JSONObject firstChoice = choices.getJSONObject(0);
                        JSONObject message = firstChoice.getJSONObject("message");
                        String content = message.getString("content");

                        // Parse the generated questions (this is a simplified version)
                        List<Question> questions = parseGeneratedQuestions(content, questionCount);

                        // Create challenge with AI-generated questions
                        createChallengeWithQuestions(topic, difficulty, questionCount, challengeType, questions);
                    } else {
                        throw new Exception("No response from AI");
                    }
                } else {
                    throw new Exception("API request failed with code: " + responseCode);
                }
            } catch (Exception e) {
                e.printStackTrace();
                // Fallback to mock questions if API fails
                new Handler(Looper.getMainLooper()).post(() -> {
                    setLoading(false);
                    setError("AI generation failed. Using sample questions.");
                    createMockChallenge(topic, difficulty, questionCount, challengeType);
                });
            }
        }).start();
    }

    private List<Question> parseGeneratedQuestions(String content, int expectedCount) {
        List<Question> questions = new ArrayList<>();
        try {
            // This is a simplified parser - in a real app, you'd want more robust parsing
            // The AI should return JSON format, but we'll handle both JSON and text formats

            if (content.trim().startsWith("[")) {
                // JSON array format
                JSONArray questionsArray = new JSONArray(content);
                for (int i = 0; i < Math.min(questionsArray.length(), expectedCount); i++) {
                    JSONObject qJson = questionsArray.getJSONObject(i);
                    Question question = new Question();
                    question.setQuestionText(qJson.getString("questionText"));

                    JSONArray optionsArray = qJson.getJSONArray("options");
                    List<String> options = new ArrayList<>();
                    for (int j = 0; j < optionsArray.length(); j++) {
                        options.add(optionsArray.getString(j));
                    }
                    question.setOptions(options);
                    question.setCorrectAnswerIndex(qJson.getInt("correctAnswerIndex"));
                    question.setExplanation(qJson.optString("explanation", "No explanation provided."));

                    questions.add(question);
                }
            } else {
                // Text format fallback - create mock questions
                questions = createMockQuestions(expectedCount);
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback to mock questions
            questions = createMockQuestions(expectedCount);
        }

        return questions;
    }

    private List<Question> createMockQuestions(int count) {
        List<Question> questions = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Question question = new Question();
            question.setQuestionText("Sample question " + (i + 1) + "?");
            question.setOptions(Arrays.asList("Option A", "Option B", "Option C", "Option D"));
            question.setCorrectAnswerIndex(i % 4); // Rotate through options
            question.setExplanation("This is a sample explanation for question " + (i + 1));
            questions.add(question);
        }
        return questions;
    }

    private void createChallengeWithQuestions(String topic, String difficulty, int questionCount,
                                              String challengeType, List<Question> questions) {
        new Handler(Looper.getMainLooper()).post(() -> {
            setLoading(false);

            Challenge challenge = new Challenge();
            challenge.setId(challengeType + "_ai_" + System.currentTimeMillis());
            String formattedTitle = challengeType.substring(0, 1).toUpperCase() + challengeType.substring(1) +
                    " Challenge: " + topic + " (AI Generated)";
            challenge.setTitle(formattedTitle);
            challenge.setDescription("AI-generated " + difficulty.toLowerCase() + " level challenge about " +
                    topic + " with " + questions.size() + " questions");
            challenge.setType(challengeType);
            challenge.setTopic(topic);
            challenge.setDifficulty(difficulty);
            challenge.setQuestionCount(questions.size());
            challenge.setQuestions(questions);
            challenge.setCreatedAt(new Date());
            challenge.setIsActive(true);

            switch (challengeType) {
                case "solo":
                    soloChallenges.add(0, challenge);
                    break;
                case "group":
                    challenge.setParticipants(Arrays.asList("user1", "user2", "user3"));
                    groupChallenges.add(0, challenge);
                    break;
                case "daily":
                    this.dailyChallenge = challenge;
                    this.userStreak++;
                    break;
            }

            setError("");
            notifyStateChange();
        });
    }

    private void createMockChallenge(String topic, String difficulty, int questionCount, String challengeType) {
        List<Question> mockQuestions = createMockQuestions(questionCount);
        createChallengeWithQuestions(topic, difficulty, questionCount, challengeType, mockQuestions);
    }

    public void submitChallengeAttempt(String challengeId, int score, boolean isDaily) {
        if (isDaily) {
            userStreak++;
            notifyStateChange();
        }
    }

    public void refreshAllData() {
        setLoading(true);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            setLoading(false);
            setError("");
            notifyStateChange();
        }, 1000);
    }

    public void clearError() {
        setError("");
    }

    private void setLoading(boolean loading) {
        this.isLoading = loading;
    }

    private void setError(String error) {
        this.errorMessage = error;
    }

    private void notifyStateChange() {
        if (stateUpdateCallback != null) {
            stateUpdateCallback.onStateUpdate(getCurrentState());
        }
    }

    public ChallengeViewState getCurrentState() {
        ChallengeViewState newState = new ChallengeViewState();
        newState.setSoloChallenges(soloChallenges);
        newState.setGroupChallenges(groupChallenges);
        newState.setDailyChallenge(dailyChallenge);
        newState.setUserStreak(userStreak);
        newState.setLoading(isLoading);
        newState.setError(errorMessage);
        return newState;
    }
}
