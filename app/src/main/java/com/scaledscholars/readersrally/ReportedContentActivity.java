
package com.scaledscholars.readersrally;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ReportedContentActivity extends AppCompatActivity
{
    private String groupId;
    private FirebaseFirestore db;
    private List<String> adminIds = new ArrayList<>();
    private List<ReportedContent> reportedContentList = new ArrayList<>();
    private ReportedContentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reported_content);

        db = FirebaseFirestore.getInstance();

        groupId = getIntent().getStringExtra("groupId");

        if (groupId == null
         || groupId.isEmpty())
        {
            Toast.makeText(this, "Unable not access this group", Toast.LENGTH_SHORT).show();
            finish();

            return;
        }

        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        RecyclerView recyclerView = findViewById(R.id.reportedContentRecyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ReportedContentAdapter(reportedContentList, this::reactivateContent, this::removeContent);

        recyclerView.setAdapter(adapter);

        checkAdmin();
    }

    private void checkAdmin()
    {
        db.collection("groups").document(groupId)
                .get()
                .addOnSuccessListener(document ->
                {
                    String createdBy = document.getString("createdBy");

                    adminIds.clear();

                    if (createdBy != null
                     && !createdBy.isEmpty())  { adminIds.add(createdBy); }

                    if (!Report.canModerate(CurrentUser.id(), adminIds))
                    {
                        Toast.makeText(this, "You must be an admin for this group to check this page.", Toast.LENGTH_SHORT).show();
                        finish();

                        return;
                    }

                    loadReportedContent();
                })
                .addOnFailureListener(e ->
                {
                    Toast.makeText(this,
                            "Unable to check if user is an admin for this group",
                            Toast.LENGTH_SHORT).show();

                    finish();
                });
    }

    private void loadReportedContent()
    {
        reportedContentList.clear();
        adapter.notifyDataSetChanged();

        db.collection("posts")
                .whereEqualTo("groupId", groupId)
                .get()
                .addOnSuccessListener(querySnapshot ->
                {
                    for (var doc : querySnapshot)
                    {
                        String status = doc.getString("moderationStatus");

                        if (Report.isReported(status))
                        {
                            reportedContentList.add(new ReportedContent(doc.getId(), "post", doc.getString("authorId"), doc.getString("authorName"), doc.getString("title"), doc.getString("content"), status));
                        }

                        //Check replies for each post
                        loadReportedReplies(doc.getId(), doc.getString("title"));
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                {
                    Toast.makeText(this,
                            "Unable to load reported posts",
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void loadReportedReplies(String postId, String postTitle)
    {
        db.collection("replies")
                .whereEqualTo("postId", postId)
                .get()
                .addOnSuccessListener(querySnapshot ->
                {
                    for (var doc : querySnapshot)
                    {
                        String status = doc.getString("moderationStatus");

                        if (Report.isReported(status))
                        {
                            reportedContentList.add(new ReportedContent(
                                    doc.getId(),
                                    "reply",
                                    doc.getString("authorId"),
                                    doc.getString("authorName"),
                                    "Reply to: " + postTitle,
                                    doc.getString("content"),
                                    status
                            ));
                        }
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                {
                    Toast.makeText(this,
                            "Unable to load reported replies.",
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void reactivateContent(ReportedContent content)
    {
        new AlertDialog.Builder(this)
                .setTitle("Reactivate Content")
                .setMessage("Are you sure you want to reactivate this content? Content will become visible on the discussion forum for this group.")
                .setPositiveButton("Reactivate", (dialog, which) ->
                {
                    String newStatus = Report.reactivate(content.moderationStatus, CurrentUser.id(), adminIds);

                    if (Report.ACTIVE.equals(newStatus))    { updateModerationStatus(content, newStatus); }
                })

                .setNegativeButton("Cancel", null)
                .show();
    }

    private void removeContent(ReportedContent content)
    {
        new AlertDialog.Builder(this)
                .setTitle("Remove Content")
                .setMessage("Are you sure you want to remove this content? This message will no longer be reactivatable.")
                .setPositiveButton("Remove", (dialog, which) ->
                {
                    String newStatus = Report.remove(content.moderationStatus, CurrentUser.id(), adminIds);

                    if (Report.REMOVED.equals(newStatus))   { updateModerationStatus(content, newStatus); }
                })

                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateModerationStatus(
            ReportedContent content, String newStatus)
    {
        String collectionName;

        if ("post".equals(content.type))    { collectionName = "posts"; }
        else    { collectionName = "replies"; }

        db.collection(collectionName).document(content.id)
                .update("moderationStatus", newStatus)
                .addOnSuccessListener(unused ->
                {
                    content.moderationStatus = newStatus;

                    reportedContentList.remove(content);
                    adapter.notifyDataSetChanged();

                    if (Report.ACTIVE.equals(newStatus))
                    {
                        Toast.makeText(this, "Content reactivated successfully.", Toast.LENGTH_SHORT).show();
                    }
                    else
                    {
                        Toast.makeText(this, "Content removed successfully.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                {
                    Toast.makeText(this, "Unable to remove or reactivatw content: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
