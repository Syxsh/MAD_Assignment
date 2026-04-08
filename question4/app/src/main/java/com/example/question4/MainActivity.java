package com.example.question4;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.documentfile.provider.DocumentFile;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Button btnSelectFolder;
    private Button btnTakePhoto;
    private TextView tvFolderPath;
    private TextView tvEmptyState;
    private RecyclerView recyclerViewGallery;
    
    private GalleryAdapter galleryAdapter;
    private List<DocumentFile> imageFilesList = new ArrayList<>();
    
    private Uri selectedFolderUri = null;
    private Uri currentOutPutUri = null;

    // Launcher for selecting a directory using SAF
    private final ActivityResultLauncher<Intent> folderPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri treeUri = result.getData().getData();
                    if (treeUri != null) {
                        try {
                            // Persist access permissions
                            getContentResolver().takePersistableUriPermission(treeUri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                            
                            selectedFolderUri = treeUri;
                            updateFolderUI();
                            loadImagesFromFolder();
                        } catch (SecurityException e) {
                            Toast.makeText(this, "Failed to get permission", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
    );

    // Launcher for taking a picture
    private final ActivityResultLauncher<Uri> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            success -> {
                if (success) {
                    Toast.makeText(this, "Photo saved!", Toast.LENGTH_SHORT).show();
                    loadImagesFromFolder(); // Refresh gallery
                } else {
                    Toast.makeText(this, "Cancelled or failed to save photo", Toast.LENGTH_SHORT).show();
                    // Delete the empty file we created for the camera result
                    if (currentOutPutUri != null) {
                        try {
                            DocumentFile df = DocumentFile.fromSingleUri(this, currentOutPutUri);
                            if (df != null && df.exists()) {
                                df.delete();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnSelectFolder = findViewById(R.id.btnSelectFolder);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);
        tvFolderPath = findViewById(R.id.tvFolderPath);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        recyclerViewGallery = findViewById(R.id.recyclerViewGallery);

        // Setup RecyclerView for a 3-column Grid
        recyclerViewGallery.setLayoutManager(new GridLayoutManager(this, 3));
        galleryAdapter = new GalleryAdapter(this, imageFilesList, this::openImageDetails);
        recyclerViewGallery.setAdapter(galleryAdapter);

        btnSelectFolder.setOnClickListener(v -> openFolderPicker());
        btnTakePhoto.setOnClickListener(v -> takePhoto());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh images whenever we come back to this activity (e.g. after deleting an image)
        if (selectedFolderUri != null) {
            loadImagesFromFolder();
        }
    }

    private void openFolderPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        folderPickerLauncher.launch(intent);
    }

    private void takePhoto() {
        if (selectedFolderUri == null) {
            Toast.makeText(this, "Please select a folder first", Toast.LENGTH_SHORT).show();
            return;
        }

        DocumentFile folder = DocumentFile.fromTreeUri(this, selectedFolderUri);
        if (folder != null && folder.canWrite()) {
            // Generate unique file name
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "IMG_" + timeStamp + ".jpg";

            // Create a new empty document file for the camera to write to
            DocumentFile imageFile = folder.createFile("image/jpeg", fileName);
            if (imageFile != null) {
                currentOutPutUri = imageFile.getUri();
                takePictureLauncher.launch(currentOutPutUri);
            } else {
                 Toast.makeText(this, "Failed to create file", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Folder is read-only or invalid", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateFolderUI() {
        if (selectedFolderUri != null) {
            DocumentFile folder = DocumentFile.fromTreeUri(this, selectedFolderUri);
            if (folder != null) {
                tvFolderPath.setText("Folder: " + folder.getName());
                btnTakePhoto.setEnabled(true);
            }
        }
    }

    private void loadImagesFromFolder() {
        imageFilesList.clear();
        
        if (selectedFolderUri != null) {
            DocumentFile folder = DocumentFile.fromTreeUri(this, selectedFolderUri);
            if (folder != null && folder.exists() && folder.isDirectory()) {
                
                DocumentFile[] files = folder.listFiles();
                for (DocumentFile file : files) {
                    if (file.isFile() && file.getType() != null && file.getType().startsWith("image/")) {
                        imageFilesList.add(file);
                    }
                }
            }
        }

        galleryAdapter.notifyDataSetChanged();

        if (imageFilesList.isEmpty() && selectedFolderUri != null) {
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
        }
    }

    private void openImageDetails(Uri imageUri) {
        Intent intent = new Intent(this, ImageDetailsActivity.class);
        intent.putExtra("IMAGE_URI", imageUri.toString());
        startActivity(intent);
    }
}