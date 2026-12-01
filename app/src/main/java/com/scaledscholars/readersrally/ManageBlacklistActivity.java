package com.scaledscholars.readersrally;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.Source;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ManageBlacklistActivity extends AppCompatActivity
{
    private FirebaseFirestore db;
    private String groupId;
    private EditText blacklistInput;
    private Button addBlacklistButton;
    private List<String> groupBlacklist = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private boolean isAdmin = false;
    private boolean isUpdating = false;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_blacklist);

        db = FirebaseFirestore.getInstance();

        groupId = getIntent().getStringExtra("groupId");

        if (groupId == null
         || groupId.isEmpty())
        {
            Toast.makeText(this, "Unable to access this group.", Toast.LENGTH_SHORT).show();
            finish();

            return;
        }

        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        blacklistInput = findViewById(R.id.blacklistInput);

        addBlacklistButton = findViewById(R.id.addBlacklistButton);

        ListView blacklistListView = findViewById(R.id.blacklistListView);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, groupBlacklist);

        blacklistListView.setAdapter(adapter);

        addBlacklistButton.setOnClickListener(v -> addBlacklistedPhrase());

        blacklistListView.setOnItemClickListener((parent, view, position, id) ->
        {
            if (isAdmin
             && !isUpdating)
            {
                String phrase = groupBlacklist.get(position);
                removeBlacklistedPhrase(phrase);
            }
        });

        loadBlacklist();
    }

    private void loadBlacklist()
    {
        isAdmin = false;
        addBlacklistButton.setEnabled(false);

        db.collection("groups").document(groupId)
                .get(Source.SERVER)
                .addOnSuccessListener(document ->
                {
                    String createdBy = document.getString("createdBy");

                    if (!document.exists()
                      || createdBy == null
                      || !createdBy.equals(CurrentUser.id()))
                    {
                        Toast.makeText(this,
                                "Only group administrators can manage the word/phrase blacklist.",
                                Toast.LENGTH_SHORT).show();

                        finish();

                        return;
                    }

                    groupBlacklist.clear();

                    Object storedBlacklist = document.get("blacklistedPhrases");

                    if (storedBlacklist instanceof List<?>)
                    {
                        for (Object phrase : (List<?>) storedBlacklist)
                        {
                            if (phrase instanceof String)   { groupBlacklist.add((String) phrase); }
                        }
                    }

                    adapter.notifyDataSetChanged();

                    isAdmin = true;
                    isUpdating = false;
                    addBlacklistButton.setEnabled(true);
                })

                .addOnFailureListener(e ->
                {
                    isUpdating = false;

                    Toast.makeText(this, "Unable to load group blacklist.", Toast.LENGTH_SHORT).show();
                });
    }

    private void addBlacklistedPhrase()
    {
        if (!isAdmin
          || isUpdating)    { return; }

        String phrase = blacklistInput.getText().toString().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();

        if (phrase.isEmpty())
        {
            Toast.makeText(this, "Please enter a word or phrase to be blocked from posts/replies.", Toast.LENGTH_SHORT).show();

            return;
        }

        for (String existingPhrase : groupBlacklist)
        {
            if (existingPhrase.equalsIgnoreCase(phrase))
            {
                Toast.makeText(this, "This phrase is already blacklisted.", Toast.LENGTH_SHORT).show();

                return;
            }
        }

        isUpdating = true;
        addBlacklistButton.setEnabled(false);

        db.collection("groups").document(groupId)
                .update("blacklistedPhrases", FieldValue.arrayUnion(phrase))
                .addOnSuccessListener(unused ->
                {
                    blacklistInput.setText("");

                    Toast.makeText(this,
                            "Phrase added to blacklist successfully.",
                            Toast.LENGTH_SHORT).show();

                    loadBlacklist();
                })

                .addOnFailureListener(e ->
                {
                    isUpdating = false;
                    addBlacklistButton.setEnabled(isAdmin);

                    Toast.makeText(this,
                            "Unable to add this phrase.",
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void removeBlacklistedPhrase(String phrase)
    {
        if (!isAdmin
         || isUpdating)    { return; }


        new AlertDialog.Builder(this)
                .setTitle("Remove Blacklisted Phrase")
                .setMessage("Remove \"" + phrase + "\" from this group's blacklist?")

                .setPositiveButton("Remove", (dialog, which) ->
                {
                    if (!isAdmin
                     || isUpdating)    { return; }

                    isUpdating = true;
                    addBlacklistButton.setEnabled(false);

                    db.collection("groups").document(groupId)
                            .update("blacklistedPhrases", FieldValue.arrayRemove(phrase))
                            .addOnSuccessListener(unused ->
                            {
                                Toast.makeText(this, "Phrase removed from blacklist successfully.", Toast.LENGTH_SHORT).show();

                                loadBlacklist();
                            })

                            .addOnFailureListener(e ->
                            {
                                isUpdating = false;
                                addBlacklistButton.setEnabled(isAdmin);

                                Toast.makeText(this, "Unable to remove this phrase, please try again", Toast.LENGTH_SHORT).show();
                            });
                })

                .setNegativeButton("Cancel", null)
                .show();
    }
}