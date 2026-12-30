package com.anuradha.waggy.fragment;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.anuradha.waggy.R;
import com.anuradha.waggy.activity.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;


public class AddressIntroFragment extends Fragment {

    private FirebaseAuth mAuth;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_address_intro, container, false);
    }


    @Override
    public void onStart() {
        super.onStart();
        if (mAuth == null || mAuth.getCurrentUser() == null){
            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            startActivity(intent);
            requireActivity().finish();
        }
    }
}