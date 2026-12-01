package com.scaledscholars.readersrally;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Source;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PostDetailActivity extends AppCompatActivity {
    public static final String EXTRA_POST_ID = "postId";
    public static final String EXTRA_BOOK = "book";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_AUTHOR = "authorName";
    public static final String EXTRA_CONTENT = "content";
    public static final String EXTRA_REPLIES_ENABLED = "repliesEnabled";
    private final String CURRENT_USER_ID = CurrentUser.id();

    private FirebaseFirestore db;
    private String postId;
    private List<Reply> replyList = new ArrayList<>();
    private ReplyAdapter adapter;
    private EditText replyEditText;
    private String postAuthor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_detail);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        db = FirebaseFirestore.getInstance();

        postId = getIntent().getStringExtra(EXTRA_POST_ID);
        boolean repliesEnabled = getIntent().getBooleanExtra(EXTRA_REPLIES_ENABLED, false);

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        String book = getIntent().getStringExtra(EXTRA_BOOK);
        String author = getIntent().getStringExtra(EXTRA_AUTHOR);
        postAuthor = author;
        ((TextView) findViewById(R.id.titleText)).setText(title != null && !title.isEmpty() ? title : book);
        ((TextView) findViewById(R.id.bookText)).setText(book == null ? "" : "Reading: " + book);
        ((TextView) findViewById(R.id.authorText)).setText(author == null || author.isEmpty() ? "" : "Posted by " + author);
        ((TextView) findViewById(R.id.contentText)).setText(getIntent().getStringExtra(EXTRA_CONTENT));

        RecyclerView recyclerView = findViewById(R.id.repliesRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        ReplyAdapter.OnReplyListener replyListener = repliesEnabled ? this::replyTo : null;

        adapter = new ReplyAdapter(
                replyList,
                this::deleteReply,
                this::editReply,
                replyListener,
                this::reportReply
        );
        recyclerView.setAdapter(adapter);

        replyEditText = findViewById(R.id.replyEditText);
        Button sendReplyButton = findViewById(R.id.sendReplyButton);

        if (repliesEnabled) {
            sendReplyButton.setOnClickListener(v -> addReply());
        } else {
            findViewById(R.id.replyBar).setVisibility(View.GONE);
            findViewById(R.id.repliesOffText).setVisibility(View.VISIBLE);
        }

        loadReplies();
    }

    private void loadReplies() {
        db.collection("replies")
            .whereEqualTo("postId", postId)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                replyList.clear();
                for (var doc : querySnapshot) {
                    String status = doc.getString("moderationStatus");

                    // Do not display reported or removed replies
                    if (!Report.isVisible(status))  { continue; }

                    Long createdAt = doc.getLong("createdAt");

                    if (createdAt == null)  { createdAt = 0L; }

                    Reply r = new Reply(
                        doc.getId(),
                        doc.getString("postId"),
                        doc.getString("authorId"),
                        doc.getString("content"),
                        doc.getLong("createdAt") != null ? doc.getLong("createdAt") : 0
                    );
                    r.authorName = doc.getString("authorName");
                    r.parentReplyId = doc.getString("parentReplyId");
                    r.parentAuthorName = doc.getString("parentAuthorName");

                    if (status == null)  { r.moderationStatus = Report.ACTIVE; }
                    else   { r.moderationStatus = status; }

                    replyList.add(r);
                }
                Collections.sort(replyList, (a, b) -> Long.compare(a.createdAt, b.createdAt));
                List<Reply> ordered = new ArrayList<>();
                Set<String> ids = new HashSet<>();
                for (Reply r : replyList) {
                    ids.add(r.id);
                }
                for (Reply r : replyList) {
                    if (r.parentReplyId == null || !ids.contains(r.parentReplyId)) {
                        addThread(r, 0, ordered);
                    }
                }
                replyList.clear();
                replyList.addAll(ordered);
                adapter.notifyDataSetChanged();
            })
            .addOnFailureListener(e ->
                Toast.makeText(this, "Failed to load replies", Toast.LENGTH_SHORT).show());
    }

    private void addThread(Reply reply, int depth, List<Reply> out) {
        reply.depth = depth;
        out.add(reply);
        for (Reply child : replyList) {
            if (reply.id.equals(child.parentReplyId)) {
                addThread(child, depth + 1, out);
            }
        }
    }

    private void addReply() {
        saveReply(replyEditText.getText().toString().trim(), null);
    }

    private void replyTo(Reply parent, String text) {
        saveReply(text.trim(), parent);
    }

    private void saveReply(String content, Reply parent) {
        if (content.isEmpty()) {
            Toast.makeText(this, "Write something first", Toast.LENGTH_SHORT).show();
            return;
        }

        checkBlacklist(content, parent, null);
    }

    private void editReply(Reply reply) {
        EditText input = new EditText(this);
        input.setText(reply.content);
        new AlertDialog.Builder(this, R.style.FilterDialogTheme)
            .setTitle("Edit reply")
            .setView(input)
            .setPositiveButton("Save", (d, w) -> {
                String newText = input.getText().toString().trim();
                if (newText.isEmpty()) {
                    Toast.makeText(this, "Reply can't be empty", Toast.LENGTH_SHORT).show();
                    return;
                }
                //Check blacklist before saving edited reply
                checkBlacklist(newText, null, reply);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void deleteReply(Reply reply) {
        db.collection("replies").document(reply.id)
            .delete()
            .addOnSuccessListener(unused -> {
                replyList.remove(reply);
                adapter.notifyDataSetChanged();
                Toast.makeText(this, "Reply deleted", Toast.LENGTH_SHORT).show();
            })
            .addOnFailureListener(e ->
                Toast.makeText(this, "Failed to delete reply", Toast.LENGTH_SHORT).show());
    }

    private void checkBlacklist(String content, Reply parent, Reply editedReply)
    {
        db.collection("posts").document(postId).get(Source.SERVER)
                .addOnSuccessListener(postDoc ->
                {
                    String groupId = postDoc.getString("groupId");

                    if (groupId == null
                     || groupId.isEmpty())
                    {
                        Toast.makeText(this, "Group not found", Toast.LENGTH_SHORT).show();

                        return;
                    }

                    if (!postDoc.exists())
                    {
                        Toast.makeText(this, "Group not found", Toast.LENGTH_SHORT).show();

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

                                List<String> blacklist =
                                        (List<String>) groupDoc.get("blacklistedPhrases");

                                //Check global and group-specific blacklists
                                if (!ContentModeration.isAllowed(content, blacklist))
                                {
                                    Toast.makeText(this, "This reply contains a blocked word or phrase.",
                                            Toast.LENGTH_LONG).show();
                                    return;
                                }

                                //Process adding a reply and editing a reply
                                if (editedReply == null)    { uploadReply(content, parent); }
                                else    { updateReply(editedReply, content); }
                            })
                            .addOnFailureListener(e -> Toast.makeText(this, "Unable to verify blocked words list", Toast.LENGTH_SHORT).show());

                })
                        .addOnFailureListener(e -> Toast.makeText(this, "Failed to retrieve post", Toast.LENGTH_SHORT).show());
    }


    private void uploadReply(String content, Reply parent)
    {
        db.collection("users").document(CURRENT_USER_ID).get()
                .addOnSuccessListener(userDoc -> {
                    String name = userDoc.getString("username");
                    Map<String, Object> replyData = new HashMap<>();
                    replyData.put("postId", postId);
                    replyData.put("authorId", CURRENT_USER_ID);
                    replyData.put("authorName", name != null ? name : "Unknown");
                    replyData.put("content", content);
                    replyData.put("createdAt", System.currentTimeMillis());
                    if (parent != null) {
                        replyData.put("parentReplyId", parent.id);
                        replyData.put("parentAuthorName", parent.authorName != null ? parent.authorName : "Someone");
                    } else if (postAuthor != null && !postAuthor.isEmpty()) {
                        replyData.put("parentAuthorName", postAuthor);
                    }

                    replyData.put("moderationStatus", Report.ACTIVE);

                    db.collection("replies")
                            .add(replyData)
                            .addOnSuccessListener(ref -> {
                                if (parent == null) {
                                    replyEditText.setText("");
                                }
                                loadReplies();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Failed to add reply", Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to add reply", Toast.LENGTH_SHORT).show());
    }

    private void updateReply(Reply reply, String newText)
    {
        db.collection("replies").document(reply.id)
                .update("content", newText)
                .addOnSuccessListener(unused ->
                {
                    reply.content = newText;
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Reply contents updated successfully.", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to update reply contents", Toast.LENGTH_SHORT).show());
    }

    private void reportReply(Reply reply)
    {
        new AlertDialog.Builder(this)
                .setTitle("Report this Reply")
                .setMessage("Are you sure you want to report the reply?")
                .setPositiveButton("Report", (dialog, which) ->
                {
                    String newStatus = Report.report(reply.moderationStatus);

                    //Save moderation status to Firestore
                    db.collection("replies").document(reply.id)
                            .update("moderationStatus", newStatus)
                            .addOnSuccessListener(unused ->
                            {
                                reply.moderationStatus = newStatus;

                                replyList.remove(reply);
                                adapter.notifyDataSetChanged();

                                Toast.makeText(this,
                                        "Reply reported successfully.",
                                        Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e ->
                            {
                                Toast.makeText(this,
                                        "Failed to report reply: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

}
