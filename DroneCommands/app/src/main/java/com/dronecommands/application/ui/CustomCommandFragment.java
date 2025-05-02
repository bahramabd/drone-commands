package com.dronecommands.application.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dronecommands.R;
import com.dronecommands.customCommands.AddUserCommandActivity;
import com.dronecommands.customCommands.CommandStorageManager;
import com.dronecommands.customCommands.UserCommandListAdapter;
import com.dronecommands.customCommands.UserDefinedCommand;
import com.dronecommands.tutorial.Tutorial;
import com.getkeepsafe.taptargetview.TapTarget;
import com.getkeepsafe.taptargetview.TapTargetSequence;

import java.util.Collections;
import java.util.List;

public class CustomCommandFragment extends Fragment {

    private RecyclerView commandListRecycler;
    private CommandStorageManager storageManager;
    private Button addCommandButton;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_view_user_commands, container, false); // Reuse the same layout
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        commandListRecycler = view.findViewById(R.id.commandListRecycler);
        addCommandButton = view.findViewById(R.id.addCommandButton);
        storageManager = new CommandStorageManager(requireContext());

        if (commandListRecycler != null) {
            commandListRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        }

        if (addCommandButton != null) {
            addCommandButton.setOnClickListener(v -> {
                try {
                    startActivity(new Intent(requireContext(), AddUserCommandActivity.class));
                } catch (Exception e) {
                    Log.e("CustomCommandFragment", "Failed to start AddUserCommandActivity", e);
                }
            });
        }

        refreshCommands();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshCommands();
    }

    private void refreshCommands() {
        List<UserDefinedCommand> updatedList = storageManager != null ? storageManager.loadCommandList() : Collections.emptyList();
        if (updatedList == null) updatedList = Collections.emptyList();

        if (commandListRecycler != null) {
            UserCommandListAdapter adapter = new UserCommandListAdapter(updatedList);
            commandListRecycler.setAdapter(adapter);
           // new TestTutorial(requireActivity(), addCommandButton, commandListRecycler).start();
        }
    }

    // burda tutorial yazılacak !!! a.b
}

