
package com.alshuraihed.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout workersList;
    TextView totalText;
    int total = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(20, 25, 20, 20);
        main.setBackgroundColor(Color.rgb(15, 20, 30));
        main.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        TextView title = new TextView(this);
        title.setText("AL-SHURAiHED\nإدارة العمال");
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        main.addView(title);

        Button addButton = new Button(this);
        addButton.setText("إضافة عامل جديد");
        main.addView(addButton);

        totalText = new TextView(this);
        totalText.setTextColor(Color.WHITE);
        totalText.setTextSize(18);
        totalText.setText("إجمالي الأجور: 0 ريال");
        main.addView(totalText);

        ScrollView scroll = new ScrollView(this);
        workersList = new LinearLayout(this);
        workersList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(workersList);
        main.addView(scroll);

        addButton.setOnClickListener(v -> addWorker());

        setContentView(main);
    }

    void addWorker() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(15, 10, 15, 10);

        EditText name = new EditText(this);
        name.setHint("اسم العامل");
        form.addView(name);

        EditText days = new EditText(this);
        days.setHint("عدد أيام العمل");
        days.setInputType(2);
        form.addView(days);

        Spinner type = new Spinner(this);
        String[] types = {"عامل عادي", "معلم"};
        type.setAdapter(new ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_dropdown_item, types
        ));
        form.addView(type);

        new AlertDialog.Builder(this)
            .setTitle("إضافة عامل")
            .setView(form)
            .setPositiveButton("حفظ", (dialog, which) -> {
                String workerName = name.getText().toString().trim();
                String dayText = days.getText().toString().trim();

                if (workerName.isEmpty() || dayText.isEmpty()) {
                    Toast.makeText(this, "أدخل الاسم والأيام", Toast.LENGTH_SHORT).show();
                    return;
                }

                int count = Integer.parseInt(dayText);
                int wage = type.getSelectedItemPosition() == 0 ? 17000 : 25000;
                int amount = count * wage;
                total += amount;

                TextView worker = new TextView(this);
                worker.setText(
                    workerName + "\n" +
                    types[type.getSelectedItemPosition()] +
                    "\nأيام العمل: " + count +
                    "\nالأجر: " + amount + " ريال"
                );
                worker.setTextColor(Color.WHITE);
                worker.setTextSize(17);
                worker.setPadding(15, 20, 15, 20);
                workersList.addView(worker);

                totalText.setText("إجمالي الأجور: " + total + " ريال");
            })
            .setNegativeButton("إلغاء", null)
            .show();
    }
}
