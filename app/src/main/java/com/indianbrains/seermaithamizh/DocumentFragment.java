package com.indianbrains.seermaithamizh;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.indianbrains.seermaithamizh.constants.AppConstants;
import com.indianbrains.seermaithamizh.helpers.MyLogger;
import com.indianbrains.seermaithamizh.helpers.NetworkUtils;

public class DocumentFragment extends Fragment {
    private static final String TAG = "DocumentFragment";
    private WebView webView;
    private String document;

    public static DocumentFragment newInstance(String document) {
        DocumentFragment fragment = new DocumentFragment();
        fragment.setArguments(createBundle(document));
        return fragment;
    }

    private static Bundle createBundle(String document) {
        Bundle bundle = new Bundle();
        bundle.putString("document", document);
        return bundle;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            document = getArguments().getString("document");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_document, container, false);
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        webView = view.findViewById(R.id.wvDocument);
        WebSettings webSettings = webView.getSettings();

        // Check if the device has an active network connection
        if (NetworkUtils.isNetworkAvailable(requireContext())) {
            // If internet is connected, clear cache and load the page from server
            webView.clearCache(false);
            webView.loadUrl(AppConstants.URL_PATH + document);
        } else {
            webSettings.setCacheMode(WebSettings.LOAD_CACHE_ONLY);
            webView.loadUrl(AppConstants.URL_PATH + document);
        }

        // Enable Zoom Behavior
        webSettings.setSupportZoom(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);

        // Load Offline Page if Error Occurs
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                MyLogger.d(TAG, "onReceivedError: " + error.getErrorCode() + " : " + error.getDescription());
                // Load the offline page from the assets folder
                webView.loadUrl("file:///android_asset/offline.html");
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (request.getUrl().toString().endsWith(AppConstants.DOWNLOAD_LINK)) {
                    // Open the URL in an external browser
                    String url = request.getUrl().toString();
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                    return true; // Indicate that the URL is handled
                }
                // Otherwise, load the link inside the WebView
                return super.shouldOverrideUrlLoading(view, request);
            }
        });
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("scrollX", webView.getScrollX());
        outState.putInt("scrollY", webView.getScrollY());
        MyLogger.d("DocumentFragment", "onSaveInstanceState: x,y = " + webView.getScrollX() + "," + webView.getScrollY());
    }

    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        if (savedInstanceState != null) {
            int scrollX = savedInstanceState.getInt("scrollX");
            int scrollY = savedInstanceState.getInt("scrollY");

            float scrollRatio = 0;
            if (document.equals(AppConstants.DOC_TEXT_DESC))
                scrollRatio = 1.78f; // 15369/8636
            else if (document.equals(AppConstants.DOC_TABLE_DESC))
                scrollRatio = 1.09f; // 10525/9633

            if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT)
                scrollY = (int) (scrollY * scrollRatio);
            else
                scrollY = (int) (scrollY / scrollRatio);

            webView.scrollTo(scrollX, scrollY);
        }
    }
}
