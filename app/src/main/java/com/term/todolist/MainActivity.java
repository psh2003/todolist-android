package com.term.todolist;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends AppCompatActivity implements TodoAdapter.OnTodoClickListener {

    private RecyclerView recyclerView;
    private TodoAdapter adapter;
    private List<TodoItem> todoList;
    private FloatingActionButton fabAdd;
    private ChipGroup chipGroup;
    private TextView emptyView;

    private String selectedFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupRecyclerView();
        setupFilterChips();
        setupFab();
        loadSampleData();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);
        chipGroup = findViewById(R.id.chipGroup);
        emptyView = findViewById(R.id.emptyView);

        todoList = new ArrayList<>();
        adapter = new TodoAdapter(this);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupFilterChips() {
        String[] filters = {"전체", "미완료", "완료됨", "높음", "보통", "낮음"};
        String[] filterValues = {"ALL", "PENDING", "COMPLETED", "HIGH", "MEDIUM", "LOW"};

        for (int i = 0; i < filters.length; i++) {
            Chip chip = new Chip(this);

            chip.setText(filters[i]);
            chip.setCheckable(true);
            chip.setTag(filterValues[i]);

            if (i == 0) chip.setChecked(true);

            final String filterValue = filterValues[i];
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedFilter = filterValue;
                    filterTodos();
                    uncheckOtherChips(chip);
                }
            });

            chipGroup.addView(chip);
        }
    }

    private void uncheckOtherChips(Chip selectedChip) {
        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            Chip chip = (Chip) chipGroup.getChildAt(i);
            if (chip != selectedChip) {
                chip.setChecked(false);
            }
        }
    }

    private void setupFab() {
        fabAdd.setOnClickListener(v -> showTodoDialog(null));
    }

    private void showTodoDialog(final TodoItem todo) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_todo, null);
        dialog.setContentView(dialogView);

        TextView dialogTitle = dialogView.findViewById(R.id.dialogTitle);
        TextInputEditText titleInput = dialogView.findViewById(R.id.etTitle);
        TextInputEditText descriptionInput = dialogView.findViewById(R.id.etDescription);
        Spinner prioritySpinner = dialogView.findViewById(R.id.spinnerPriority);
        Spinner categorySpinner = dialogView.findViewById(R.id.spinnerCategory);
        Button dateButton = dialogView.findViewById(R.id.btnSelectDate);
        Button timeButton = dialogView.findViewById(R.id.btnSelectTime);
        Button cancelButton = dialogView.findViewById(R.id.btnCancel);
        Button saveButton = dialogView.findViewById(R.id.btnSave);

        final boolean isEditMode = todo != null;

        if (isEditMode) {
            dialogTitle.setText("할일 수정");
        } else {
            dialogTitle.setText("새 할일 추가");
        }

        // Priority Spinner
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"낮음", "보통", "높음"});
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        prioritySpinner.setAdapter(priorityAdapter);

        // Category Spinner
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"개인", "업무", "쇼핑", "건강", "기타"});
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);

        Calendar selectedDateTime = Calendar.getInstance();
        if (isEditMode) {
            selectedDateTime.setTimeInMillis(todo.getDueDate());
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

        dateButton.setText(dateFormat.format(selectedDateTime.getTime()));
        timeButton.setText(timeFormat.format(selectedDateTime.getTime()));

        if (isEditMode) {
            titleInput.setText(todo.getTitle());
            descriptionInput.setText(todo.getDescription());

            String[] priorities = {"LOW", "MEDIUM", "HIGH"};
            for (int i = 0; i < priorities.length; i++) {
                if (priorities[i].equals(todo.getPriority())) {
                    prioritySpinner.setSelection(i);
                    break;
                }
            }

            for (int i = 0; i < categoryAdapter.getCount(); i++) {
                if (categoryAdapter.getItem(i).equals(todo.getCategory())) {
                    categorySpinner.setSelection(i);
                    break;
                }
            }
        } else {
            prioritySpinner.setSelection(1); // Default: 보통
        }


        dateButton.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view1, year, month, dayOfMonth) -> {
                        selectedDateTime.set(Calendar.YEAR, year);
                        selectedDateTime.set(Calendar.MONTH, month);
                        selectedDateTime.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        dateButton.setText(dateFormat.format(selectedDateTime.getTime()));
                    },
                    selectedDateTime.get(Calendar.YEAR),
                    selectedDateTime.get(Calendar.MONTH),
                    selectedDateTime.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        });

        timeButton.setOnClickListener(v -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                    (view12, hourOfDay, minute) -> {
                        selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        selectedDateTime.set(Calendar.MINUTE, minute);
                        timeButton.setText(timeFormat.format(selectedDateTime.getTime()));
                    },
                    selectedDateTime.get(Calendar.HOUR_OF_DAY),
                    selectedDateTime.get(Calendar.MINUTE),
                    true);
            timePickerDialog.show();
        });

        cancelButton.setOnClickListener(v -> dialog.dismiss());

        saveButton.setOnClickListener(v -> {
            String title = titleInput.getText().toString().trim();
            String description = descriptionInput.getText().toString().trim();

            if (title.isEmpty()) {
                titleInput.setError("제목을 입력해주세요");
                return;
            }

            String[] priorities = {"LOW", "MEDIUM", "HIGH"};
            String priority = priorities[prioritySpinner.getSelectedItemPosition()];
            String category = categorySpinner.getSelectedItem().toString();

            if (isEditMode) {
                TodoItem updatedTodo = new TodoItem(
                        todo.getId(),
                        title,
                        description,
                        priority,
                        category,
                        selectedDateTime.getTimeInMillis(),
                        todo.isCompleted()
                );
                updatedTodo.setCreatedAt(todo.getCreatedAt());

                int index = -1;
                for (int i = 0; i < todoList.size(); i++) {
                    if (todoList.get(i).getId() == updatedTodo.getId()) {
                        index = i;
                        break;
                    }
                }
                if (index != -1) {
                    todoList.set(index, updatedTodo);
                }
                Toast.makeText(this, "할일이 수정되었습니다", Toast.LENGTH_SHORT).show();
            } else {
                TodoItem newTodo = new TodoItem(
                        System.currentTimeMillis(),
                        title,
                        description,
                        priority,
                        category,
                        selectedDateTime.getTimeInMillis(),
                        false
                );
                todoList.add(0, newTodo);
                Toast.makeText(this, "할일이 추가되었습니다", Toast.LENGTH_SHORT).show();
            }

            filterTodos();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void filterTodos() {
        List<TodoItem> filteredList = new ArrayList<>();

        for (TodoItem todo : todoList) {
            boolean shouldAdd = false;

            switch (selectedFilter) {
                case "ALL":
                    shouldAdd = true;
                    break;
                case "PENDING":
                    shouldAdd = !todo.isCompleted();
                    break;
                case "COMPLETED":
                    shouldAdd = todo.isCompleted();
                    break;
                case "HIGH":
                case "MEDIUM":
                case "LOW":
                    shouldAdd = todo.getPriority().equals(selectedFilter);
                    break;
            }

            if (shouldAdd) {
                filteredList.add(todo);
            }
        }

        // Sort by priority and due date
        Collections.sort(filteredList, (t1, t2) -> {
            if (!t1.isCompleted() && t2.isCompleted()) return -1;
            if (t1.isCompleted() && !t2.isCompleted()) return 1;

            int priorityCompare = getPriorityValue(t2.getPriority()) - getPriorityValue(t1.getPriority());
            if (priorityCompare != 0) return priorityCompare;

            return Long.compare(t1.getDueDate(), t2.getDueDate());
        });

        adapter.submitList(new ArrayList<>(filteredList));

        if (filteredList.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private int getPriorityValue(String priority) {
        switch (priority) {
            case "HIGH": return 3;
            case "MEDIUM": return 2;
            case "LOW": return 1;
            default: return 0;
        }
    }

    @Override
    public void onTodoClick(TodoItem todo) {
        showTodoDialog(todo);
    }

    @Override
    public void onTodoComplete(TodoItem todo) {
        todo.setCompleted(!todo.isCompleted());
        filterTodos();
    }

    @Override
    public void onTodoDelete(TodoItem todo) {
        todoList.remove(todo);
        filterTodos();
        Toast.makeText(this, "할일이 삭제되었습니다", Toast.LENGTH_SHORT).show();
    }

    private void loadSampleData() {
        Calendar cal = Calendar.getInstance();

        todoList.add(new TodoItem(1, "회의 자료 준비", "내일 프레젠테이션 자료 완성하기", "HIGH", "업무", cal.getTimeInMillis() + 86400000, false));
        todoList.add(new TodoItem(2, "장보기", "우유, 계란, 빵 구매", "MEDIUM", "쇼핑", cal.getTimeInMillis() + 3600000, false));
        todoList.add(new TodoItem(3, "운동하기", "헬스장에서 1시간 운동", "LOW", "건강", cal.getTimeInMillis() + 7200000, true));

        filterTodos();
    }
}
