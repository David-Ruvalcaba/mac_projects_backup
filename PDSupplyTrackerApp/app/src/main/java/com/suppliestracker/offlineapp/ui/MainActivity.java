package com.suppliestracker.offlineapp.ui;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.navigation.NavigationBarView;
import com.suppliestracker.offlineapp.R;
import com.suppliestracker.offlineapp.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private Fragment listFragment;
    private Fragment addFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.bottomNavigation.setOnItemSelectedListener(onBottomNavigationItemSelected);

        if (savedInstanceState == null) {
            binding.bottomNavigation.setSelectedItemId(R.id.menu_list);
        }
    }

    private final NavigationBarView.OnItemSelectedListener onBottomNavigationItemSelected = new NavigationBarView.OnItemSelectedListener() {
        @Override
        public boolean onNavigationItemSelected(@NonNull android.view.MenuItem item) {
            if (item.getItemId() == R.id.menu_list) {
                binding.toolbar.setTitle(R.string.title_supply_list);
                showListFragment();
                return true;
            } else if (item.getItemId() == R.id.menu_add) {
                binding.toolbar.setTitle(R.string.title_add_supply);
                showAddFragment();
                return true;
            }
            return false;
        }
    };

    private void showListFragment() {
        if (listFragment == null) {
            listFragment = new SupplyListFragment();
        }
        getSupportFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainerView, listFragment)
                .commit();
    }

    private void showAddFragment() {
        if (addFragment == null) {
            addFragment = new AddSupplyFragment();
        }
        getSupportFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainerView, addFragment)
                .commit();
    }

    public void navigateToList() {
        binding.bottomNavigation.setSelectedItemId(R.id.menu_list);
    }
}
