package com.group3.fesnews.controller;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.group3.fesnews.R;
import com.group3.fesnews.model.Festival;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminFestivalAdapter extends RecyclerView.Adapter<AdminFestivalAdapter.ViewHolder> {
    public interface Listener {
        void onEdit(Festival festival);
        void onDelete(Festival festival);
    }

    private final List<Festival> items;
    private final Listener listener;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    public AdminFestivalAdapter(List<Festival> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_festival, parent, false));
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Festival fes = items.get(position);
        h.tvName.setText(fes.getName());
        String province = (fes.getLocation() != null && fes.getLocation().getAddress() != null)
                ? fes.getLocation().getAddress().getProvince() : "Việt Nam";
        h.tvSub.setText("📍 " + province + " · " + sdf.format(new Date(fes.getStartDate()))
                + " - " + sdf.format(new Date(fes.getEndDate())));
        ImageLoader.load(fes.getImageUrl(), h.ivThumb, android.R.drawable.ic_menu_gallery);
        h.btnEdit.setOnClickListener(v -> listener.onEdit(fes));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(fes));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        TextView tvName, tvSub, btnEdit, btnDelete;

        ViewHolder(@NonNull View v) {
            super(v);
            ivThumb = v.findViewById(R.id.iv_admin_fes_thumb);
            tvName = v.findViewById(R.id.tv_admin_fes_name);
            tvSub = v.findViewById(R.id.tv_admin_fes_sub);
            btnEdit = v.findViewById(R.id.btn_admin_edit_fes);
            btnDelete = v.findViewById(R.id.btn_admin_delete_fes);
        }
    }
}
