package com.group3.fesnews.controller;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.group3.fesnews.R;
import com.group3.fesnews.model.Account;
import com.group3.fesnews.model.Festival;

import java.util.List;

public class FeaturedFestivalAdapter extends RecyclerView.Adapter<FeaturedFestivalAdapter.ViewHolder> {
    public interface OnFestivalClickListener {
        void onFestivalClick(Festival festival);
    }

    private final List<Festival> items;
    private final BookmarkService bookmarkService;
    private final OnFestivalClickListener listener;

    public FeaturedFestivalAdapter(List<Festival> items, BookmarkService bookmarkService, OnFestivalClickListener listener) {
        this.items = items;
        this.bookmarkService = bookmarkService;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_festival_featured, parent, false);
        return new ViewHolder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Context ctx = holder.itemView.getContext();
        Festival fes = items.get(position);
        Account user = SessionManager.getInstance().getCurrentUser();
        String uid = user != null ? user.getUid() : "guest";

        holder.tvCategory.setText(fes.getCat() != null ? fes.getCat().getDisplayName() : "Lễ hội");
        holder.tvTitle.setText(fes.getName());
        String province = (fes.getLocation() != null && fes.getLocation().getAddress() != null)
                ? fes.getLocation().getAddress().getProvince() : "Việt Nam";
        holder.tvLocation.setText("📍 " + province);
        ImageLoader.load(fes.getImageUrl(), holder.ivThumb, android.R.drawable.ic_menu_gallery);

        updateBookmarkIcon(ctx, holder.btnBookmark, bookmarkService.isBookmarked(uid, fes.getId()));

        holder.btnBookmark.setOnClickListener(v -> {
            boolean nowBookmarked = bookmarkService.toggleBookmark(ctx, uid, fes.getId());
            updateBookmarkIcon(ctx, holder.btnBookmark, nowBookmarked);
        });

        holder.itemView.setOnClickListener(v -> listener.onFestivalClick(fes));
    }

    private void updateBookmarkIcon(Context ctx, ImageButton btn, boolean bookmarked) {
        btn.setImageResource(bookmarked ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
        btn.setColorFilter(ContextCompat.getColor(ctx, bookmarked ? R.color.purple_primary : R.color.text_secondary));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        TextView tvCategory, tvTitle, tvLocation;
        ImageButton btnBookmark;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumb = itemView.findViewById(R.id.iv_feat_thumb);
            tvCategory = itemView.findViewById(R.id.tv_feat_category);
            tvTitle = itemView.findViewById(R.id.tv_feat_title);
            tvLocation = itemView.findViewById(R.id.tv_feat_location);
            btnBookmark = itemView.findViewById(R.id.btn_feat_bookmark);
        }
    }
}
