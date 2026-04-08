package com.example.question4;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.database.Cursor;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.documentfile.provider.DocumentFile;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ImageDetailsActivity extends AppCompatActivity {

    private ImageView ivDetailImage;
    private TextView tvDetailName, tvDetailSize, tvDetailDate, tvDetailPath;
    private Button btnDelete;

    private Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_image_details);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ivDetailImage = findViewById(R.id.ivDetailImage);
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailSize = findViewById(R.id.tvDetailSize);
        tvDetailDate = findViewById(R.id.tvDetailDate);
        tvDetailPath = findViewById(R.id.tvDetailPath);
        btnDelete = findViewById(R.id.btnDelete);

        String uriString = getIntent().getStringExtra("IMAGE_URI");
        if (uriString != null) {
            imageUri = Uri.parse(uriString);
            loadImageDetails();
        } else {
            Toast.makeText(this, "Failed to load image details", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnDelete.setOnClickListener(v -> confirmDeletion());
    }

    private void loadImageDetails() {
        DocumentFile documentFile = DocumentFile.fromSingleUri(this, imageUri);
        if (documentFile == null || !documentFile.exists()) {
            Toast.makeText(this, "File not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Display image using Glide
        Glide.with(this)
                .load(imageUri)
                .into(ivDetailImage);

        // Name
        tvDetailName.setText("Name: " + documentFile.getName());
        
        // Path (Uri representation)
        tvDetailPath.setText("Path: " + imageUri.toString());

        // Size in MB/KB
        long sizeBytes = documentFile.length();
        String sizeStr;
        if (sizeBytes > 1024 * 1024) {
            sizeStr = String.format(Locale.getDefault(), "%.2f MB", sizeBytes / (1024.0 * 1024.0));
        } else {
            sizeStr = String.format(Locale.getDefault(), "%.2f KB", sizeBytes / 1024.0);
        }
        tvDetailSize.setText("Size: " + sizeStr);

        // Date modified
        long lastModified = documentFile.lastModified();
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault());
        tvDetailDate.setText("Date: " + sdf.format(new Date(lastModified)));
    }

    private void confirmDeletion() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Image")
                .setMessage("Are you sure you want to delete this image?")
                .setPositiveButton("Delete", (dialog, which) -> deleteImage())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteImage() {
        try {
            DocumentFile documentFile = DocumentFile.fromSingleUri(this, imageUri);
            if (documentFile != null && documentFile.delete()) {
                Toast.makeText(this, "Image deleted successfully", Toast.LENGTH_SHORT).show();
                finish(); // Go back to gallery
            } else {
                Toast.makeText(this, "Failed to delete image. Permission issue?", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error deleting image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
