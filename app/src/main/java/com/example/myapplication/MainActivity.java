package com.example.myapplication;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
// ...keep the rest of the imports and code below/ Keep your project's existing package line

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etUrl;
    private Button btnDownload;
    private ImageView ivImage;
    private ProgressBar progressBar;
    private TextView tvMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etUrl = findViewById(R.id.etUrl);
        btnDownload = findViewById(R.id.btnDownload);
        ivImage = findViewById(R.id.ivImage);
        progressBar = findViewById(R.id.progressBar);
        tvMessage = findViewById(R.id.tvMessage);

        btnDownload.setOnClickListener(v -> {
            String urlText = etUrl.getText().toString().trim();

            if (urlText.isEmpty()) {
                tvMessage.setText("Please enter an image URL.");
                return;
            }

            String lowerUrl = urlText.toLowerCase(Locale.ROOT);
            if (!lowerUrl.startsWith("http://") && !lowerUrl.startsWith("https://")) {
                tvMessage.setText("URL must start with http:// or https://");
                return;
            }

            downloadImage(urlText);
        });
    }

    private void downloadImage(String urlString) {
        progressBar.setVisibility(View.VISIBLE);
        btnDownload.setEnabled(false);
        ivImage.setImageDrawable(null);
        tvMessage.setText("Downloading...");

        new Thread(() -> {
            HttpURLConnection connection = null;
            InputStream inputStream = null;

            try {
                URL url = new URL(urlString);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.connect();

                int responseCode = connection.getResponseCode();

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    inputStream = connection.getInputStream();
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                    runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        btnDownload.setEnabled(true);

                        if (bitmap != null) {
                            ivImage.setImageBitmap(bitmap);
                            tvMessage.setText("Image downloaded successfully.");
                        } else {
                            tvMessage.setText("Failed to decode image. Make sure the URL points directly to an image.");
                        }
                    });
                } else {
                    runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        btnDownload.setEnabled(true);
                        tvMessage.setText("Error: Server returned HTTP " + responseCode);
                    });
                }

            } catch (MalformedURLException e) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    btnDownload.setEnabled(true);
                    tvMessage.setText("Error: Invalid URL.");
                });
            } catch (IOException e) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    btnDownload.setEnabled(true);
                    tvMessage.setText("Error: Network failure (" + e.getMessage() + ")");
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    btnDownload.setEnabled(true);
                    tvMessage.setText("Error: " + e.getMessage());
                });
            } finally {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (IOException ignored) {
                    }
                }
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();
    }
}