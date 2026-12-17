package com.example.pbl.ui;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.pbl.databinding.FragmentMedicalIdBinding;
import com.example.pbl.db.DatabaseHelper;
import com.example.pbl.model.UserProfile;
import com.example.pbl.utils.LockscreenMedicalHelper;

import java.util.Locale;

public class MedicalIdFragment extends Fragment {

    private FragmentMedicalIdBinding binding;
    private ActivityResultLauncher<String> notificationPermissionLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        notificationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        Toast.makeText(requireContext(), "Notification permission granted!", Toast.LENGTH_SHORT).show();
                        if (binding != null) {
                            binding.switchLockscreenMedical.setChecked(true);
                        }
                        showLockscreenConsentDialog();
                    } else {
                        Toast.makeText(requireContext(), "Notification permission is required to display the lock screen medical card.", Toast.LENGTH_LONG).show();
                        if (binding != null) {
                            binding.switchLockscreenMedical.setChecked(false);
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMedicalIdBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        loadUserProfile();

        boolean isLockscreenEnabled = LockscreenMedicalHelper.isLockscreenMedicalEnabled(requireContext());
        binding.switchLockscreenMedical.setChecked(isLockscreenEnabled);

        binding.switchLockscreenMedical.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Check POST_NOTIFICATIONS permission on Android 13+
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    buttonView.setChecked(false);
                    new AlertDialog.Builder(requireContext())
                            .setTitle("Notification Permission Required")
                            .setMessage("To display your persistent Lock Screen Medical ID card in the notification shade, GoldenHour requires Notification permission.")
                            .setPositiveButton("Grant Permission", (dialog, which) -> {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                    return;
                }
                showLockscreenConsentDialog();
            } else {
                LockscreenMedicalHelper.setLockscreenMedicalEnabled(requireContext(), false);
                Toast.makeText(requireContext(), "Lock Screen Medical ID disabled.", Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnPreviewLockscreenCard.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), LockscreenMedicalCardActivity.class);
            startActivity(intent);
        });

        binding.btnSaveMedicalId.setOnClickListener(v -> saveUserProfile());
    }

    private void showLockscreenConsentDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Enable Lock Screen Medical Display?")
                .setMessage("Enabling this feature displays your Medical ID (Blood Group, Allergies, Emergency Contacts, Conditions) directly on your phone's lock screen.\n\n" +
                        "This allows first responders and paramedics to view your critical health information in an emergency without needing to unlock your device.\n\n" +
                        "Do you consent to showing your Medical ID on the lock screen?")
                .setPositiveButton("I Consent & Enable", (dialog, which) -> {
                    LockscreenMedicalHelper.setLockscreenMedicalEnabled(requireContext(), true);
                    Toast.makeText(requireContext(), "Lock Screen Medical ID display enabled!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    binding.switchLockscreenMedical.setChecked(false);
                })
                .setCancelable(false)
                .show();
    }

    private void loadUserProfile() {
        DatabaseHelper db = DatabaseHelper.getInstance(requireContext());
        UserProfile profile = db.getUserProfile();

        if (profile != null) {
            if (profile.getName() != null) binding.etName.setText(profile.getName());
            if (profile.getPhone() != null) binding.etPhone.setText(profile.getPhone());
            if (profile.getBloodGroup() != null) binding.etBloodGroup.setText(profile.getBloodGroup());
            if (profile.getAllergies() != null) binding.etAllergies.setText(profile.getAllergies());
            if (profile.getMedicalConditions() != null) binding.etConditions.setText(profile.getMedicalConditions());
            if (profile.getAge() != null) binding.etAge.setText(profile.getAge());
            if (profile.getHeightWeight() != null) binding.etHeightWeight.setText(profile.getHeightWeight());
            if (profile.getMedications() != null) binding.etMedications.setText(profile.getMedications());
            if (profile.getSurgeries() != null) binding.etSurgeries.setText(profile.getSurgeries());
            if (profile.getOrganDonor() != null) binding.etOrganDonor.setText(profile.getOrganDonor());
            if (profile.getNotes() != null) binding.etNotes.setText(profile.getNotes());
        }
    }

    private void saveUserProfile() {
        String name = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
        String phone = binding.etPhone.getText() != null ? binding.etPhone.getText().toString().trim() : "";
        String bloodGroup = binding.etBloodGroup.getText() != null ? binding.etBloodGroup.getText().toString().trim() : "";
        String allergies = binding.etAllergies.getText() != null ? binding.etAllergies.getText().toString().trim() : "";
        String conditions = binding.etConditions.getText() != null ? binding.etConditions.getText().toString().trim() : "";
        String age = binding.etAge.getText() != null ? binding.etAge.getText().toString().trim() : "";
        String heightWeight = binding.etHeightWeight.getText() != null ? binding.etHeightWeight.getText().toString().trim() : "";
        String medications = binding.etMedications.getText() != null ? binding.etMedications.getText().toString().trim() : "";
        String surgeries = binding.etSurgeries.getText() != null ? binding.etSurgeries.getText().toString().trim() : "";
        String organDonor = binding.etOrganDonor.getText() != null ? binding.etOrganDonor.getText().toString().trim() : "";
        String notes = binding.etNotes.getText() != null ? binding.etNotes.getText().toString().trim() : "";

        binding.etPhone.setError(null);
        binding.etBloodGroup.setError(null);
        binding.etOrganDonor.setError(null);

        boolean valid = true;

        if (name.isEmpty()) {
            binding.etName.setError("Name is required");
            valid = false;
        } else {
            binding.etName.setError(null);
        }

        if (!phone.matches("[0-9]{10}")) {
            binding.etPhone.setError("Phone number must be exactly 10 digits (0-9)");
            valid = false;
        }

        String normalizedBloodGroup = bloodGroup.toUpperCase(Locale.ROOT);
        boolean validBloodGroup = normalizedBloodGroup.equals("A+")
                || normalizedBloodGroup.equals("A-")
                || normalizedBloodGroup.equals("B+")
                || normalizedBloodGroup.equals("B-")
                || normalizedBloodGroup.equals("AB+")
                || normalizedBloodGroup.equals("AB-")
                || normalizedBloodGroup.equals("O+")
                || normalizedBloodGroup.equals("O-")
                || normalizedBloodGroup.equalsIgnoreCase("Rare");
        if (!bloodGroup.isEmpty() && !validBloodGroup) {
            binding.etBloodGroup.setError("Use A+, A-, B+, B-, AB+, AB-, O+, O-, or Rare");
            valid = false;
        }

        boolean validOrganDonor = organDonor.isEmpty()
                || organDonor.equalsIgnoreCase("Yes")
                || organDonor.equalsIgnoreCase("No");
        if (!validOrganDonor) {
            binding.etOrganDonor.setError("Enter only Yes or No");
            valid = false;
        }

        if (!valid) {
            Toast.makeText(requireContext(), "Please correct the highlighted fields", Toast.LENGTH_SHORT).show();
            return;
        }

        UserProfile profile = new UserProfile(name, phone, bloodGroup, allergies, conditions,
                age, heightWeight, medications, surgeries, organDonor, notes);

        DatabaseHelper db = DatabaseHelper.getInstance(requireContext());
        db.saveUserProfile(profile);

        // Automatically update the lock screen display
        LockscreenMedicalHelper.updateLockscreenMedicalDisplay(requireContext());

        Toast.makeText(requireContext(), "Medical ID saved successfully!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
