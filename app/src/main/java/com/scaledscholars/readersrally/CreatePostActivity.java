package com.scaledscholars.readersrally;

import android.os.Bundle;
import android.text.InputFilter;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import com.google.firebase.firestore.Source;

public class CreatePostActivity extends AppCompatActivity {
    public static final String EXTRA_GROUP_ID = "groupId";
    private static final int CHARACTER_LIMIT = 500;
    private final String CURRENT_USER_ID = CurrentUser.id();

    private FirebaseFirestore db;
    private String groupId;
    private EditText titleEditText;
    private EditText bookEditText;
    private EditText nameEditText;
    private EditText contentEditText;
    private Switch repliesSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_post);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        db = FirebaseFirestore.getInstance();
        groupId = getIntent().getStringExtra(EXTRA_GROUP_ID);

        titleEditText = findViewById(R.id.titleEditText);
        bookEditText = findViewById(R.id.bookEditText);
        nameEditText = findViewById(R.id.nameEditText);
        nameEditText.setVisibility(View.GONE);
        contentEditText = findViewById(R.id.contentEditText);
        repliesSwitch = findViewById(R.id.repliesSwitch);
        contentEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(CHARACTER_LIMIT)});

        Button postButton = findViewById(R.id.postButton);
        postButton.setOnClickListener(v -> createPost());
    }

    private void createPost() {
        String title = titleEditText.getText().toString().trim();
        String book = bookEditText.getText().toString().trim();
        String content = contentEditText.getText().toString().trim();

        if (title.isEmpty() || book.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, "Please fill in every field", Toast.LENGTH_SHORT).show();
            return;
        }

        //Check moderation before posting
        checkBlacklist(title, book, content);

    }

    private void checkBlacklist(String title, String book, String content)
    {
        if (groupId == null
         || groupId.isEmpty())
        {
            Toast.makeText(this, "Could not find group", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("groups").document(groupId).get(Source.SERVER)
                .addOnSuccessListener(groupDoc ->
                {
                    if (!groupDoc.exists())
                    {
                        Toast.makeText(this, "Group not found", Toast.LENGTH_SHORT).show();

                        return;
                    }

                    List<String> blacklist = (List<String>) groupDoc.get("blacklistedPhrases");

                    //Check global and group-specific blacklists
                    if (!ContentModeration.isAllowed(title, blacklist)
                     || !ContentModeration.isAllowed(book, blacklist)
                     || !ContentModeration.isAllowed(content, blacklist))
                    {
                        Toast.makeText(this, "Post contains a blocked word or phrase.", Toast.LENGTH_LONG).show();
                        return;
                    }

                    //Contain adding the post to firebase to here so that no post is initiated without first being checked for blacklisted content
                    uploadPost(title, book, content);
                })

                .addOnFailureListener(e ->
                        Toast.makeText(this, "Unable to verify blocked words list",
                                Toast.LENGTH_SHORT).show());
    }


    private void uploadPost(String title, String book, String content)
    {
        db.collection("users").document(CURRENT_USER_ID).get()
                .addOnSuccessListener(userDoc -> {
                    String name = userDoc.getString("username");

                    Map<String, Object> postData = new HashMap<>();
                    postData.put("groupId", groupId);
                    postData.put("authorId", CURRENT_USER_ID);
                    postData.put("authorName", name != null ? name : "Unknown");
                    postData.put("title", title);
                    postData.put("book", book);
                    postData.put("content", content);
                    postData.put("repliesEnabled", repliesSwitch.isChecked());
                    postData.put("createdAt", System.currentTimeMillis());
                    postData.put("moderationStatus", Report.ACTIVE);

                    db.collection("posts")
                            .add(postData)
                            .addOnSuccessListener(ref -> {
                                Toast.makeText(this, "Post created", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Failed to create post", Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to create post", Toast.LENGTH_SHORT).show());
    }


}
