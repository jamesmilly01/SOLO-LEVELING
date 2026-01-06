package com.example.solo_leveling.dashboard.fragments;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.example.solo_leveling.R;
import com.example.solo_leveling.utils.LevelSystem;

public class TasksFragment extends Fragment {

    private LevelSystem levelSystem;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_tasks, container, false);

        levelSystem = LevelSystem.getInstance();

        Button taskButton = view.findViewById(R.id.btn_complete_task);

        taskButton.setOnClickListener(v -> {
            int xpGain = 20;
            levelSystem.addXP(xpGain);

            Toast.makeText(
                    requireContext(),
                    "Task completed — +" + xpGain + " XP",
                    Toast.LENGTH_SHORT
            ).show();
        });

        return view;
    }
}



