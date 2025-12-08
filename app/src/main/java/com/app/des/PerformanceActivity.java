package com.app.des;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class PerformanceActivity extends AppCompatActivity {

    private Spinner spinnerDataSize;
    private EditText etIterations, etKey;
    private RadioGroup rgAlgorithm, rgTestType;
    private Button btnStartTest, btnExport, btnClear;
    private ProgressBar progressBar;
    private TextView tvResults, tvTestInfo;

    private ArrayList<TestResult> testResults = new ArrayList<>();
    private boolean isTesting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_performance);  // Set the activity content from the layout resource
        initViews();
        setupDataSizeSpinner();
        setupListeners();
    }

    private void initViews() {
        spinnerDataSize = findViewById(R.id.spinnerDataSize);
        etIterations = findViewById(R.id.etIterations);
        etKey = findViewById(R.id.etKey);
        rgAlgorithm = findViewById(R.id.rgAlgorithm);
        rgTestType = findViewById(R.id.rgTestType);
        btnStartTest = findViewById(R.id.btnStartTest);
        btnExport = findViewById(R.id.btnExport);
        btnClear = findViewById(R.id.btnClear);
        progressBar = findViewById(R.id.progressBar);
        tvResults = findViewById(R.id.tvResults);
        tvTestInfo = findViewById(R.id.tvTestInfo);
    }

    private void setupDataSizeSpinner() {
        String[] dataSizes = {  //set different datasize for test
                "1 KB (1024 bytes)",
                "10 KB (10240 bytes)",
                "100 KB (102400 bytes)",
                "500 KB (512000 bytes)",
                "1 MB (1048576 bytes)",
                "5 MB (5242880 bytes)"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, dataSizes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDataSize.setAdapter(adapter);
        spinnerDataSize.setSelection(2); //
    }

    private void setupListeners() {
        btnStartTest.setOnClickListener(v -> startPerformanceTest());

        btnExport.setOnClickListener(v -> exportResultsToCSV());

        btnClear.setOnClickListener(v -> {
            testResults.clear();
            tvResults.setText("result is removed");
            tvTestInfo.setText("waiting test");
        });
    }

    private void startPerformanceTest() {
        if (isTesting) {
            Toast.makeText(this, "testing", Toast.LENGTH_SHORT).show();
            return;
        }

        // get test parameters
        String key = etKey.getText().toString().trim();
        if (key.length() < 8) {
            Toast.makeText(this, "Key must be at least 8 characters long", Toast.LENGTH_SHORT).show();
            return;
        }

        int iterations;
        try {
            iterations = Integer.parseInt(etIterations.getText().toString());
            if (iterations <= 0) {
                Toast.makeText(this, "iteration times must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "please enter vaild iteration times", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedSize = spinnerDataSize.getSelectedItem().toString();
        int dataSize = parseDataSize(selectedSize);

        // test algorithm
        int selectedAlgorithm = rgAlgorithm.getCheckedRadioButtonId();
        boolean testDES = false, testAES = false;

        if (selectedAlgorithm == R.id.rbDES || selectedAlgorithm == R.id.rbBoth) {
            testDES = true;
        }
        if (selectedAlgorithm == R.id.rbAES || selectedAlgorithm == R.id.rbBoth) {
            testAES = true;
        } else if (selectedAlgorithm == R.id.rbBoth) {
            testDES = true;
            testAES = true;
        }

        // test type
        int selectedTestType = rgTestType.getCheckedRadioButtonId();
        String testType = "encrypt";
        if (selectedTestType == R.id.rbDecrypt) {
            testType = "decrypt";
        } else if (selectedTestType == R.id.rbBothOps) {
            testType = "both";
        }

        //test information
        String testInfo = String.format(Locale.getDefault(),
                "Test Parameter:\n" +
                        "Data Size: %s\n" +
                        "Iteration Times: %d\n" +
                        "Algorithm: %s%s\n" +
                        "Test Type: %s",
                selectedSize, iterations,
                testDES ? "DES " : "",
                testAES ? "AES" : "",
                getTestTypeName(testType));

        tvTestInfo.setText(testInfo);

        // Start asynchronous performance test
        new PerformanceTestTask().execute(
                testDES, testAES, testType, dataSize, iterations, key);
    }

    private int parseDataSize(String sizeStr) {
        if (sizeStr.contains("1 KB")) return 1024;
        if (sizeStr.contains("10 KB")) return 10240;
        if (sizeStr.contains("100 KB")) return 102400;
        if (sizeStr.contains("500 KB")) return 512000;
        if (sizeStr.contains("1 MB")) return 1048576;
        if (sizeStr.contains("5 MB")) return 5242880;
        return 102400; // default is 100KB
    }

    private String getTestTypeName(String testType) {
        switch (testType) {
            case "encrypt": return "Encryption";
            case "decrypt": return "Decryption";
            case "both": return "Encryption+Decryption";
            default: return "Encryption";
        }
    }

    //export the result as .csv file
    private void exportResultsToCSV() {
        if (testResults.isEmpty()) {
            Toast.makeText(this, "No test results available for export", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
            String fileName = "performance_test_" + sdf.format(new Date()) + ".csv";
            File file = new File(getExternalFilesDir(null), fileName);

            FileWriter writer = new FileWriter(file);

            // CSV header row - defines column names
            writer.append("Algorithm,Operation,Data Size (Bytes),Iterations,Total Time (ns),Average Time (ns),Speed (Bytes/ns)\n");
            //write data rows for each test result
            for (TestResult result : testResults) {
                writer.append(String.format(Locale.US, "%s,%s,%d,%d,%d,%.2f,%.6f\n",
                        result.algorithm,
                        result.operation,
                        result.dataSize,
                        result.iterations,
                        result.totalTime,
                        result.averageTime,
                        result.speed));
            }

            writer.flush();
            writer.close();

            Toast.makeText(this, "result exposed to: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // asynchronous test task
    private class PerformanceTestTask extends AsyncTask<Object, String, ArrayList<TestResult>> {

        @Override
        protected void onPreExecute() {
            isTesting = true;
            btnStartTest.setEnabled(false);
            progressBar.setVisibility(View.VISIBLE);
            progressBar.setIndeterminate(true);
            tvResults.setText("testing...\n");
        }

        @Override
        protected ArrayList<TestResult> doInBackground(Object... params) {
            boolean testDES = (boolean) params[0];
            boolean testAES = (boolean) params[1];
            String testType = (String) params[2];
            int dataSize = (int) params[3];
            int iterations = (int) params[4];
            String key = (String) params[5];

            ArrayList<TestResult> results = new ArrayList<>();

            // generate test data
            byte[] testData = generateTestData(dataSize);

            // DES test
            if (testDES) {
                publishProgress("DES testing");

                if (testType.equals("encrypt") || testType.equals("both")) {
                    TestResult encryptResult = testDESEncrypt(testData, key, iterations);
                    results.add(encryptResult);
                    publishProgress("finish DES encryption test");
                }

                if (testType.equals("decrypt") || testType.equals("both")) {
                    // First encrypt to obtain ciphertext
                    byte[] cipherData;
                    try {
                        cipherData = DesEngine.encrypt(testData, key);
                        TestResult decryptResult = testDESDecrypt(cipherData, key, iterations);
                        results.add(decryptResult);
                        publishProgress("finish DES decryption test");
                    } catch (Exception e) {
                        publishProgress("DES decryption test failed: " + e.getMessage());
                    }
                }
            }

            // AES test
            if (testAES) {
                publishProgress("AES testing");

                if (testType.equals("encrypt") || testType.equals("both")) {
                    TestResult encryptResult = testAESEncrypt(testData, key, iterations);
                    results.add(encryptResult);
                    publishProgress("finish AES encryption test");
                }

                if (testType.equals("decrypt") || testType.equals("both")) {
                    byte[] cipherData;
                    try {
                        cipherData = AesEngine.encrypt(testData, key);
                        TestResult decryptResult = testAESDecrypt(cipherData, key, iterations);
                        results.add(decryptResult);
                        publishProgress("finish AES decryption test");
                    } catch (Exception e) {
                        publishProgress("AES decryption test failed: " + e.getMessage());
                    }
                }
            }

            return results;
        }

        @Override
        protected void onProgressUpdate(String... values) {
            if (values.length > 0) {
                tvResults.append(values[0] + "\n");
            }
        }

        @Override
        protected void onPostExecute(ArrayList<TestResult> results) {
            isTesting = false; //reset UI state after background task completion
            btnStartTest.setEnabled(true);
            progressBar.setVisibility(View.GONE);

            //debug logging to verify results received from background task
            Log.d("PerformanceTest", "onPostExecute: Received " + results.size() + " 个结果");
            for (int i = 0; i < results.size(); i++) {
                TestResult r = results.get(i);
                Log.d("PerformanceTest", "result[" + i + "]: " +
                        r.algorithm + " " + r.operation +
                        " totalTime=" + r.totalTime);
            }

            testResults.addAll(results); // add new results to cumulative collection for potential export
            displayResults(results);

            Toast.makeText(PerformanceActivity.this,
                    String.format("Test completed, total %d results", results.size()),
                    Toast.LENGTH_SHORT).show();
        }

        private byte[] generateTestData(int size) {
            byte[] data = new byte[size];
            for (int i = 0; i < size; i++) {
                data[i] = (byte) (i % 256);
            }
            return data;
        }

        private TestResult testDESEncrypt(byte[] data, String key, int iterations) {
            try {
                long startTime = System.nanoTime();

                for (int i = 0; i < iterations; i++) {
                    DesEngine.encrypt(data, key);
                }

                long endTime = System.nanoTime();
                long totalTime = endTime - startTime;
                double averageTime = (double) totalTime / iterations;
                double speed = (double) (data.length * iterations) / totalTime;

                return new TestResult("DES", "encrypt", data.length, iterations,
                        totalTime, averageTime, speed);

            } catch (Exception e) {
                return new TestResult("DES", "encrypt", data.length, iterations,
                        -1, -1, -1);
            }
        }

        private TestResult testDESDecrypt(byte[] data, String key, int iterations) {
            try {
                long startTime = System.nanoTime();

                for (int i = 0; i < iterations; i++) {
                    DesEngine.decrypt(data, key);
                }

                long endTime = System.nanoTime();
                long totalTime = endTime - startTime;
                double averageTime = (double) totalTime / iterations;
                double speed = (double) (data.length * iterations) / totalTime;

                return new TestResult("DES", "decrypt", data.length, iterations,
                        totalTime, averageTime, speed);

            } catch (Exception e) {
                return new TestResult("DES", "decrypt", data.length, iterations,
                        -1, -1, -1);
            }
        }

        private TestResult testAESEncrypt(byte[] data, String key, int iterations) {
            try {
                long startTime = System.nanoTime();

                for (int i = 0; i < iterations; i++) {
                    AesEngine.encrypt(data, key);
                }

                long endTime = System.nanoTime();
                long totalTime = endTime - startTime;
                double averageTime = (double) totalTime / iterations;
                double speed = (double) (data.length * iterations) / totalTime;

                return new TestResult("AES", "encrypt", data.length, iterations,
                        totalTime, averageTime, speed);

            } catch (Exception e) {
                return new TestResult("AES", "encrypt", data.length, iterations,
                        -1, -1, -1);
            }
        }

        private TestResult testAESDecrypt(byte[] data, String key, int iterations) {
            try {
                long startTime = System.nanoTime();

                for (int i = 0; i < iterations; i++) {
                    AesEngine.decrypt(data, key);
                }

                long endTime = System.nanoTime();
                long totalTime = endTime - startTime;
                double averageTime = (double) totalTime / iterations;
                double speed = (double) (data.length * iterations) / totalTime;

                return new TestResult("AES", "decrypt", data.length, iterations,
                        totalTime, averageTime, speed);

            } catch (Exception e) {
                return new TestResult("AES", "decrypt", data.length, iterations,
                        -1, -1, -1);
            }
        }
    }

    private void displayResults(ArrayList<TestResult> results) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== TEST RESUKT ===\n\n");

        for (TestResult result : results) {
            sb.append("Algorithm: ").append(result.algorithm).append("\n");
            sb.append("Operation: ").append(result.operation).append("\n");
            sb.append("Time: ").append(result.totalTime).append(" ns (")
                    .append(result.totalTime / 1_000_000).append(" ms)\n");
            sb.append("-------------------\n");
        }

        tvResults.setText(sb.toString());
    }

    private TestResult findResult(ArrayList<TestResult> results, String algorithm, String operation) {
        for (TestResult result : results) {
            if (result.algorithm.equals(algorithm) && result.operation.equals(operation)) {
                return result;
            }
        }
        return null;
    }

    private static class TestResult {
        String algorithm;
        String operation;
        int dataSize;
        int iterations;
        long totalTime;
        double averageTime;
        double speed;

        TestResult(String algorithm, String operation, int dataSize, int iterations,
                   long totalTime, double averageTime, double speed) {
            this.algorithm = algorithm;
            this.operation = operation;
            this.dataSize = dataSize;
            this.iterations = iterations;
            this.totalTime = totalTime;
            this.averageTime = averageTime;
            this.speed = speed;
        }
    }
}