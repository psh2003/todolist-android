package com.term.todolist;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;

public class TodoDiffCallback extends DiffUtil.ItemCallback<TodoItem> {
    @Override
    public boolean areItemsTheSame(@NonNull TodoItem oldItem, @NonNull TodoItem newItem) {
        return oldItem.getId() == newItem.getId();
    }

    @Override
    public boolean areContentsTheSame(@NonNull TodoItem oldItem, @NonNull TodoItem newItem) {
        return oldItem.equals(newItem);
    }
}
