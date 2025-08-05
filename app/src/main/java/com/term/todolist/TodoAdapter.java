package com.term.todolist;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TodoAdapter extends ListAdapter<TodoItem, TodoAdapter.TodoViewHolder> {

    private final OnTodoClickListener listener;

    public interface OnTodoClickListener {
        void onTodoClick(TodoItem todo);
        void onTodoComplete(TodoItem todo);
        void onTodoDelete(TodoItem todo);
    }

    public TodoAdapter(OnTodoClickListener listener) {
        super(new TodoDiffCallback());
        this.listener = listener;
    }

    @NonNull
    @Override
    public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new TodoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
        TodoItem todo = getItem(position);
        holder.bind(todo);
    }

    class TodoViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle, tvDescription, tvDueDate, tvCategory, tvPriority;
        CheckBox cbComplete;
        ImageButton btnDelete;
        View priorityIndicator;

        public TodoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            cbComplete = itemView.findViewById(R.id.cbComplete);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            priorityIndicator = itemView.findViewById(R.id.priorityIndicator);
        }

        public void bind(TodoItem todo) {
            tvTitle.setText(todo.getTitle());
            tvDescription.setText(todo.getDescription());
            tvCategory.setText(todo.getCategory());

            // Priority
            String priorityText;
            int priorityColor;
            switch (todo.getPriority()) {
                case "HIGH":
                    priorityText = "높음";
                    priorityColor = R.color.colorPriorityHigh;
                    break;
                case "MEDIUM":
                    priorityText = "보통";
                    priorityColor = R.color.colorPriorityMedium;
                    break;
                case "LOW":
                default:
                    priorityText = "낮음";
                    priorityColor = R.color.colorPriorityLow;
                    break;
            }
            tvPriority.setText(priorityText);
            priorityIndicator.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), priorityColor));


            // Due date
            if (todo.getDueDate() > 0) {
                SimpleDateFormat sdf = new SimpleDateFormat("MM/dd HH:mm", Locale.getDefault());
                tvDueDate.setText(sdf.format(new Date(todo.getDueDate())));
            } else {
                tvDueDate.setText("");
            }

            // Completion status
            cbComplete.setChecked(todo.isCompleted());
            if (todo.isCompleted()) {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvTitle.setAlpha(0.6f);
                tvDescription.setAlpha(0.6f);
            } else {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                tvTitle.setAlpha(1.0f);
                tvDescription.setAlpha(1.0f);
            }

            // Click listeners
            cbComplete.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    // Get the position of the item
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onTodoComplete(getItem(position));
                    }
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onTodoDelete(getItem(position));
                    }
                }
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onTodoClick(getItem(position));
                    }
                }
            });
        }
    }
}
