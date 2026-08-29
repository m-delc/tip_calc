package com.tippool.calculator;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private EditText cashInput;
    private EditText serverBartenderInput;
    private EditText barbackInput;
    private EditText runnerInput;
    private EditText busserInput;
    private EditText halfCutInput;
    private TextView errorText;
    private TextView pointValueText;
    private TextView totalPointsText;
    private LinearLayout resultsPanel;
    private LinearLayout payoutRows;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cashInput = findViewById(R.id.cashInput);
        serverBartenderInput = findViewById(R.id.serverBartenderInput);
        barbackInput = findViewById(R.id.barbackInput);
        runnerInput = findViewById(R.id.runnerInput);
        busserInput = findViewById(R.id.busserInput);
        halfCutInput = findViewById(R.id.halfCutInput);
        errorText = findViewById(R.id.errorText);
        pointValueText = findViewById(R.id.pointValueText);
        totalPointsText = findViewById(R.id.totalPointsText);
        resultsPanel = findViewById(R.id.resultsPanel);
        payoutRows = findViewById(R.id.payoutRows);
        Button calculateButton = findViewById(R.id.calculateButton);

        setupFieldNavigation();
        calculateButton.setOnClickListener(v -> calculate());
    }

    private void setupFieldNavigation() {
        cashInput.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        cashInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                serverBartenderInput.requestFocus();
                return true;
            }
            return false;
        });

        autoAdvanceAfterDigit(serverBartenderInput, barbackInput);
        autoAdvanceAfterDigit(barbackInput, runnerInput);
        autoAdvanceAfterDigit(runnerInput, busserInput);
        autoAdvanceAfterDigit(busserInput, halfCutInput);

        halfCutInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        halfCutInput.setOnEditorActionListener((v, actionId, event) -> {
            boolean done = actionId == EditorInfo.IME_ACTION_DONE
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER);
            if (done) {
                hideKeyboard(halfCutInput);
                halfCutInput.clearFocus();
                return true;
            }
            return false;
        });
    }

    private void autoAdvanceAfterDigit(EditText current, EditText next) {
        current.addTextChangedListener(new TextWatcher() {
            private boolean hadText;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                hadText = s.length() > 0;
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!hadText && s.length() == 1 && Character.isDigit(s.charAt(0))) {
                    next.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void hideKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    private void calculate() {
        hideError();
        String rawCash = cashInput.getText().toString().trim().replace(",", "");
        if (rawCash.isEmpty()) {
            showError("Enter the total cash pool.");
            return;
        }

        try {
            BigDecimal cash = new BigDecimal(rawCash);
            BigDecimal halfCutPoints = decimal(halfCutInput);
            List<TipCalculator.Role> roles = new ArrayList<>();
            roles.add(new TipCalculator.Role("Server/Bartender", 10, count(serverBartenderInput)));
            roles.add(new TipCalculator.Role("Barback", 6, count(barbackInput)));
            roles.add(new TipCalculator.Role("Runner", 5, count(runnerInput)));
            roles.add(new TipCalculator.Role("Busser", 4, count(busserInput)));

            TipCalculator.Result result = TipCalculator.calculate(cash, roles, halfCutPoints);
            render(result);
            hideKeyboard(calculateButtonView());
        } catch (NumberFormatException e) {
            showError("Enter valid numbers.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private View calculateButtonView() {
        return findViewById(R.id.calculateButton);
    }

    private int count(EditText input) {
        String text = input.getText().toString().trim();
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }

    private BigDecimal decimal(EditText input) {
        String text = input.getText().toString().trim();
        return text.isEmpty() ? BigDecimal.ZERO : new BigDecimal(text);
    }

    private void render(TipCalculator.Result result) {
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);
        pointValueText.setText("1 point = " + currency.format(result.pointValue));
        totalPointsText.setText(formatPoints(result.totalPoints) + " total points");
        payoutRows.removeAllViews();

        int rowCount = result.payouts.size() + (result.halfCutPoints.compareTo(BigDecimal.ZERO) > 0 ? 1 : 0);
        int rowIndex = 0;
        for (TipCalculator.Payout payout : result.payouts) {
            rowIndex++;
            payoutRows.addView(makePayoutRow(payout, currency, rowIndex < rowCount));
        }
        if (result.halfCutPoints.compareTo(BigDecimal.ZERO) > 0) {
            payoutRows.addView(makeHalfCutRow(result, currency));
        }
        resultsPanel.setVisibility(View.VISIBLE);
    }

    private View makePayoutRow(TipCalculator.Payout payout, NumberFormat currency, boolean addSpacing) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, addSpacing ? dp(14) : dp(8));

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView name = new TextView(this);
        name.setText(payout.role.name + " × " + payout.role.count);
        name.setTextSize(16);
        name.setTextColor(getColor(R.color.text_primary));
        name.setTypeface(name.getTypeface(), android.graphics.Typeface.BOLD);
        left.addView(name);

        TextView total = new TextView(this);
        total.setText("Total " + currency.format(payout.roleTotal));
        total.setTextSize(13);
        total.setTextColor(getColor(R.color.text_secondary));
        left.addView(total);

        TextView each = new TextView(this);
        each.setText(currency.format(payout.perPerson) + " each");
        each.setTextSize(21);
        each.setTextColor(getColor(R.color.text_primary));
        each.setTypeface(each.getTypeface(), android.graphics.Typeface.BOLD);

        row.addView(left);
        row.addView(each);
        return row;
    }

    private View makeHalfCutRow(TipCalculator.Result result, NumberFormat currency) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView name = new TextView(this);
        name.setText("Half cut");
        name.setTextSize(16);
        name.setTextColor(getColor(R.color.text_primary));
        name.setTypeface(name.getTypeface(), android.graphics.Typeface.BOLD);
        left.addView(name);

        TextView points = new TextView(this);
        points.setText(formatPoints(result.halfCutPoints) + " points");
        points.setTextSize(13);
        points.setTextColor(getColor(R.color.text_secondary));
        left.addView(points);

        TextView payout = new TextView(this);
        payout.setText(currency.format(result.halfCutPayout));
        payout.setTextSize(21);
        payout.setTextColor(getColor(R.color.text_primary));
        payout.setTypeface(payout.getTypeface(), android.graphics.Typeface.BOLD);

        row.addView(left);
        row.addView(payout);
        return row;
    }

    private String formatPoints(BigDecimal points) {
        return points.stripTrailingZeros().toPlainString();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void showError(String message) {
        resultsPanel.setVisibility(View.GONE);
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        errorText.setVisibility(View.GONE);
    }
}
