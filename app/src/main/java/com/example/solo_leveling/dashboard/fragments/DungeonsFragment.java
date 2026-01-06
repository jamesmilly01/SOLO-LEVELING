package com.example.solo_leveling.dashboard.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.solo_leveling.R;
import com.example.solo_leveling.ThemeColors;
import com.example.solo_leveling.ThemeUtils;

public class DungeonsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_dungeons, container, false);

        // 🔥 Background
        View root = view.findViewById(R.id.dungeonsRoot);
        root.setBackground(ThemeUtils.createMainBackground());

        // 🔥 Heading color
        TextView title = view.findViewById(R.id.txtDungeonsTitle);
        title.setTextColor(ThemeColors.ACCENT);

        return view;
    }
}
