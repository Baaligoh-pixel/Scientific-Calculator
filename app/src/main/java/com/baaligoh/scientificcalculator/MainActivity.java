package com.baaligoh.scientificcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import net.objecthunter.exp4j.function.Function;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private TextView tvInput, tvResult;
    private String input = "";
    private boolean isDegree = true;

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

        tvInput = findViewById(R.id.tvInput);
        tvResult = findViewById(R.id.tvResult);

        setClickListeners();
    }

    private void setClickListeners() {
        int[] buttonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
                R.id.btnDot, R.id.btnAdd, R.id.btnSubtract, R.id.btnMultiply,
                R.id.btnDivide, R.id.btnPercent, R.id.btnPi, R.id.btnSin,
                R.id.btnCos, R.id.btnTan, R.id.btnSinh, R.id.btnCosh,
                R.id.btnTanh, R.id.btnBrackets, R.id.btnSqrt, R.id.btnPow,
                R.id.btnLog, R.id.btnLn
        };

        View.OnClickListener listener = v -> {
            MaterialButton button = (MaterialButton) v;
            String btnText = button.getText().toString();

            if (btnText.equals("( )")) {
                handleBrackets();
            } else if (isScientificFunction(btnText)) {
                input += btnText + "(";
            } else if (btnText.equals("π")) {
                input += "π";
            } else {
                input += btnText;
            }
            tvInput.setText(input);
        };

        for (int id : buttonIds) {
            findViewById(id).setOnClickListener(listener);
        }

        findViewById(R.id.btnClear).setOnClickListener(v -> {
            input = "";
            tvInput.setText("");
            tvResult.setText("");
        });

        findViewById(R.id.btnBackspace).setOnClickListener(v -> {
            if (!input.isEmpty()) {
                input = input.substring(0, input.length() - 1);
                tvInput.setText(input);
            }
        });

        findViewById(R.id.btnEqual).setOnClickListener(v -> calculate());

        findViewById(R.id.btnDeg).setOnClickListener(v -> {
            isDegree = !isDegree;
            ((MaterialButton) v).setText(isDegree ? "deg" : "rad");
        });

        findViewById(R.id.btnAdvanced).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AdvancedOperationsActivity.class);
            startActivity(intent);
        });
    }

    private boolean isScientificFunction(String text) {
        return text.equals("sin") || text.equals("cos") || text.equals("tan") ||
               text.equals("sinh") || text.equals("cosh") || text.equals("tanh") ||
               text.equals("√") || text.equals("log") || text.equals("ln");
    }

    private void handleBrackets() {
        int openBrackets = 0;
        int closeBrackets = 0;
        for (char c : input.toCharArray()) {
            if (c == '(') openBrackets++;
            if (c == ')') closeBrackets++;
        }

        if (openBrackets == closeBrackets || input.endsWith("(")) {
            input += "(";
        } else {
            input += ")";
        }
    }

    private void calculate() {
        if (input.isEmpty()) return;
        try {
            String evalString = input.replace("π", "pi")
                                     .replace("×", "*")
                                     .replace("÷", "/")
                                     .replace("%", "/100")
                                     .replace("√", "sqrt")
                                     .replace("log", "log10")
                                     .replace("ln", "log");
            
            Function sinFunc = new Function("sin", 1) {
                @Override
                public double apply(double... args) {
                    double val = args[0];
                    if (isDegree) val = Math.toRadians(val);
                    return Math.sin(val);
                }
            };
            Function cosFunc = new Function("cos", 1) {
                @Override
                public double apply(double... args) {
                    double val = args[0];
                    if (isDegree) val = Math.toRadians(val);
                    return Math.cos(val);
                }
            };
            Function tanFunc = new Function("tan", 1) {
                @Override
                public double apply(double... args) {
                    double val = args[0];
                    if (isDegree) val = Math.toRadians(val);
                    return Math.tan(val);
                }
            };
            Function sinhFunc = new Function("sinh", 1) {
                @Override
                public double apply(double... args) {
                    return Math.sinh(args[0]);
                }
            };
            Function coshFunc = new Function("cosh", 1) {
                @Override
                public double apply(double... args) {
                    return Math.cosh(args[0]);
                }
            };
            Function tanhFunc = new Function("tanh", 1) {
                @Override
                public double apply(double... args) {
                    return Math.tanh(args[0]);
                }
            };

            Expression expression = new ExpressionBuilder(evalString)
                    .functions(sinFunc, cosFunc, tanFunc, sinhFunc, coshFunc, tanhFunc)
                    .variables("pi")
                    .build()
                    .setVariable("pi", Math.PI);

            double result = expression.evaluate();
            tvResult.setText("=" + new DecimalFormat("#,###.########").format(result));
        } catch (Exception e) {
            tvResult.setText("Error");
        }
    }
}