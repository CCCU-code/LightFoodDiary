package com.example.lightfooddiary; // 替换包名
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
public class StatsFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 先随便搞个简单的文字居中页面
        android.widget.TextView tv = new android.widget.TextView(getContext());
        tv.setText("统计页开发中...");
        tv.setTextSize(24);
        tv.setGravity(android.view.Gravity.CENTER);
        return tv;
    }
}