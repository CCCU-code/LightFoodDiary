package com.example.lightfooddiary;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TodayFragment extends Fragment {

    private RecyclerView recyclerView;
    private FoodAdapter adapter;
    private List<Food> foodList = new ArrayList<>();
    private TextView tvTotalCalorie, tvEmpty;
    private FoodDao foodDao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_today, container, false);

        foodDao = new FoodDao(getContext());
        initViews(view);
        setupRecyclerView();

        return view;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_view);
        tvTotalCalorie = view.findViewById(R.id.tv_total_calorie);
        tvEmpty = view.findViewById(R.id.tv_empty);
        FloatingActionButton fabAdd = view.findViewById(R.id.fab_add);

        // 点击悬浮按钮弹出添加对话框
        fabAdd.setOnClickListener(v -> showAddDialog());
    }

    private void setupRecyclerView() {
        adapter = new FoodAdapter(foodList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        // 👇 新增：点击“删除”按钮事件，也调用同一个弹窗 👇
        adapter.setOnDeleteClickListener((food, position) -> {
            showDeleteDialog(food, position);
        });
    }

    // 👇 新增：把弹窗逻辑单独抽出来，防止代码重复 👇
    private void showDeleteDialog(Food food, int position) {
        new AlertDialog.Builder(getContext())
                .setTitle("删除记录")
                .setMessage("确定要删除 \"" + food.getName() + "\" 吗？")
                .setPositiveButton("确定", (dialog, which) -> {
                    // 从数据库删除
                    foodDao.deleteFood(food.getId());
                    foodList.remove(position);
                    adapter.notifyDataSetChanged();
                    updateTotalCalorie();
                    // 通知 StatsFragment 数据已变更
                    notifyDataChanged();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // 通知其他 Fragment 数据已变更
    private void notifyDataChanged() {
        Bundle result = new Bundle();
        result.putBoolean("changed", true);
        // 通知 StatsFragment
        getParentFragmentManager().setFragmentResult(StatsFragment.DATA_CHANGED_KEY, result);
        // 通知 MineFragment
        getParentFragmentManager().setFragmentResult(MineFragment.DATA_CHANGED_KEY, result);
    }

    // 加载数据 - 从数据库读取
    private void loadData() {
        foodList.clear();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        List<Food> foodsFromDb = foodDao.getFoodsByDate(today);
        foodList.addAll(foodsFromDb);
        adapter.notifyDataSetChanged();
        updateTotalCalorie();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData(); // 每次回到页面时刷新数据
    }

    // 更新顶部总热量
    private void updateTotalCalorie() {
        int total = 0;
        for (Food f : foodList) {
            total += f.getCalorie();
        }
        tvTotalCalorie.setText(total + " kcal");

        // 控制空状态提示的显示
        if (foodList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    // 弹出添加食物的对话框 (对应第十讲 对话框的使用)
    private void showAddDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_food, null);
        EditText etName = dialogView.findViewById(R.id.et_food_name);
        EditText etCalorie = dialogView.findViewById(R.id.et_food_calorie);
        Spinner spMeal = dialogView.findViewById(R.id.sp_meal);

        new AlertDialog.Builder(getContext())
                .setTitle("添加食物记录")
                .setView(dialogView)
                .setPositiveButton("保存", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String calStr = etCalorie.getText().toString().trim();
                    String meal = spMeal.getSelectedItem().toString();

                    if (name.isEmpty() || calStr.isEmpty()) {
                        Toast.makeText(getContext(), "请填写完整", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int calorie = Integer.parseInt(calStr);
                    String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                    Food newFood = new Food(0, name, calorie, meal, today);

                    // 插入数据库
                    foodDao.insertFood(newFood);
                    // 重新加载数据
                    loadData();
                    recyclerView.scrollToPosition(foodList.size() - 1); // 自动滚动到底部
                    // 通知其他页面数据已变更
                    notifyDataChanged();
                })
                .setNegativeButton("取消", null)
                .show();
    }
}