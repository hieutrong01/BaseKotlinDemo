package com.example.kotlindemo;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.kotlindemo.components.Uiv3BottomNavigationView;
import com.example.kotlindemo.databinding.ActivityLiquidGlassBinding;
import com.example.kotlindemo.fragment.HomeFragment;
import com.example.kotlindemo.fragment.BarChartFragment;
import com.example.kotlindemo.fragment.SleepChartFragment;

import java.util.ArrayList;
import java.util.List;

public class LiquidGlassActivity extends AppCompatActivity {

    private ActivityLiquidGlassBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLiquidGlassBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupViewPager();
        setupBottomNavigation();
    }

    private void setupViewPager() {
        List<Fragment> fragments = new ArrayList<>();
        fragments.add(new HomeFragment());
        fragments.add(new BarChartFragment());
        fragments.add(new SleepChartFragment());
        fragments.add(new HomeFragment()); // Placeholder cho tab thứ 4

        FragmentStateAdapter adapter = new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                return fragments.get(position);
            }

            @Override
            public int getItemCount() {
                return fragments.size();
            }
        };

        binding.vpHome.setAdapter(adapter);

        // Chiều 1: Khi vuốt ViewPager2 -> Cập nhật vị trí giọt nước ở BottomNav
        binding.vpHome.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                binding.bottomNavContainer.setSelectedTab(position);
            }
        });
    }

    private void setupBottomNavigation() {
        // Chiều 2: Khi thả giọt nước vào tab -> Chuyển trang ViewPager2
        binding.bottomNavContainer.setListener(new Uiv3BottomNavigationView.IListener() {
            @Override
            public void onChangeTab(@NonNull Uiv3BottomNavigationView.BOTTOM_TAB tab) {
                int index = 0;
                switch (tab) {
                    case HOME: index = 0; break;
                    case SERVICES: index = 1; break;
                    case SHOP: index = 2; break;
                    case OFFERS: index = 3; break;
                }
                binding.vpHome.setCurrentItem(index, true);
            }
        });
    }
}
