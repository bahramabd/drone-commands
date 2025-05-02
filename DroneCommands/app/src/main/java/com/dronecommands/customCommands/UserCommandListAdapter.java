package com.dronecommands.customCommands;

import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dronecommands.R;

import java.util.List;
import java.util.Map;

public class UserCommandListAdapter extends RecyclerView.Adapter<UserCommandListAdapter.ViewHolder> {

    private static final String TAG = "UserCommandListAdapter";
    private final List<UserDefinedCommand> commandList;

    private ViewHolder viewHolder;

    public UserCommandListAdapter(List<UserDefinedCommand> commandList) {
        this.commandList = commandList;
    }

    public ViewHolder getViewHolder() {
        return viewHolder;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        try {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_command, parent, false);
            this.viewHolder = new ViewHolder(view);
            return this.viewHolder;

        } catch (Exception e) {
            Log.e(TAG, "Error inflating view in onCreateViewHolder", e);
            throw new RuntimeException("Failed to inflate item_user_command layout", e); // crash intentionally if layout totally missing
        }


    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        try {
            if (position >= 0 && position < commandList.size()) {
                UserDefinedCommand command = commandList.get(position);
                if (command != null) {
                    if (holder.triggerText != null) {
                        holder.triggerText.setText("Trigger: " + command.getTriggerPhrase());
                    }

                    if (holder.commandDetails != null) {
                        holder.commandDetails.removeAllViews();
                        for (DroneCommand action : command.getDroneCommands()) {
                            try {
                                TextView actionView = new TextView(holder.itemView.getContext());
                                StringBuilder actionText = new StringBuilder("• " + action.getActionName());

                                if (action.getParameters() != null && !action.getParameters().isEmpty()) {
                                    actionText.append(" (");
                                    for (Map.Entry<String, Float> entry : action.getParameters().entrySet()) {
                                        actionText.append(entry.getKey()).append(": ").append(entry.getValue()).append(" ");
                                    }
                                    actionText.append(")");
                                }

                                actionView.setText(actionText.toString());
                                holder.commandDetails.addView(actionView);
                            } catch (Exception inner) {
                                Log.e(TAG, "Error adding action view", inner);
                            }
                        }
                    }
                }
            } else {
                Log.w(TAG, "Invalid position in onBindViewHolder: " + position);
            }

            if (holder.deleteButton != null) {
                holder.deleteButton.setOnClickListener(v -> {
                    try {
                        int pos = holder.getAdapterPosition();
                        if (pos != RecyclerView.NO_POSITION && pos < commandList.size()) {
                            UserDefinedCommand toRemove = commandList.get(pos);

                            if (toRemove != null) {
                                CommandStorageManager manager = new CommandStorageManager(holder.itemView.getContext());
                                manager.deleteCommand(toRemove);

                                commandList.remove(pos);
                                notifyItemRemoved(pos);
                            }
                        }
                    } catch (Exception deleteEx) {
                        Log.e(TAG, "Error deleting command", deleteEx);
                    }
                });
            }
            if (holder.editButton != null) {
                holder.editButton.setOnClickListener(v -> {
                    try {
                        int pos = holder.getAdapterPosition();
                        if (pos != RecyclerView.NO_POSITION && pos < commandList.size()) {
                            UserDefinedCommand toEdit = commandList.get(pos);

                            if (toEdit != null) {
                                Intent intent = new Intent(holder.itemView.getContext(), AddUserCommandActivity.class);
                                intent.putExtra("edit_mode", true);
                                intent.putExtra("command_index", pos);
                                intent.putExtra("existing_command", toEdit);
                                holder.itemView.getContext().startActivity(intent);
                            }
                        }
                    } catch (Exception editEx) {
                        Log.e(TAG, "Error editing command", editEx);
                    }
                });

            }


        } catch (Exception e) {
            Log.e(TAG, "Error in onBindViewHolder", e);
        }
    }

    @Override
    public int getItemCount() {
        return commandList != null ? commandList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView triggerText;
        LinearLayout commandDetails;
        Button deleteButton;
        Button editButton;


        ViewHolder(@NonNull View itemView) {
            super(itemView);
            try {
                triggerText = itemView.findViewById(R.id.triggerText);
                commandDetails = itemView.findViewById(R.id.commandDetails);
                deleteButton = itemView.findViewById(R.id.deleteButton);
                editButton = itemView.findViewById(R.id.editButton);

            } catch (Exception e) {
                Log.e(TAG, "Error finding views in ViewHolder", e);
            }
        }

    }
}
