package com.example.lightfooddiary;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentResultListener;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MineFragment extends Fragment {

    public static final String DATA_CHANGED_KEY = "mine_data_changed_key";
    
    private TextView tvTip, tvTargetProgress, tvTargetStatus;
    private SharedPreferences sp;
    private FoodDao foodDao;

    // 👇 改成你刚刚部署的网页地址 👇
    private final String TIPS_URL = "https://cccu-code.github.io/HealthTips/";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mine, container, false);

        tvTip = view.findViewById(R.id.tv_tip);
        tvTargetProgress = view.findViewById(R.id.tv_target_progress);
        tvTargetStatus = view.findViewById(R.id.tv_target_status);
        
        // 目标设置相关按钮
        Button btnSetTarget = view.findViewById(R.id.btn_set_target);
        Button btnAnalyzeAI = view.findViewById(R.id.btn_analyze_ai);

        sp = getContext().getSharedPreferences("LightFoodData", Context.MODE_PRIVATE);
        foodDao = new FoodDao(getContext());

        // 监听数据变更通知
        setupDataChangeObserver();

        btnSetTarget.setOnClickListener(v -> showTargetDialog());

        btnAnalyzeAI.setOnClickListener(v -> {
            // 打开聊天界面，不自动发送消息
            Intent intent = new Intent(getContext(), ChatActivity.class);
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // 在View创建完成后加载数据
        updateTargetProgress();
        fetchTipFromWeb(false);
    }

    private void setupDataChangeObserver() {
        getParentFragmentManager().setFragmentResultListener(DATA_CHANGED_KEY, getViewLifecycleOwner(), new FragmentResultListener() {
            @Override
            public void onFragmentResult(@NonNull String requestKey, @NonNull Bundle result) {
                // 收到数据变更通知，重新加载数据
                updateTargetProgress();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        updateTargetProgress();
        fetchTipFromWeb(false);
    }

    private void fetchTipFromWeb(boolean isManualRefresh) {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String savedDate = sp.getString("tip_date", "");
        String cachedTip = sp.getString("tip_text", "");

        // 生成显示用的日期格式：2026 年 12 月 19 日（无空格）
        String displayDate = new SimpleDateFormat("yyyy 年 MM 月 dd 日", Locale.getDefault()).format(new Date()).replace(" ", "");
        String tipPrefix = displayDate + "健康小tips：\n";

        if (!isManualRefresh && today.equals(savedDate) && !cachedTip.isEmpty()) {
            tvTip.setText(tipPrefix + cachedTip);
            return;
        }

        // 👇 主路径：从网页抓取数据（期末知识点：HTTP网络请求 + HTML解析）
        tvTip.setText("正在获取...");

        new Thread(() -> {
            String selectedTip = null;
            String errorMsg = null;
            
            try {
                selectedTip = fetchTipFromUrl(TIPS_URL, isManualRefresh);
                if (selectedTip == null) {
                    errorMsg = "网页内容为空或解析失败";
                }
            } catch (Exception e) {
                android.util.Log.e("MineFragment", "网页获取失败", e);
                errorMsg = e.getClass().getSimpleName() + ": " + e.getMessage();
            }

            String finalTip = selectedTip;
            String finalError = errorMsg;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (finalTip != null) {
                    // ✅ 网络抓取成功：显示并缓存
                    tvTip.setText(tipPrefix + finalTip);
                    sp.edit().putString("tip_date", today).putString("tip_text", finalTip).apply();
                } else {
                    // ❌ 网络失败：显示错误提示
                    android.util.Log.w("MineFragment", "网络抓取失败，原因: " + finalError);
                    tvTip.setText("⚠️ 请检查网络连接后重试");
                }
            });
        }).start();
    }
    
    // 从指定 URL 抓取健康小贴士
    private String fetchTipFromUrl(String urlString, boolean isManualRefresh) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10)");

        if (conn.getResponseCode() == 200) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder htmlBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                htmlBuilder.append(line).append("\n");
            }
            reader.close();

            String html = htmlBuilder.toString();
            List<String> allTips = parseTipsFromHtml(html);

            if (!allTips.isEmpty()) {
                if (isManualRefresh) {
                    return allTips.get(new Random().nextInt(allTips.size()));
                } else {
                    int dayOfMonth = Integer.parseInt(new SimpleDateFormat("dd", Locale.getDefault()).format(new Date()));
                    return allTips.get(dayOfMonth % allTips.size());
                }
            }
        }
        conn.disconnect();
        return null;
    }

    // 从 HTML 中解析健康小贴士列表
    private List<String> parseTipsFromHtml(String html) {
        List<String> allTips = new ArrayList<>();
        Pattern trPattern = Pattern.compile("<tr>(.*?)</tr>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher trMatcher = trPattern.matcher(html);

        while (trMatcher.find()) {
            String trContent = trMatcher.group(1);
            Pattern tdPattern = Pattern.compile("<td[^>]*>(.*?)</td>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
            Matcher tdMatcher = tdPattern.matcher(trContent);

            int tdCount = 0;
            String tipText = "";
            while (tdMatcher.find()) {
                tdCount++;
                if (tdCount == 2) {
                    tipText = tdMatcher.group(1).replaceAll("<[^>]+>", "").trim();
                    break;
                }
            }

            if (!tipText.isEmpty() && tipText.length() > 5) {
                allTips.add(tipText);
            }
        }
        return allTips;
    }

    private String getTodayDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    private void updateTargetProgress() {
        int target = sp.getInt("target_calorie", -1);
        String targetDate = sp.getString("target_date", "");
        String today = getTodayDate();
        int todayCalories = foodDao.getCaloriesByDate(today);

        // 如果目标设置的日期不是今天，重置为未设置状态
        if (target != -1 && !today.equals(targetDate)) {
            sp.edit().remove("target_calorie").remove("target_date").apply();
            target = -1;
        }

        // 更新目标状态显示
        if (target == -1) {
            // 未设置目标
            tvTargetStatus.setText("今日状态：待设置目标");
            tvTargetStatus.setTextColor(0xFF757575); // 深灰色
            tvTargetProgress.setText("还没设置每日目标，点击按钮开始吧！");
            tvTargetProgress.setTextColor(0xFF4CAF50); // 绿色
            tvTargetProgress.setVisibility(View.VISIBLE); // 显示进度文字
        } else {
            // 已设置目标，根据摄入情况显示状态
            double progress = (double) todayCalories / target * 100;
            
            if (todayCalories == 0) {
                // 还没开始摄入
                tvTargetStatus.setText("今日状态：待开始");
                tvTargetStatus.setTextColor(0xFF1976D2); // 深蓝色
            } else if (todayCalories < target * 0.5) {
                // 摄入不足50%
                tvTargetStatus.setText("今日状态：进行中 (" + String.format("%.0f", progress) + "%)");
                tvTargetStatus.setTextColor(0xFFE65100); // 深橙色
            } else if (todayCalories < target) {
                // 摄入50%-100%
                tvTargetStatus.setText("今日状态：接近目标 (" + String.format("%.0f", progress) + "%)");
                tvTargetStatus.setTextColor(0xFF689F38); // 深绿色
            } else if (todayCalories == target) {
                // 刚好达到目标
                tvTargetStatus.setText("今日状态：已完成目标！");
                tvTargetStatus.setTextColor(0xFF388E3C); // 深绿色（完成）
            } else {
                // 超过目标
                tvTargetStatus.setText("今日状态：超额完成 (" + String.format("%.0f", progress) + "%)");
                tvTargetStatus.setTextColor(0xFFD32F2F); // 深红色
            }
            
            // 显示进度文字（分成两行）
            tvTargetProgress.setText("当前目标：" + target + " kcal\n今日已摄入：" + todayCalories + " kcal");
            tvTargetProgress.setTextColor(0xFF4CAF50); // 绿色
            tvTargetProgress.setVisibility(View.VISIBLE); // 显示进度文字
        }
    }

    // 显示目标设置对话框
    private void showTargetDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_target_setting, null);
        EditText etTarget = dialogView.findViewById(R.id.et_dialog_target);
        
        // 获取当前目标值
        int currentTarget = sp.getInt("target_calorie", -1);
        if (currentTarget != -1) {
            etTarget.setText(String.valueOf(currentTarget));
        } else {
            etTarget.setHint("推荐 1800-2200 kcal");
        }

        new AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setPositiveButton("保存", (dialog, which) -> {
                    String input = etTarget.getText().toString().trim();
                    if (input.isEmpty()) {
                        Toast.makeText(getContext(), "请输入目标值", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    try {
                        int target = Integer.parseInt(input);
                        if (target <= 0 || target > 10000) {
                            Toast.makeText(getContext(), "目标值应在 1-10000 kcal 之间", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        
                        sp.edit().putInt("target_calorie", target).putString("target_date", getTodayDate()).apply();
                        updateTargetProgress();
                        Toast.makeText(getContext(), "目标已更新！", Toast.LENGTH_SHORT).show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(getContext(), "请输入有效的数字", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // 发送数据变更通知给 StatsFragment
    private void notifyDataChanged() {
        Bundle result = new Bundle();
        result.putBoolean("changed", true);
        getParentFragmentManager().setFragmentResult(StatsFragment.DATA_CHANGED_KEY, result);
    }
}