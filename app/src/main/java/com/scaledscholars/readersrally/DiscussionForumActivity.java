package com.scaledscholars.readersrally;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;
import androidx.appcompat.app.AlertDialog;

public class DiscussionForumActivity extends AppCompatActivity {
    private FirebaseFirestore db;
    private List<Post> postList = new ArrayList<>();
    private PostAdapter adapter;
    public static final String EXTRA_GROUP_ID = "groupId";
    private String groupId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_discussion_forum);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        db = FirebaseFirestore.getInstance();
        groupId = getIntent().getStringExtra(EXTRA_GROUP_ID);

        RecyclerView recyclerView = findViewById(R.id.postsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PostAdapter(postList, this::deletePost, this::openPost, this::reportPost);
        recyclerView.setAdapter(adapter);

        Button createPostButton = findViewById(R.id.createPostButton);
        createPostButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, CreatePostActivity.class);
            intent.putExtra(CreatePostActivity.EXTRA_GROUP_ID, groupId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPosts();
    }

    private void loadPosts() {
        db.collection("posts")
            .whereEqualTo("groupId", groupId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                postList.clear();
                for (var doc : querySnapshot) {
                    String status = doc.getString("moderationStatus");

                    //Reported or removed posts disappear
                    if (!Report.isVisible(status))  { continue; }

                    Long createdAt = doc.getLong("createdAt");

                    if (createdAt == null)  { createdAt = 0L; }
                    postList.add(new Post(
                        doc.getId(),
                        doc.getString("groupId"),
                        doc.getString("authorId"),
                        doc.getString("authorName"),
                        doc.getString("title"),
                        doc.getString("book"),
                        doc.getString("content"),
                        Boolean.TRUE.equals(doc.getBoolean("repliesEnabled")),
                        doc.getLong("createdAt") != null ? doc.getLong("createdAt") : 0
                    ));
                    }
                adapter.notifyDataSetChanged();
            })
            .addOnFailureListener(e ->
                Toast.makeText(this, "Failed to load posts", Toast.LENGTH_SHORT).show());
    }

    private void openPost(Post post) {
        Intent intent = new Intent(this, PostDetailActivity.class);
        intent.putExtra(PostDetailActivity.EXTRA_POST_ID, post.id);
        intent.putExtra(PostDetailActivity.EXTRA_BOOK, post.book);
        intent.putExtra(PostDetailActivity.EXTRA_TITLE, post.title);
        intent.putExtra(PostDetailActivity.EXTRA_AUTHOR, post.authorName);
        intent.putExtra(PostDetailActivity.EXTRA_CONTENT, post.content);
        intent.putExtra(PostDetailActivity.EXTRA_REPLIES_ENABLED, post.repliesEnabled);
        startActivity(intent);
    }

    private void deletePost(Post post) {
        db.collection("posts").document(post.id)
            .delete()
            .addOnSuccessListener(unused -> {
                postList.remove(post);
                adapter.notifyDataSetChanged();
                Toast.makeText(this, "Post deleted", Toast.LENGTH_SHORT).show();
            })
            .addOnFailureListener(e ->
                Toast.makeText(this, "Failed to delete post", Toast.LENGTH_SHORT).show());
    }


    private void reportPost(Post post)
    {
        new AlertDialog.Builder(this)
                .setTitle("Report This Post")
                .setMessage("Are you sure you want to report?")
                .setPositiveButton("Report", (dialog, which) ->
                {
                    String newStatus = Report.report(post.moderationStatus);

                    // Save moderation status to Firestore
                    db.collection("posts").document(post.id)
                            .update("moderationStatus", newStatus)
                            .addOnSuccessListener(unused ->
                            {
                                post.moderationStatus = newStatus;

                                postList.remove(post);
                                adapter.notifyDataSetChanged();

                                Toast.makeText(this,
                                        "Post reported successfully.",
                                        Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e ->
                            {
                                Toast.makeText(this,
                                        "Failed to report post: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }


}
