package com.example.skyskync_mobile;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.skyskync_mobile.modelo.Bilhete;

import java.util.ArrayList;

public class BilheteFragment extends Fragment {

    private ArrayList<Bilhete> bilhetes;


    public BilheteFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_bilhete, container, false);
    }
}