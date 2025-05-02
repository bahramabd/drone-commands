package com.dronecommands.customCommands;

import android.content.Context;
import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dronecommands.R;

import java.util.List;

public class ActionListAdapter extends RecyclerView.Adapter<ActionListAdapter.ViewHolder> {

    private final List<ActionItemViewModel> actionItems;
    private final Context context;
    private static final String TAG = "ActionListAdapter";

    public ActionListAdapter(List<ActionItemViewModel> actionItems, Context context) {
        this.actionItems = actionItems;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        try {
            View view = LayoutInflater.from(context).inflate(R.layout.item_action, parent, false);
            return new ViewHolder(view);
        } catch (Exception e) {
            Log.e(TAG, "Error inflating view in onCreateViewHolder", e);
            throw new RuntimeException("Failed to inflate item_action layout", e);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        try {
            if (position >= 0 && position < actionItems.size()) {
                ActionItemViewModel item = actionItems.get(position);

                if (item != null && holder.actionCheckbox != null && holder.parameterContainer != null) {
                    holder.actionCheckbox.setText(item.getActionName());
                    holder.actionCheckbox.setChecked(item.isSelected());
                    holder.parameterContainer.removeAllViews(); // Make sure it's clean initially

                    holder.actionCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                        try {
                            item.setSelected(isChecked);

                            holder.parameterContainer.removeAllViews();  // ⭐ Always clear previous inputs

                            if (isChecked) {
                                holder.parameterContainer.setVisibility(View.VISIBLE);

                                List<String> params = AvailableDroneActions.getRequiredParameters(item.getActionName());
                                if (params != null) {
                                    for (String param : params) {
                                        try {
                                            EditText input = new EditText(context);
                                            input.setHint(param);

                                            if (param.equals(AvailableDroneActions.PARAM_DIRECTION)) {
                                                input.setInputType(InputType.TYPE_CLASS_TEXT);
                                            } else {
                                                input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                                            }

                                            input.addTextChangedListener(new SimpleTextWatcher() {
                                                @Override
                                                public void onTextChanged(CharSequence s, int start, int before, int count) {
                                                    try {
                                                        if (param.equals(AvailableDroneActions.PARAM_DIRECTION)) {
                                                            item.setStringParam(param, s.toString().toLowerCase());
                                                        } else {
                                                            float val = Float.parseFloat(s.toString());
                                                            item.setFloatParam(param, val);
                                                        }
                                                    } catch (Exception textEx) {
                                                        Log.e(TAG, "Error handling text change", textEx);
                                                    }
                                                }
                                            });

                                            holder.parameterContainer.addView(input);
                                        } catch (Exception inputEx) {
                                            Log.e(TAG, "Error adding parameter input", inputEx);
                                        }
                                    }
                                }
                            } else {
                                holder.parameterContainer.setVisibility(View.GONE);
                                // No need to remove views here again; already cleared
                            }
                        } catch (Exception checkboxEx) {
                            Log.e(TAG, "Error in checkbox change listener", checkboxEx);
                        }
                    });
                } else {
                    Log.w(TAG, "Invalid item or holder in onBindViewHolder at position: " + position);
                }
            } else {
                Log.w(TAG, "Invalid position in onBindViewHolder: " + position);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error binding view holder", e);
        }
    }

    @Override
    public int getItemCount() {
        return (actionItems != null) ? actionItems.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox actionCheckbox;
        LinearLayout parameterContainer;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            try {
                actionCheckbox = itemView.findViewById(R.id.actionCheckbox);
                parameterContainer = itemView.findViewById(R.id.parameterContainer);
            } catch (Exception e) {
                Log.e(TAG, "Error finding views in ViewHolder", e);
            }
        }
    }
}
