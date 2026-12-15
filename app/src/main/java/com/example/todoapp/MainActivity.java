package com.example.todoapp;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Arrays;

public class MainActivity extends AppCompatActivity {

    private final ArrayList<String> taskList = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private TextView textCount;

    private static final String PREFS_NAME = "TodoPrefs";
    private static final String KEY_TASKS = "tasks";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );

            return insets;
        });

        EditText editTask = findViewById(R.id.editTask);
        Button buttonAdd = findViewById(R.id.buttonAdd);
        ListView listView = findViewById(R.id.listView);
        textCount = findViewById(R.id.textCount);

        loadTasks();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                taskList
        );

        listView.setAdapter(adapter);

        updateCount();

        // タスク追加
        buttonAdd.setOnClickListener(v -> {

            String task = editTask.getText().toString().trim();

            if (task.isEmpty()) {
                Toast.makeText(this,
                        "タスクを入力してください",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            taskList.add(task);
            onTasksChanged();

            editTask.setText("");
        });

        // タスクをタップしたら編集ダイアログを表示
        listView.setOnItemClickListener((parent, view, position, id) -> {

            EditText editText = new EditText(this);

            // 現在のタスク名を入力欄に表示
            editText.setText(taskList.get(position));

            // 1行入力にする
            editText.setSingleLine(true);

            new AlertDialog.Builder(this)
                    .setTitle("タスクを編集")
                    .setView(editText)
                    .setPositiveButton("保存", (dialog, which) -> {

                        String newTask = editText.getText().toString().trim();

                        if (newTask.isEmpty()) {
                            Toast.makeText(this,
                                    "タスクを入力してください",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        taskList.set(position, newTask);
                        onTasksChanged();

                        Toast.makeText(this,
                                "編集しました",
                                Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("キャンセル", (dialog, which) -> {
                        dialog.dismiss();
                    })
                    .show();
        });

        // 長押しで削除確認ダイアログを表示
        listView.setOnItemLongClickListener((parent, view, position, id) -> {

            String task = taskList.get(position);

            new AlertDialog.Builder(this)
                    .setTitle("削除の確認")
                    .setMessage(task + "を削除しますか？")
                    .setPositiveButton("削除", (dialog, which) -> {

                        taskList.remove(position);
                        onTasksChanged();

                        Toast.makeText(this,
                                "削除しました",
                                Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("キャンセル", (dialog, which) -> {
                        dialog.dismiss();
                    })
                    .show();

            return true;
        });
    }

    // タスク数を更新する
    private void updateCount() {
        textCount.setText("タスク数：" + taskList.size() + " 件");
    }

    // タスクに変更があったときの処理
    private void onTasksChanged() {
        adapter.notifyDataSetChanged();
        saveTasks();
        updateCount();
    }

    // タスクを保存する
    private void saveTasks() {

        SharedPreferences prefs =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        prefs.edit()
                .putString(KEY_TASKS, TextUtils.join("\n", taskList))
                .apply();
    }

    // タスクを読み込む
    private void loadTasks() {

        SharedPreferences prefs =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        String saved = prefs.getString(KEY_TASKS, "");

        if (!saved.isEmpty()) {
            taskList.addAll(Arrays.asList(saved.split("\n")));
        }
    }
}
