package com.example.lightfooddiary; // 记得改成你的包名

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.lightfooddiary.StatsFragment;
import com.example.lightfooddiary.TodayFragment;

public class MainActivity extends AppCompatActivity {

    private TextView tvTabToday, tvTabStats, tvTabMine;
    private Fragment todayFragment, statsFragment, mineFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. 找到底部的三个按钮
        tvTabToday = findViewById(R.id.tv_tab_today);
        tvTabStats = findViewById(R.id.tv_tab_stats);
        tvTabMine = findViewById(R.id.tv_tab_mine);

        // 2. 初始化页面对象
        todayFragment = new TodayFragment();
        statsFragment = new StatsFragment();
        mineFragment = new MineFragment();

        // 3. 默认显示首页
        switchFragment(todayFragment);
        updateTabUI(0); // 0代表今日，更新UI颜色

        // 4. 设置点击事件
        tvTabToday.setOnClickListener(v -> {
            switchFragment(todayFragment);
            updateTabUI(0);
        });

        tvTabStats.setOnClickListener(v -> {
            switchFragment(statsFragment);
            updateTabUI(1);
        });

        tvTabMine.setOnClickListener(v -> {
            switchFragment(mineFragment);
            updateTabUI(2);
        });
    }

    // 核心方法：切换 Fragment
    private void switchFragment(Fragment targetFragment) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();

        // 如果目标页面已经添加过了，直接显示；否则添加到容器里
        if (!targetFragment.isAdded()) {
            ft.add(R.id.fragment_container, targetFragment, targetFragment.getClass().getSimpleName());
        } else {
            ft.show(targetFragment);
        }

        // 隐藏其他已经存在的页面
        if (todayFragment != null && todayFragment != targetFragment && todayFragment.isAdded()) {
            ft.hide(todayFragment);
        }
        if (statsFragment != null && statsFragment != targetFragment && statsFragment.isAdded()) {
            ft.hide(statsFragment);
        }
        if (mineFragment != null && mineFragment != targetFragment && mineFragment.isAdded()) {
            ft.hide(mineFragment);
        }

        ft.commitAllowingStateLoss();
    }

    // 更新底部按钮的颜色（选中的变绿，其他变灰）
    private void updateTabUI(int index) {
        tvTabToday.setTextColor(Color.parseColor("#999999"));
        tvTabStats.setTextColor(Color.parseColor("#999999"));
        tvTabMine.setTextColor(Color.parseColor("#999999"));

        tvTabToday.setTypeface(null, android.graphics.Typeface.NORMAL);
        tvTabStats.setTypeface(null, android.graphics.Typeface.NORMAL);
        tvTabMine.setTypeface(null, android.graphics.Typeface.NORMAL);

        if (index == 0) {
            tvTabToday.setTextColor(Color.parseColor("#f19d39"));
            tvTabToday.setTypeface(null, android.graphics.Typeface.BOLD);
        } else if (index == 1) {
            tvTabStats.setTextColor(Color.parseColor("#f19d39"));
            tvTabStats.setTypeface(null, android.graphics.Typeface.BOLD);
        } else if (index == 2) {
            tvTabMine.setTextColor(Color.parseColor("#f19d39"));
            tvTabMine.setTypeface(null, android.graphics.Typeface.BOLD);
        }
    }
}