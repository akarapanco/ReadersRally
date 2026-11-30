package com.scaledscholars.readersrally;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ReplyAdapter extends RecyclerView.Adapter<ReplyAdapter.ReplyViewHolder> {
    private final String CURRENT_USER_ID = CurrentUser.id();
    private List<Reply> replies;
    private OnDeleteListener listener;
    private OnEditListener editListener;
    private OnReplyListener replyListener;
    private OnReportListener reportListener;

    public interface OnDeleteListener {
        void onDelete(Reply reply);
    }

    public interface OnEditListener {
        void onEdit(Reply reply);
    }

    public interface OnReplyListener
    {
        void onReply(Reply reply, String text);
    }

    public interface OnReportListener
    {
        void onReport(Reply reply);
    }

    public ReplyAdapter(List<Reply> replies,
                        OnDeleteListener listener,
                        OnEditListener editListener,
                        OnReplyListener replyListener,
                        OnReportListener reportListener)
    {
        this.replies = replies;
        this.listener = listener;
        this.editListener = editListener;
        this.replyListener = replyListener;
        this.reportListener = reportListener;
    }

    @NonNull
    @Override
    public ReplyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reply, parent, false);
        return new ReplyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReplyViewHolder holder, int position) {
        Reply reply = replies.get(position);
        String who = reply.authorName != null ? reply.authorName : "Someone";
        String target = reply.parentAuthorName != null ? " (to " + reply.parentAuthorName + ")" : "";
        holder.replyContentText.setText(who + target + ": " + reply.content);

        float density = holder.itemView.getResources().getDisplayMetrics().density;
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) holder.itemView.getLayoutParams();
        params.setMarginStart((int) ((6 + Math.min(reply.depth, 3) * 24) * density));
        holder.itemView.setLayoutParams(params);

        holder.inlineReplyBox.setVisibility(View.GONE);
        holder.inlineReplyInput.setText("");
        if (replyListener != null) {
            holder.replyToReplyButton.setVisibility(View.VISIBLE);
            holder.replyToReplyButton.setOnClickListener(v -> {
                boolean open = holder.inlineReplyBox.getVisibility() == View.VISIBLE;
                holder.inlineReplyBox.setVisibility(open ? View.GONE : View.VISIBLE);
                if (!open) {
                    holder.inlineReplyInput.requestFocus();
                }
            });
            holder.inlineSendButton.setOnClickListener(v ->
                replyListener.onReply(reply, holder.inlineReplyInput.getText().toString()));
        } else {
            holder.replyToReplyButton.setVisibility(View.GONE);
        }

        if (CURRENT_USER_ID.equals(reply.authorId)) {
            holder.deleteReplyButton.setVisibility(View.VISIBLE);
            holder.editReplyButton.setVisibility(View.VISIBLE);
            holder.editReplyButton.setOnClickListener(v -> editListener.onEdit(reply));
            holder.reportReplyButton.setVisibility(View.GONE);
            holder.deleteReplyButton.setOnClickListener(v -> listener.onDelete(reply));
        } else {
            holder.deleteReplyButton.setVisibility(View.GONE);
            holder.editReplyButton.setVisibility(View.GONE);
            holder.reportReplyButton.setVisibility(View.VISIBLE);
            holder.reportReplyButton.setOnClickListener(v -> reportListener.onReport(reply));
        }
    }

    @Override
    public int getItemCount() {
        return replies.size();
    }

    static class ReplyViewHolder extends RecyclerView.ViewHolder {
        TextView replyContentText;
        Button deleteReplyButton, editReplyButton, replyToReplyButton, inlineSendButton, reportReplyButton;
        View inlineReplyBox;
        EditText inlineReplyInput;
        ReplyViewHolder(View itemView) {
            super(itemView);
            replyContentText = itemView.findViewById(R.id.replyContentText);
            deleteReplyButton = itemView.findViewById(R.id.deleteReplyButton);
            editReplyButton = itemView.findViewById(R.id.editReplyButton);
            replyToReplyButton = itemView.findViewById(R.id.replyToReplyButton);
            inlineReplyBox = itemView.findViewById(R.id.inlineReplyBox);
            inlineReplyInput = itemView.findViewById(R.id.inlineReplyInput);
            inlineSendButton = itemView.findViewById(R.id.inlineSendButton);
            reportReplyButton = itemView.findViewById(R.id.reportReplyButton);
        }
    }
}
