package com.example.lightfooddiary;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView rvChat;
    private EditText etMessage;
    private Button btnSend;
    private ChatAdapter chatAdapter;
    private List<ChatMessage> messageList = new ArrayList<>();
    private FoodDao foodDao;

    // DeepSeek API配置 - 从 BuildConfig 读取（在 local.properties 中配置）
    private static final String DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions";
    private static final String DEEPSEEK_API_KEY = BuildConfig.DEEPSEEK_API_KEY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // 初始化视图
        rvChat = findViewById(R.id.rv_chat);
        etMessage = findViewById(R.id.et_message);
        btnSend = findViewById(R.id.btn_send);
        android.widget.TextView btnBack = findViewById(R.id.btn_back);
        foodDao = new FoodDao(this);

        // 初始化消息列表和适配器
        chatAdapter = new ChatAdapter(messageList);
        rvChat.setLayoutManager(new LinearLayoutManager(this));
        rvChat.setAdapter(chatAdapter);

        // 设置发送按钮点击事件
        btnSend.setOnClickListener(v -> sendMessage());

        // 设置返回按钮点击事件
        btnBack.setOnClickListener(v -> finish());

        // 检查是否需要自动发送消息
        String autoMessage = getIntent().getStringExtra("auto_message");
        if (autoMessage != null && !autoMessage.isEmpty()) {
            // 延迟一下再发送，让用户看到界面
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                etMessage.setText(autoMessage);
                sendMessage();
            }, 500);
        }
    }

    private void sendMessage() {
        String message = etMessage.getText().toString().trim();
        if (message.isEmpty()) {
            Toast.makeText(this, "请输入消息", Toast.LENGTH_SHORT).show();
            return;
        }

        // 添加用户消息
        messageList.add(new ChatMessage(message, true));
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        rvChat.scrollToPosition(messageList.size() - 1);

        // 清空输入框
        etMessage.setText("");

        // 调用AI API
        callDeepSeekAPI(message);
    }

    private void callDeepSeekAPI(String userMessage) {
        // 显示"正在思考..."消息
        messageList.add(new ChatMessage("AI正在思考中...", false));
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        rvChat.scrollToPosition(messageList.size() - 1);

        // 在子线程中调用API
        new Thread(() -> {
            try {
                String response = stripMarkdown(makeDeepSeekAPIRequest(userMessage));
                
                // 回到主线程更新UI
                new Handler(Looper.getMainLooper()).post(() -> {
                    // 移除"正在思考..."消息
                    messageList.remove(messageList.size() - 1);
                    chatAdapter.notifyItemRemoved(messageList.size());
                    
                    // 添加AI回复
                    messageList.add(new ChatMessage(response, false));
                    chatAdapter.notifyItemInserted(messageList.size() - 1);
                    rvChat.scrollToPosition(messageList.size() - 1);
                });
            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    // 移除"正在思考..."消息
                    messageList.remove(messageList.size() - 1);
                    chatAdapter.notifyItemRemoved(messageList.size());
                    
                    // 显示错误消息
                    messageList.add(new ChatMessage("抱歉，分析失败：" + e.getMessage(), false));
                    chatAdapter.notifyItemInserted(messageList.size() - 1);
                    rvChat.scrollToPosition(messageList.size() - 1);
                });
            }
        }).start();
    }

    private String makeDeepSeekAPIRequest(String userMessage) throws Exception {
        // 构建包含饮食数据的提示词
        String dietData = getDietDataSummary();
        String fullPrompt = dietData + "\n\n用户问题：" + userMessage;

        URL url = new URL(DEEPSEEK_API_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + DEEPSEEK_API_KEY);
        conn.setDoOutput(true);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(30000);
        
        // 构建请求体 - 优化系统提示词
        String systemPrompt = "你是LightFoodDiary饮食健康助手的AI助手。你的职责：\n" +
                "1. 只回答与饮食、营养、健康相关的问题\n" +
                "2. 如果用户问\"你是谁\"，回答：\"我是LightFoodDiary的饮食健康助手，可以帮你分析饮食数据、提供营养建议\"\n" +
                "3. 如果用户说\"好的\"、\"谢谢\"等简短回复，礼貌回应即可，不要扩展话题\n" +
                "4. 用户提供的饮食数据中，标注\"无记录\"的日期表示用户当天没有使用App记录饮食，" +
                "分析时要自动过滤掉这些日期，只基于有记录的数据进行分析，并在回复开头说明实际使用了哪些日期的数据" +
                "（例如：\"本次分析基于12月15日、12月17日、12月18日共3天的记录\"）\n" +
                "5. 用户问每天该吃什么时，给出具体的食物建议和热量估算\n" +
                "6. 回复简洁实用，控制在300字以内\n" +
                "7. 不要编造数据，只基于提供的饮食数据分析\n" +
                "8. 重要：回复必须是纯文本格式，禁止使用任何Markdown语法，包括**加粗**、*斜体*、#标题、-列表符号、`代码`等，直接输出自然语言即可";
        
        String requestBody = "{" +
                "\"model\": \"deepseek-chat\"," +
                "\"messages\": [" +
                "{\"role\": \"system\", \"content\": \"" + systemPrompt.replace("\"", "\\\"").replace("\n", "\\n") + "\"}," +
                "{\"role\": \"user\", \"content\": \"" + fullPrompt.replace("\"", "\\\"").replace("\n", "\\n") + "\"}" +
                "]," +
                "\"max_tokens\": 500," +
                "\"temperature\": 0.5" +
                "}";
        
        // 发送请求
        OutputStream os = conn.getOutputStream();
        os.write(requestBody.getBytes("UTF-8"));
        os.flush();
        os.close();
        
        // 读取响应
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        
        // 解析JSON响应（简化处理）
        String jsonResponse = response.toString();
        
        // 简单的JSON解析，提取AI回复（处理转义字符，避免内容被截断）
        try {
            // 查找"content":"的位置
            int contentIndex = jsonResponse.indexOf("\"content\":\"");
            if (contentIndex != -1) {
                int startIndex = contentIndex + 11; // "content":" 的长度
                StringBuilder content = new StringBuilder();
                int i = startIndex;
                while (i < jsonResponse.length()) {
                    char c = jsonResponse.charAt(i);
                    if (c == '\\') {
                        // 转义字符：换行、制表符、引号、反斜杠、斜杠、Unicode转义等
                        if (i + 1 < jsonResponse.length()) {
                            char next = jsonResponse.charAt(i + 1);
                            switch (next) {
                                case 'n': content.append('\n'); break;
                                case 't': content.append('\t'); break;
                                case 'r': content.append('\r'); break;
                                case '"': content.append('"'); break;
                                case '\\': content.append('\\'); break;
                                case '/': content.append('/'); break;
                                case 'u':
                                    // Unicode转义（4位十六进制）
                                    if (i + 5 < jsonResponse.length()) {
                                        String hex = jsonResponse.substring(i + 2, i + 6);
                                        try {
                                            content.append((char) Integer.parseInt(hex, 16));
                                            i += 4; // 跳过4位hex
                                        } catch (NumberFormatException e) {
                                            content.append(next);
                                        }
                                    } else {
                                        content.append(next);
                                    }
                                    break;
                                default:
                                    content.append(next);
                                    break;
                            }
                            i += 2;
                        } else {
                            content.append(c);
                            i++;
                        }
                    } else if (c == '"') {
                        // 遇到未转义的引号，说明content结束
                        break;
                    } else {
                        content.append(c);
                        i++;
                    }
                }
                return content.toString();
            }
        } catch (Exception e) {
            // 如果解析失败，返回原始响应
        }
        
        return "抱歉，我暂时无法分析您的饮食数据。";
    }

    /**
     * 去除AI回复中的Markdown格式标记，只保留纯文本内容
     */
    private String stripMarkdown(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        String result = text;
        // 去除代码块标记 ```
        result = result.replaceAll("```[^`]*```", "");
        result = result.replaceAll("```", "");
        // 去除加粗 **text** 或 __text__
        result = result.replaceAll("\\*\\*(.+?)\\*\\*", "$1");
        result = result.replaceAll("__(.+?)__", "$1");
        // 去除斜体 *text* 或 _text_
        result = result.replaceAll("\\*(.+?)\\*", "$1");
        // 去除标题标记 # ## ### 等
        result = result.replaceAll("(?m)^#{1,6}\\s*", "");
        // 去除行内代码标记 `text`
        result = result.replaceAll("`([^`]+)`", "$1");
        // 去除引用标记 >
        result = result.replaceAll("(?m)^>\\s*", "");
        // 去除分隔线 --- 或 ***
        result = result.replaceAll("(?m)^[-*_]{3,}\\s*$", "");
        // 清理多余空行
        result = result.replaceAll("\\n{3,}", "\\n\\n");
        return result.trim();
    }

    private String getDietDataSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("【用户近7天饮食数据】\n");
        summary.append("（标注\"无记录\"的日期表示用户当天没有使用App记录饮食）\n\n");
        
        // 获取近7天的饮食数据（含今天）
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
        java.text.SimpleDateFormat displaySdf = new java.text.SimpleDateFormat("MM月dd日", java.util.Locale.getDefault());
        
        int recordDayCount = 0;   // 有记录的天数
        int noRecordDayCount = 0; // 无记录的天数
        
        for (int i = 0; i < 7; i++) {
            String date = sdf.format(calendar.getTime());
            String displayDate = displaySdf.format(calendar.getTime());
            int calories = foodDao.getCaloriesByDate(date);
            
            if (i == 0) {
                summary.append("今天(").append(displayDate).append("): ");
            } else {
                summary.append(displayDate).append(": ");
            }
            
            if (calories > 0) {
                summary.append(calories).append("kcal\n");
                recordDayCount++;
            } else {
                summary.append("无记录\n");
                noRecordDayCount++;
            }
            
            calendar.add(java.util.Calendar.DAY_OF_YEAR, -1);
        }
        
        // 在末尾汇总，方便AI直接引用
        summary.append("\n【数据汇总】\n");
        summary.append("近7天中有记录的天数：").append(recordDayCount).append("天\n");
        summary.append("无记录的日期数量：").append(noRecordDayCount).append("天（分析时应过滤掉）\n");
        
        return summary.toString();
    }
}