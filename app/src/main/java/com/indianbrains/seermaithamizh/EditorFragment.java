package com.indianbrains.seermaithamizh;

import android.Manifest;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintJob;
import android.print.PrintManager;
import android.provider.DocumentsContract;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.webkit.MimeTypeMap;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.indianbrains.richeditor.RichEditor;
import com.indianbrains.seermaithamizh.constants.AppConstants;
import com.indianbrains.seermaithamizh.uiutils.AwesomeDialogs;
import com.indianbrains.seermaithamizh.uiutils.ColorPaletteDialog;
import com.indianbrains.seermaithamizh.helpers.MyLogger;
import com.indianbrains.seermaithamizh.uiutils.WebViewSelectionListener;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.Objects;

public class EditorFragment extends Fragment {
    private static final String TAG = "EditorFragment";
    // object of print job
    PrintJob printJob;
    // a boolean to check the status of printing
    boolean printBtnPressed = false;
    private RichEditor mEditor;
    private ColorPaletteDialog colorPalette;
    private AwesomeDialogs awesomeDialogs;
    private TextView txtDocName;
    private Uri fileUri;
    private boolean isSaveAndClose;
    private Context context;

    private final ActivityResultLauncher<Intent> createFileLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() == Activity.RESULT_OK) {
            Intent data = result.getData();
            if (data != null) {
                Uri uri = data.getData();
                if (uri != null) {
                    String fileName = getFileNameFromUri(uri);
                    uri = renameFile(uri, getProcessedFileName(fileName));
                    saveFile(uri);
                    txtDocName.setText(getFileNameFromUri(uri));
                }
            }
        }
    });

    private final ActivityResultLauncher<String> requestWritePermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
        if (isGranted)
            saveFile();
        else if (shouldShowRequestPermissionRationale(Manifest.permission.WRITE_EXTERNAL_STORAGE))
            Toast.makeText(context, "Storage Permission is Required to Save File...", Toast.LENGTH_SHORT).show();
        else
            Toast.makeText(context, "Write Permission Denied", Toast.LENGTH_SHORT).show();
    });

    private final ActivityResultLauncher<Intent> openFileLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri selectedFileUri = result.getData().getData();
                    if (selectedFileUri != null) {
                        openFile(selectedFileUri);
                    }
                }
            });

    private final ActivityResultLauncher<String> requestReadPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
        if (isGranted)
            openFile();
        else if (shouldShowRequestPermissionRationale(Manifest.permission.READ_EXTERNAL_STORAGE))
            Toast.makeText(context, "Storage Permission is Required to Open File...", Toast.LENGTH_SHORT).show();
        else
            Toast.makeText(context, "Read Permission Denied", Toast.LENGTH_SHORT).show();
    });

    public EditorFragment() {
        // Required empty public constructor
    }

    public static EditorFragment newInstance() {
        return new EditorFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_editor, container, false);
        initializeComponents(view);
        isSaveAndClose = false;

        // Check if there are arguments passed to the Fragment
        if (getArguments() != null) {
            Uri fileUri;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                fileUri = getArguments().getParcelable("fileUri", Uri.class);
            else
                fileUri = getArguments().getParcelable("fileUri");

            if (fileUri != null) {
                MyLogger.d(TAG, "onCreate(): MIME_TYPE = " + getMimeType(fileUri));
                openFile(fileUri);
            }
        }

        return view;
    }

    private void initializeComponents(View view) {
        context = getContext();
        mEditor = view.findViewById(R.id.editor);
        txtDocName = view.findViewById(R.id.txtDocName);
        awesomeDialogs = new AwesomeDialogs(context);
        colorPalette = new ColorPaletteDialog(context);

        mEditor.setEditorHeight(200);
        mEditor.setEditorFontSize(16);
        mEditor.setEditorFontColor(Color.BLACK);
        mEditor.setPadding(10, 10, 10, 10);
        mEditor.setPlaceholder(getString(R.string.type_here));

        // Enable Zoom Behavior
        mEditor.getSettings().setSupportZoom(true);
        mEditor.getSettings().setBuiltInZoomControls(true);
        mEditor.getSettings().setDisplayZoomControls(false);

        view.findViewById(R.id.action_open).setOnClickListener(v -> requestPermissionAndOpenFile());
        view.findViewById(R.id.action_save).setOnClickListener(v -> requestPermissionAndSaveFile());
        view.findViewById(R.id.action_close).setOnClickListener(v -> closeFile());
        view.findViewById(R.id.action_share).setOnClickListener(v -> shareFile());
        view.findViewById(R.id.action_print).setOnClickListener(v -> printFile());

        view.findViewById(R.id.action_undo).setOnClickListener(v -> mEditor.undo());
        view.findViewById(R.id.action_redo).setOnClickListener(v -> mEditor.redo());
        view.findViewById(R.id.action_increase).setOnClickListener(v -> mEditor.increaseSize());
        view.findViewById(R.id.action_decrease).setOnClickListener(v -> mEditor.decreaseSize());

        view.findViewById(R.id.action_bold).setOnClickListener(v -> mEditor.setBold());
        view.findViewById(R.id.action_italic).setOnClickListener(v -> mEditor.setItalic());
        view.findViewById(R.id.action_underline).setOnClickListener(v -> mEditor.setUnderline());

        view.findViewById(R.id.action_txt_color).setOnClickListener(v ->
                colorPalette.setOnColorSelectionListener(colorCode -> mEditor.setTextColor(colorCode)).show());

        view.findViewById(R.id.action_bg_color).setOnClickListener(v ->
                colorPalette.setOnColorSelectionListener(colorCode -> mEditor.setTextBackgroundColor(colorCode)).show());

        view.findViewById(R.id.action_indent).setOnClickListener(v -> mEditor.setIndent());
        view.findViewById(R.id.action_outdent).setOnClickListener(v -> mEditor.setOutdent());

        view.findViewById(R.id.action_align_left).setOnClickListener(v -> mEditor.setAlignLeft());
        view.findViewById(R.id.action_align_center).setOnClickListener(v -> mEditor.setAlignCenter());
        view.findViewById(R.id.action_align_right).setOnClickListener(v -> mEditor.setAlignRight());
        view.findViewById(R.id.action_align_justify).setOnClickListener(v -> mEditor.setAlignJustify());

        view.findViewById(R.id.action_insert_bullets).setOnClickListener(v -> mEditor.setBullets());
        view.findViewById(R.id.action_insert_numbers).setOnClickListener(v -> mEditor.setNumbers());
        view.findViewById(R.id.action_clear_all).setOnClickListener(v -> mEditor.setClearAll());

        // Register AndroidInterface as an interface for JavaScript to call
        mEditor.addJavascriptInterface(new AndroidInterface(requireContext()), "AndroidInterface");
    }

    private void printFile() {
        String title = txtDocName.getText().toString();
        if (title.equals(getString(R.string.untitled))) {
            awesomeDialogs.warningDialog
                    .setMessage(getString(R.string.save_before_print))
                    .show();
        } else {
            // set printBtnPressed true
            printBtnPressed = true;

            // Creating  PrintManager instance
            PrintManager printManager = (PrintManager) requireActivity().getSystemService(Context.PRINT_SERVICE);

            // setting the name of job
            String jobName = String.format("%s-%s", getString(R.string.app_name), txtDocName.getText().toString());

            // Creating  PrintDocumentAdapter instance
            PrintDocumentAdapter printAdapter = mEditor.createPrintDocumentAdapter(jobName);

            // Create a print job with name and adapter instance
            assert printManager != null;
            printJob = printManager.print(jobName, printAdapter, new PrintAttributes.Builder().build());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (printJob != null && printBtnPressed) {
            if (printJob.isCompleted())
                Toast.makeText(context, "Print Completed", Toast.LENGTH_SHORT).show();
            else if (printJob.isStarted())
                Toast.makeText(context, "Print Started", Toast.LENGTH_SHORT).show();
            else if (printJob.isBlocked())
                Toast.makeText(context, "Print Blocked", Toast.LENGTH_SHORT).show();
            else if (printJob.isCancelled())
                Toast.makeText(context, "Print Cancelled", Toast.LENGTH_SHORT).show();
            else if (printJob.isFailed())
                Toast.makeText(context, "Print Failed", Toast.LENGTH_SHORT).show();
            else if (printJob.isQueued())
                Toast.makeText(context, "Print Queued", Toast.LENGTH_SHORT).show();
            // set printBtnPressed false
            printBtnPressed = false;
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("TITLE", txtDocName.getText().toString());
        outState.putString("FILE_CONTENT", mEditor.getHtml());
        outState.putParcelable("FILE_PATH", fileUri);
    }

    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        if (savedInstanceState != null && savedInstanceState.containsKey("FILE_CONTENT")) {
            mEditor.setHtml(savedInstanceState.getString("FILE_CONTENT"));
            txtDocName.setText(savedInstanceState.getString("TITLE"));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                fileUri = savedInstanceState.getParcelable("FILE_PATH", Uri.class);
            else
                fileUri = savedInstanceState.getParcelable("FILE_PATH");
        }
    }

    // Function to request permission and open file
    private void requestPermissionAndOpenFile() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED)
                openFile();
            else
                requestReadPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
        } else {
            openFile();
        }
    }

    // Function to request permission and save file
    private void requestPermissionAndSaveFile() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED)
                saveFile();
            else
                requestWritePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        } else {
            saveFile();
        }
    }

    private void openFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(AppConstants.MY_MIME_TYPE); // Set the MIME type to match .stf files
        String[] mimeTypes = {"application/octet-stream"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes); // Additional MIME types to support
        openFileLauncher.launch(intent);
    }

    private void saveFile() {
        String title = txtDocName.getText().toString();
        String data = mEditor.getHtml();
        if (data == null || data.isEmpty()) {
            awesomeDialogs.warningDialog
                    .setMessage(getString(R.string.no_data))
                    .show();
        } else {
            if (title.equals(getString(R.string.untitled)))
                createNewFile();
            else
                saveFile(fileUri);
        }
    }

    private void createNewFile() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(AppConstants.MY_MIME_TYPE);
        createFileLauncher.launch(intent);
    }

    private void saveFile(Uri uri) {
        mEditor.evaluateJavascript(
                "(function() { " +
                        "   var editor = document.getElementById('editor'); " +
                        "   return editor.innerHTML; " +
                        "})();",
                htmlContent -> {
                    // HTML content of the page is available here
                    MyLogger.d("WebView", "HTML content: " + htmlContent);
                    // Replace Unicode escape sequences with "<"
                    htmlContent = htmlContent.replace("\\u003C", "<");
                    // Remove new lines
                    htmlContent = htmlContent.replace("\\n", "");
                    // Remove backslashes
                    htmlContent = htmlContent.replace("\\", "");
                    // Remove first and last characters (quotes)
                    htmlContent = htmlContent.substring(1, htmlContent.length() - 1);
                    MyLogger.d("WebView", "Processed content: " + htmlContent);
                    saveFile(uri, htmlContent);
                });
    }

    // Function to create/save file using Storage Access Framework
    private void saveFile(Uri uri, String fileContent) {
        try {
            OutputStream outputStream = context.getContentResolver().openOutputStream(uri);
            if (outputStream != null) {
                outputStream.write(fileContent.getBytes());
                outputStream.close();
                fileUri = uri;
                closeKeyboard();
                if (isSaveAndClose) {
                    isSaveAndClose = false;
                    clearFields();
                }
                // Notify the user that the data has been saved successfully
                Toast.makeText(context, "Data saved to file", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            MyLogger.e(TAG, "saveFile: " + e);
            // Handle the exception, such as displaying an error message
            Toast.makeText(context, "Error in saving file", Toast.LENGTH_SHORT).show();
        }
    }

    // Function to open and load file using Storage Access Framework
    private void openFile(Uri uri) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
            if (inputStream != null) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder stringBuilder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    stringBuilder.append(line).append("\n");
                }
                String fileContent = stringBuilder.toString();
                inputStream.close();
                fileUri = uri;
                txtDocName.setText(getFileNameFromUri(uri));
                mEditor.setHtml(fileContent);
            }
        } catch (IOException e) {
            MyLogger.e(TAG, "openFile: " + e);
            // Handle exceptions
            Toast.makeText(context, "Error in opening file", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareFile() {
        String title = txtDocName.getText().toString();
        if (title.equals(getString(R.string.untitled))) {
            awesomeDialogs.warningDialog
                    .setMessage(getString(R.string.save_before_share))
                    .show();
        } else {
            saveFile(fileUri);
            shareFile(fileUri);
        }
    }

    private void shareFile(Uri fileUri) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("*/*"); // Set the MIME type to */* to allow any file type
        shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri); // Set the URI of the file

        // Launch the intent to share the file
        startActivity(Intent.createChooser(shareIntent, "Share File"));
    }

    private Uri renameFile(Uri uri, String newName) {
        Uri newUri = null;
        try {
            newUri = DocumentsContract.renameDocument(context.getContentResolver(), uri, newName);
        } catch (Exception e) {
            MyLogger.e(TAG, "renameFile: " + e);
        }
        return newUri != null ? newUri : uri;
    }

    private String getProcessedFileName(String fileName) {
        String extension = ".stf";
        if (fileName.endsWith(extension)) {   // Document1.stf
            return fileName;
        } else if (fileName.contains(extension)) {  // Document1.stf (1)
            int extensionIndex = fileName.indexOf(extension);
            String namePart = fileName.substring(0, extensionIndex);
            String versionPart = fileName.substring(extensionIndex + extension.length()).replace(" ", "");
            return namePart + versionPart + extension;
        } else { // Document1
            return fileName + extension;
        }
    }

    private void closeFile() {
        awesomeDialogs.confirmDialog
                .setMessage(getString(R.string.want_to_save))
                .setPositiveButtonText(getString(R.string.yes))
                .setNegativeButtonText(getString(R.string.no))
                .setNegativeButtonClick(this::clearFields)
                .setPositiveButtonClick(() -> {
                    requestPermissionAndSaveFile();
                    isSaveAndClose = true;
                })
                .show();
        closeKeyboard();
    }

    private void closeKeyboard() {
        View view = requireActivity().getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    private void clearFields() {
        mEditor.setHtml("");
        txtDocName.setText(getString(R.string.untitled));
    }

    private String getFileNameFromUri(Uri uri) {
        String fileName = null;
        String[] projection = {OpenableColumns.DISPLAY_NAME};

        try (Cursor cursor = requireContext().getContentResolver().query(uri, projection, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int displayNameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (displayNameIndex != -1) {
                    fileName = cursor.getString(displayNameIndex);
                }
            }
        } catch (Exception e) {
            MyLogger.e(TAG, "Error retrieving file name: " + e.getMessage(), e);
        }
        return fileName;
    }

    private String getMimeType(Uri uri) {
        String mimeType;
        if (ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())) {
            ContentResolver cr = requireContext().getContentResolver();
            mimeType = cr.getType(uri);
        } else {
            String fileExtension = MimeTypeMap.getFileExtensionFromUrl(uri.toString());
            mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(fileExtension.toLowerCase());
        }
        return mimeType;
    }

    // Android Interface for communication between WebView and Keyboard
    static class AndroidInterface {
        private final Context context;

        AndroidInterface(Context context) {
            this.context = context;
        }

        @android.webkit.JavascriptInterface
        public void onTextSelected(String selectedText) {
            MyLogger.d("Selection", "onTextSelected (AndroidInterface): " + selectedText);
            // Instantiate the implementation class
            WebViewSelectionListener listener = new ShiftDeleteKeyHandler.WebViewSelectionHandler();
            // Call the onTextSelected method
            listener.onTextSelected(selectedText);
        }

        @android.webkit.JavascriptInterface
        public String getClipboardText() {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);

            if (clipboard != null && clipboard.hasPrimaryClip()) {
                ClipData.Item item = Objects.requireNonNull(clipboard.getPrimaryClip()).getItemAt(0);

                // Prefer HTML if available
                if (item.getHtmlText() != null) {
                    return item.getHtmlText();
                }

                // Fallback: plain text
                if (item.getText() != null) {
                    return item.getText().toString();
                }
            }

            return "";
        }

        @android.webkit.JavascriptInterface
        public void logWebScript(String message) {
            Log.d("LogWebScript", message);
        }
    }
}