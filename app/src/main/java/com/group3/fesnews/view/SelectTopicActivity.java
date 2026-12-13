package com.group3.fesnews.view;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.group3.fesnews.R;
import com.group3.fesnews.controller.AccountService;
import com.group3.fesnews.controller.SessionManager;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.model.Account;
import com.group3.fesnews.model.CategoryEnum;

import java.util.ArrayList;
import java.util.List;

// Choose interested topic
public class SelectTopicActivity extends AppCompatActivity {
    private final List<Chip> chips = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Account user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_select_topic);

        ChipGroup group = findViewById(R.id.chip_group_topics);
        Button btnFinish = findViewById(R.id.btn_finish_topics);
        AccountService accountService = new AccountService(this);

        for (CategoryEnum cat : CategoryEnum.values()) {
            Chip chip = new Chip(this);
            chip.setText(cat.getDisplayName());
            chip.setTag(cat);
            chip.setCheckable(true);
            chip.setChecked(user.getInterestedCat().contains(cat));
            group.addView(chip);
            chips.add(chip);
        }

        btnFinish.setOnClickListener(v -> {
            List<CategoryEnum> selected = new ArrayList<>();
            for (Chip c : chips) {
                if (c.isChecked()) selected.add((CategoryEnum) c.getTag());
            }
            if (selected.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn ít nhất 1 chủ đề!", Toast.LENGTH_SHORT).show();
                return;
            }
            accountService.updateInterestedCategories(user, selected, new Callback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Toast.makeText(SelectTopicActivity.this, "Đã lưu chủ đề quan tâm!", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(Exception e) {
                    Toast.makeText(SelectTopicActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
