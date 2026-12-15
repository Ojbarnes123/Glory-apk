package com.glory.rpg;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "glory_prefs_v1";

    private int hp = 100;
    private int glory = 0;
    private int coin = 10;
    private String rank = "Nameless";
    private String currentScene = "prologue";
    private StringBuilder logBuilder = new StringBuilder();

    private TextView hpText, gloryText, coinText, rankText, storyText;
    private ScrollView storyScroll;
    private LinearLayout choicesContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        hpText = findViewById(R.id.hpText);
        gloryText = findViewById(R.id.gloryText);
        coinText = findViewById(R.id.coinText);
        rankText = findViewById(R.id.rankText);
        storyText = findViewById(R.id.storyText);
        storyScroll = findViewById(R.id.storyScroll);
        choicesContainer = findViewById(R.id.choicesContainer);
        Button resetButton = findViewById(R.id.resetButton);

        loadState();
        renderScene(currentScene, null, false);

        resetButton.setOnClickListener(v -> {
            hp = 100;
            glory = 0;
            coin = 10;
            rank = "Nameless";
            currentScene = "prologue";
            logBuilder = new StringBuilder();
            saveState();
            renderScene("prologue", null, true);
        });
    }

    private void loadState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        hp = prefs.getInt("hp", 100);
        glory = prefs.getInt("glory", 0);
        coin = prefs.getInt("coin", 10);
        rank = prefs.getString("rank", "Nameless");
        currentScene = prefs.getString("scene", "prologue");
        String savedLog = prefs.getString("log", "");
        if (!savedLog.isEmpty()) {
            logBuilder = new StringBuilder(savedLog);
        }
    }

    private void saveState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit()
            .putInt("hp", hp)
            .putInt("glory", glory)
            .putInt("coin", coin)
            .putString("rank", rank)
            .putString("scene", currentScene)
            .putString("log", logBuilder.toString())
            .apply();
    }

    private void updateHud() {
        hpText.setText("HP: " + hp);
        gloryText.setText("Glory: " + glory);
        coinText.setText("Coin: " + coin);
        rankText.setText(rank);
    }

    private void appendNarrative(String text) {
        if (logBuilder.length() > 0) {
            logBuilder.append("\n\n");
        }
        logBuilder.append(text);
        storyText.setText(logBuilder.toString());
        storyScroll.post(() -> storyScroll.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private void addChoiceButton(String label, Runnable action) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setAllCaps(false);
        btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF1C222E));
        btn.setTextColor(0xFFE6E8EE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 12);
        btn.setLayoutParams(params);
        btn.setOnClickListener(v -> action.run());
        choicesContainer.addView(btn);
    }

    private void renderScene(String sceneKey, String chosenAction, boolean forceAppend) {
        currentScene = sceneKey;
        choicesContainer.removeAllViews();

        if (chosenAction != null) {
            appendNarrative("> " + chosenAction);
        }

        if ("writ".equals(sceneKey)) {
            if (chosenAction != null || forceAppend) {
                appendNarrative("The parchment bears an iron crown seal. Five hundred sovereigns are promised to whoever clears the Watchtower of Vane, though the bottom edge is stained dark.");
            }
            addChoiceButton("Sign your name to the writ (+2 Glory)", () -> {
                glory += 2;
                rank = "Aspirant";
                saveState();
                updateHud();
                renderScene("prologue", "Sign your name to the writ", true);
            });
            addChoiceButton("Step back into the tavern", () -> {
                saveState();
                renderScene("prologue", "Step back into the tavern", true);
            });
        } else if ("tavern".equals(sceneKey)) {
            if (chosenAction != null || forceAppend) {
                appendNarrative("The barkeep slides a heavy mug across the counter. 'Half the sellswords who took that writ never crossed the Black Ford,' he mutters.");
            }
            addChoiceButton("Inspect the blood-sealed writ (+1 Glory)", () -> {
                glory += 1;
                saveState();
                updateHud();
                renderScene("writ", "Inspect the blood-sealed writ", true);
            });
            addChoiceButton("Step out to the courtyard", () -> {
                saveState();
                renderScene("courtyard", "Step out to the courtyard", true);
            });
        } else if ("courtyard".equals(sceneKey)) {
            if (chosenAction != null || forceAppend) {
                appendNarrative("Rain mists the cobblestones outside. Your blade clears its scabbard with a sharp ring. The Forge awaits your next command for Glory.");
            }
            addChoiceButton("Return inside the Crossed Swords", () -> {
                saveState();
                renderScene("prologue", "Return inside the Crossed Swords", true);
            });
        } else {
            currentScene = "prologue";
            if (logBuilder.length() == 0 || forceAppend) {
                appendNarrative("Cold rain hammers the slate roof of the Crossed Swords tavern. A scarred recruiter pins a blood-sealed writ onto the oak pillar—a call for sellswords bound for the Ashlands.");
            }
            addChoiceButton("Inspect the blood-sealed writ (+1 Glory)", () -> {
                glory += 1;
                saveState();
                updateHud();
                renderScene("writ", "Inspect the blood-sealed writ", true);
            });
            addChoiceButton("Buy dark ale and listen (-2 Coin)", () -> {
                coin = Math.max(0, coin - 2);
                saveState();
                updateHud();
                renderScene("tavern", "Buy dark ale and listen", true);
            });
            addChoiceButton("Step outside to test your steel", () -> {
                saveState();
                renderScene("courtyard", "Step outside to test your steel", true);
            });
        }

        updateHud();
        saveState();
    }
}
