package com.dronecommands.customCommands;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dronecommands.R;
import com.dronecommands.localization.LocalizationManager;

import java.util.ArrayList;
import java.util.List;

public class OrderSelectedActionsActivity extends AppCompatActivity {

    private static final String TAG = "OrderSelectedActions";
    private RecyclerView selectedRecyclerView;
    private SelectedActionsAdapter selectedAdapter;
    private List<ActionItemViewModel> selectedItems;
    private Button finalSaveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_selected_actions);

        selectedRecyclerView = findViewById(R.id.selectedRecyclerView);
        finalSaveButton = findViewById(R.id.finalSaveButton);

        selectedItems = (List<ActionItemViewModel>) getIntent().getSerializableExtra("selectedActions");
        String triggerPhrase = getIntent().getStringExtra("triggerPhrase");

        if (selectedItems == null) selectedItems = new ArrayList<>();

        selectedAdapter = new SelectedActionsAdapter(selectedItems);
        selectedRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        selectedRecyclerView.setAdapter(selectedAdapter);

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.Callback() {
            @Override
            public int getMovementFlags(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
                int dragFlags = ItemTouchHelper.UP | ItemTouchHelper.DOWN;
                return makeMovementFlags(dragFlags, 0);
            }

            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                int fromPos = viewHolder.getAdapterPosition();
                int toPos = target.getAdapterPosition();
                selectedAdapter.moveItem(fromPos, toPos);
                return true;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
            }

            @Override
            public boolean isLongPressDragEnabled() {
                return true;
            }
        });
        itemTouchHelper.attachToRecyclerView(selectedRecyclerView);

        finalSaveButton.setOnClickListener(v -> {
            try {
                // Here create DroneCommands list and save it
                List<DroneCommand> finalCommands = new ArrayList<>();
                for (ActionItemViewModel item : selectedItems) {
                    DroneCommand command = new DroneCommand(item.getActionName());

                    List<String> requiredParams = AvailableDroneActions.getRequiredParameters(item.getActionName());

                    if (requiredParams != null) {
                        for (String param : requiredParams) {
                            if (param.equals(AvailableDroneActions.PARAM_DIRECTION)) {
                                String value = item.getStringParams().get(param);
                                if (value != null) {
                                    command.addParameter(param, Float.parseFloat(value));
                                }
                            } else {
                                Float value = item.getFloatParams().get(param);
                                if (value != null) {
                                    command.addParameter(param, value);
                                }
                            }
                        }
                    }

                    finalCommands.add(command);
                }

                // Save to CommandStorageManager
                CommandStorageManager storageManager = new CommandStorageManager(this);
                UserDefinedCommand userCommand = new UserDefinedCommand(triggerPhrase, finalCommands);
                storageManager.addCommand(userCommand);

                Toast.makeText(this, LocalizationManager.getString("save_success"), Toast.LENGTH_SHORT).show();
                finish(); // close
            } catch (Exception e) {
                Log.e(TAG, "Error during final save", e);
                Toast.makeText(this, LocalizationManager.getString("save_fail"), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
