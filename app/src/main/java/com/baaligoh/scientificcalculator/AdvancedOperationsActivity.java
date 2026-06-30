package com.baaligoh.scientificcalculator;

import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class AdvancedOperationsActivity extends AppCompatActivity {

    private Spinner spinnerMatrixSize;
    private GridLayout gridMatrixA;
    private TextView tvMatrixResult, tvPCResult, tvStatsResult;
    private EditText etN, etR, etStatsData;
    private List<EditText> matrixInputs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_advanced_operations);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        spinnerMatrixSize = findViewById(R.id.spinnerMatrixSize);
        gridMatrixA = findViewById(R.id.gridMatrixA);
        tvMatrixResult = findViewById(R.id.tvMatrixResult);
        tvPCResult = findViewById(R.id.tvPCResult);
        tvStatsResult = findViewById(R.id.tvStatsResult);
        etN = findViewById(R.id.etN);
        etR = findViewById(R.id.etR);
        etStatsData = findViewById(R.id.etStatsData);

        setupMatrixGrid();
        setupPCListeners();
        setupStatsListeners();
        setupMatrixListeners();
    }

    private void setupMatrixGrid() {
        spinnerMatrixSize.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int size = position + 2; // 2x2, 3x3, 4x4
                updateMatrixUI(size);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        updateMatrixUI(2);
    }

    private void updateMatrixUI(int size) {
        gridMatrixA.removeAllViews();
        gridMatrixA.setColumnCount(size);
        gridMatrixA.setRowCount(size);
        matrixInputs.clear();

        for (int i = 0; i < size * size; i++) {
            EditText et = new EditText(this);
            et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
            et.setHint("0");
            et.setTextColor(getResources().getColor(R.color.white));
            et.setGravity(Gravity.CENTER);
            et.setWidth(120);
            gridMatrixA.addView(et);
            matrixInputs.add(et);
        }
    }

    private void setupMatrixListeners() {
        findViewById(R.id.btnDet).setOnClickListener(v -> {
            double[][] matrix = getMatrixFromUI();
            if (matrix == null) return;
            double det = calculateDeterminant(matrix);
            tvMatrixResult.setText("Determinant: " + det);
        });

        findViewById(R.id.btnTrans).setOnClickListener(v -> {
            double[][] matrix = getMatrixFromUI();
            if (matrix == null) return;
            double[][] trans = transpose(matrix);
            tvMatrixResult.setText("Transpose:\n" + matrixToString(trans));
        });

        findViewById(R.id.btnInv).setOnClickListener(v -> {
            double[][] matrix = getMatrixFromUI();
            if (matrix == null) return;
            double det = calculateDeterminant(matrix);
            if (det == 0) {
                tvMatrixResult.setText("Matrix is singular (no inverse)");
                return;
            }
            double[][] inv = calculateInverse(matrix);
            tvMatrixResult.setText("Inverse:\n" + matrixToString(inv));
        });
    }

    private double[][] getMatrixFromUI() {
        int size = spinnerMatrixSize.getSelectedItemPosition() + 2;
        double[][] matrix = new double[size][size];
        try {
            for (int i = 0; i < matrixInputs.size(); i++) {
                String val = matrixInputs.get(i).getText().toString();
                matrix[i / size][i % size] = val.isEmpty() ? 0 : Double.parseDouble(val);
            }
            return matrix;
        } catch (Exception e) {
            Toast.makeText(this, "Invalid Matrix Input", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private String matrixToString(double[][] m) {
        StringBuilder sb = new StringBuilder();
        for (double[] row : m) {
            for (double val : row) {
                sb.append(String.format("%.2f  ", val));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private double calculateDeterminant(double[][] matrix) {
        int n = matrix.length;
        if (n == 1) return matrix[0][0];
        if (n == 2) return matrix[0][0] * matrix[1][1] - matrix[0][1] * matrix[1][0];
        
        double det = 0;
        for (int i = 0; i < n; i++) {
            det += Math.pow(-1, i) * matrix[0][i] * calculateDeterminant(getSubMatrix(matrix, 0, i));
        }
        return det;
    }

    private double[][] getSubMatrix(double[][] matrix, int row, int col) {
        int n = matrix.length;
        double[][] sub = new double[n - 1][n - 1];
        int r = 0;
        for (int i = 0; i < n; i++) {
            if (i == row) continue;
            int c = 0;
            for (int j = 0; j < n; j++) {
                if (j == col) continue;
                sub[r][c] = matrix[i][j];
                c++;
            }
            r++;
        }
        return sub;
    }

    private double[][] transpose(double[][] matrix) {
        int n = matrix.length;
        double[][] trans = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) trans[i][j] = matrix[j][i];
        }
        return trans;
    }

    private double[][] calculateInverse(double[][] matrix) {
        int n = matrix.length;
        double det = calculateDeterminant(matrix);
        double[][] adj = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                adj[j][i] = Math.pow(-1, i + j) * calculateDeterminant(getSubMatrix(matrix, i, j));
            }
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) adj[i][j] /= det;
        }
        return adj;
    }

    private void setupPCListeners() {
        findViewById(R.id.btnNPr).setOnClickListener(v -> {
            try {
                long n = Long.parseLong(etN.getText().toString());
                long r = Long.parseLong(etR.getText().toString());
                if (n < r) throw new Exception();
                tvPCResult.setText("Result: " + (factorial(n) / factorial(n - r)));
            } catch (Exception e) {
                Toast.makeText(this, "Invalid n or r", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnNCr).setOnClickListener(v -> {
            try {
                long n = Long.parseLong(etN.getText().toString());
                long r = Long.parseLong(etR.getText().toString());
                if (n < r) throw new Exception();
                tvPCResult.setText("Result: " + (factorial(n) / (factorial(r) * factorial(n - r))));
            } catch (Exception e) {
                Toast.makeText(this, "Invalid n or r", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private long factorial(long n) {
        if (n <= 1) return 1;
        return n * factorial(n - 1);
    }

    private void setupStatsListeners() {
        findViewById(R.id.btnStatsCalc).setOnClickListener(v -> {
            try {
                String[] parts = etStatsData.getText().toString().split(",");
                double sum = 0;
                List<Double> data = new ArrayList<>();
                for (String p : parts) {
                    double d = Double.parseDouble(p.trim());
                    sum += d;
                    data.add(d);
                }
                double mean = sum / data.size();
                double sqSum = 0;
                for (double d : data) sqSum += Math.pow(d - mean, 2);
                double stdDev = Math.sqrt(sqSum / data.size());

                tvStatsResult.setText(String.format("Mean: %.4f\nStd Dev: %.4f", mean, stdDev));
            } catch (Exception e) {
                Toast.makeText(this, "Invalid data (use comma)", Toast.LENGTH_SHORT).show();
            }
        });
    }
}