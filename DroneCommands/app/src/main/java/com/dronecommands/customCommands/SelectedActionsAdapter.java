package com.dronecommands.customCommands;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dronecommands.R;

import java.util.List;

public class SelectedActionsAdapter extends RecyclerView.Adapter<SelectedActionsAdapter.ViewHolder> {

    private final List<ActionItemViewModel> selectedItems;

    public SelectedActionsAdapter(List<ActionItemViewModel> selectedItems) {
        this.selectedItems = selectedItems;
    }

    public void moveItem(int fromPosition, int toPosition) {
        ActionItemViewModel fromItem = selectedItems.remove(fromPosition);
        selectedItems.add(toPosition, fromItem);
        notifyItemMoved(fromPosition, toPosition);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_selected_action, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ActionItemViewModel item = selectedItems.get(position);
        holder.actionNameText.setText(item.getActionName());
    }

    @Override
    public int getItemCount() {
        return selectedItems.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView actionNameText;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            actionNameText = itemView.findViewById(R.id.actionNameText);
        }
    }
}
