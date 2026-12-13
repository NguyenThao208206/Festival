package com.group3.fesnews.controller;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.group3.fesnews.R;
import com.group3.fesnews.model.News;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminNewsAdapter extends RecyclerView.Adapter<AdminNewsAdapter.ViewHolder> {
    public interface Listener {
        void onApprove(News news);
        void onReject(News news);
        void onOpen(News news);
    }

    private final List<News> items;
    private final Listener listener;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public AdminNewsAdapter(List<News> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_rss_news, parent, false));
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        News n = items.get(position);
        h.tvTitle.setText(n.getTitle());
        h.tvMeta.setText("Nguồn: " + n.getSourceName() + " · " + sdf.format(new Date(n.getPublishedAt())));
        h.tvTitle.setOnClickListener(v -> listener.onOpen(n));
        h.btnApprove.setOnClickListener(v -> listener.onApprove(n));
        h.btnReject.setOnClickListener(v -> listener.onReject(n));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMeta;
        View btnApprove, btnReject;

        ViewHolder(@NonNull View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tv_rss_title);
            tvMeta = v.findViewById(R.id.tv_rss_meta);
            btnApprove = v.findViewById(R.id.btn_approve_news);
            btnReject = v.findViewById(R.id.btn_reject_news);
        }
    }
}
