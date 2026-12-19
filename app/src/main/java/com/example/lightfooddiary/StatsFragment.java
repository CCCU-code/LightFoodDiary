package com.example.lightfooddiary;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentResultListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class StatsFragment extends Fragment {

    public static final String DATA_CHANGED_KEY = "data_changed_key";

    private ListView listView;
    private List<DayStat> statList = new ArrayList<>();
    private FoodDao foodDao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stats, container, false);
        listView = view.findViewById(R.id.list_view_stats);
        Button btnAnalyzeAI = view.findViewById(R.id.btn_analyze_ai);
        foodDao = new FoodDao(getContext());

        // 设置AI分析按钮点击事件
        btnAnalyzeAI.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), ChatActivity.class);
            intent.putExtra("auto_message", "帮我分析近七天的饮食习惯");
            startActivity(intent);
        });

        // 监听数据变更通知
        setupDataChangeObserver();

        return view;
    }

    // 监听数据变更通知
    private void setupDataChangeObserver() {
        getParentFragmentManager().setFragmentResultListener(DATA_CHANGED_KEY, getViewLifecycleOwner(), new FragmentResultListener() {
            @Override
            public void onFragmentResult(@NonNull String requestKey, @NonNull Bundle result) {
                // 收到数据变更通知，重新加载数据
                loadStats();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // 每次切换到统计页时刷新数据（保证刚添加的数据能立刻显示）
        loadStats();
    }

    private void loadStats() {
        statList.clear();

        // 用于生成"yyyy-MM-dd"格式的日期（与数据库一致）
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        // 用于页面显示的"MM月dd日"格式
        SimpleDateFormat displaySdf = new SimpleDateFormat("MM月dd日", Locale.getDefault());

        Calendar calendar = Calendar.getInstance();

        // 循环生成近 7 天的日期，并去数据库里查对应总热量
        for (int i = 0; i < 7; i++) {
            String queryDate = sdf.format(calendar.getTime());
            String displayDate = displaySdf.format(calendar.getTime());

            // 👈 核心：从数据库查询这一天的总热量！
            int calorie = foodDao.getCaloriesByDate(queryDate);

            if (i == 0) {
                displayDate = displayDate + " (今天)";
            }

            statList.add(new DayStat(displayDate, calorie));

            // 日历往前推 1 天
            calendar.add(Calendar.DAY_OF_YEAR, -1);
        }

        listView.setAdapter(new StatsAdapter());
    }

    static class DayStat {
        String date;
        int totalCalorie;
        public DayStat(String date, int totalCalorie) {
            this.date = date;
            this.totalCalorie = totalCalorie;
        }
    }

    class StatsAdapter extends BaseAdapter {
        @Override
        public int getCount() { return statList.size(); }
        @Override
        public Object getItem(int position) { return statList.get(position); }
        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_stats, parent, false);
                holder = new ViewHolder();
                holder.tvDate = convertView.findViewById(R.id.tv_date);
                holder.tvTotal = convertView.findViewById(R.id.tv_day_total);
                holder.progressBar = convertView.findViewById(R.id.progress_bar);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            DayStat stat = statList.get(position);
            holder.tvDate.setText(stat.date);
            holder.tvTotal.setText(stat.totalCalorie + " kcal");

            // 设置进度条
            holder.progressBar.setProgress(stat.totalCalorie);

            // 超标变红，正常变绿
            if (stat.totalCalorie > 2000) {
                holder.tvTotal.setTextColor(Color.RED);
                holder.progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.RED));
            } else {
                holder.tvTotal.setTextColor(Color.parseColor("#4CAF50")); // 绿色
                holder.progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            }

            return convertView;
        }

        class ViewHolder {
            TextView tvDate, tvTotal;
            ProgressBar progressBar;
        }
    }
}