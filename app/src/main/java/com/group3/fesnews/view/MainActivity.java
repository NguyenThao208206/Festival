package com.group3.fesnews.view;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.group3.fesnews.R;
import com.group3.fesnews.controller.AccountService;
import com.group3.fesnews.controller.SessionManager;
import com.group3.fesnews.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        new AccountService(this).restoreSession();
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(true);
        controller.setAppearanceLightNavigationBars(true);

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        if (savedInstanceState == null) {
            switchFragment("HOME", HomeFragment::new);
        }

        binding.bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.home) {
                switchFragment("HOME", HomeFragment::new);
                return true;
            } else if (id == R.id.search) {
                switchFragment("SEARCH", SearchFragment::new);
                return true;
            } else if (id == R.id.event) {
                switchFragment("EVENT", EventFragment::new);
                return true;
            } else if (id == R.id.profile) {
                switchFragment("PROFILE", ProfileFragment::new);
                return true;
            } else if (id == R.id.admin) {
                switchFragment("ADMIN", AdminFragment::new);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean isAdmin = SessionManager.getInstance().isAdmin();
        binding.bottomNavigationView.getMenu().findItem(R.id.admin).setVisible(isAdmin);
    }

    public void switchToTab(int menuItemId) {
        binding.bottomNavigationView.setSelectedItemId(menuItemId);
    }

    private interface FragmentSupplier {
        Fragment create();
    }

    private void switchFragment(String tag, FragmentSupplier supplier) {
        FragmentTransaction tx = getSupportFragmentManager().beginTransaction();
        if (activeFragment != null) {
            tx.hide(activeFragment);
        }
        Fragment target = getSupportFragmentManager().findFragmentByTag(tag);
        if (target == null) {
            target = supplier.create();
            tx.add(binding.frameLayout.getId(), target, tag);
        } else {
            tx.show(target);
        }
        activeFragment = target;
        tx.commit();
    }
}