
package com.scaledscholars.readersrally;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ReportedContentAdapter extends RecyclerView.Adapter<ReportedContentAdapter.ViewHolder>
{
    private List<ReportedContent> reportedContentList;

    public interface OnReactivateListener   { void onReactivate(ReportedContent content); }

    public interface OnRemoveListener   { void onRemove(ReportedContent content); }

    private OnReactivateListener reactivateListener;
    private OnRemoveListener removeListener;

    public ReportedContentAdapter(List<ReportedContent> reportedContentList, OnReactivateListener reactivateListener, OnRemoveListener removeListener)
    {
        this.reportedContentList = reportedContentList;
        this.reactivateListener = reactivateListener;
        this.removeListener = removeListener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder
    {
        TextView reportedType;
        TextView reportedTitle;
        TextView reportedAuthor;
        TextView reportedContent;
        Button reactivateButton;
        Button removeButton;

        public ViewHolder(View itemView)
        {
            super(itemView);

            reportedType = itemView.findViewById(R.id.reportedType);
            reportedTitle = itemView.findViewById(R.id.reportedTitle);
            reportedAuthor = itemView.findViewById(R.id.reportedAuthor);
            reportedContent = itemView.findViewById(R.id.reportedContent);

            reactivateButton = itemView.findViewById(R.id.reactivateButton);
            removeButton = itemView.findViewById(R.id.removeButton);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType)
    {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reported_content, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder, int position)
    {
        ReportedContent content = reportedContentList.get(position);

        if ("post".equals(content.type))    { holder.reportedType.setText("Reported Post"); }
        else    { holder.reportedType.setText("Reported Reply"); }

        holder.reportedTitle.setText(content.title);
        holder.reportedAuthor.setText("Author: " + content.authorName);
        holder.reportedContent.setText(content.content);

        holder.reactivateButton.setOnClickListener(v -> reactivateListener.onReactivate(content));

        holder.removeButton.setOnClickListener(v -> removeListener.onRemove(content));
    }

    @Override
    public int getItemCount()   { return reportedContentList.size(); }
}
