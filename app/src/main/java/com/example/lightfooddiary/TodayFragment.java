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

import com.example.lightfooddiary.Food;
import com.example.lightfooddiary.FoodAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class TodayFragment extends Fragment {

    private RecyclerView recyclerView;
    private FoodAdapter adapter;
    private List<Food> foodList = new ArrayList<>();
    private TextView tvTotalCalorie, tvEmpty;
    private int currentId = 1; // 用于假数据自增

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_today, container, false);

        initViews(view);
        setupRecyclerView();
        loadData(); // 加载数据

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
                    // TODO: 以后在这里加上数据库删除代码 db.deleteFood(food.getId());
                    foodList.remove(position);
                    // 注意：因为位置变了，这里用 notifyDataSetChanged() 最稳妥
                    adapter.notifyDataSetChanged();
                    updateTotalCalorie();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // 加载数据 (目前是假数据，后面替换为从数据库读取)
    private void loadData() {
        // TODO: 以后在这里改成从数据库读取 foodList = db.getAllFoods();
        if (foodList.isEmpty()) {
            // 给点演示数据
            foodList.add(new Food(currentId++, "全麦面包", 150, "早餐"));
            foodList.add(new Food(currentId++, "水煮蛋", 80, "早餐"));
        }
        adapter.notifyDataSetChanged();
        updateTotalCalorie();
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
                    Food newFood = new Food(currentId++, name, calorie, meal);

                    // TODO: 以后在这里调用数据库插入: db.addFood(newFood);
                    foodList.add(newFood);
                    adapter.notifyItemInserted(foodList.size() - 1);
                    recyclerView.scrollToPosition(foodList.size() - 1); // 自动滚动到底部
                    updateTotalCalorie();
                })
                .setNegativeButton("取消", null)
                .show();
    }
}