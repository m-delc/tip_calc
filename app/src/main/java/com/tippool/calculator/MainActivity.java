package com.tippool.calculator;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageInfo;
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
    private EditText serverBartenderFullInput;
    private EditText serverBartenderHalfInput;
    private EditText barbackFullInput;
    private EditText barbackHalfInput;
    private EditText runnerFullInput;
    private EditText runnerHalfInput;
    private EditText busserFullInput;
    private EditText busserHalfInput;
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
        serverBartenderFullInput = findViewById(R.id.serverBartenderFullInput);
        serverBartenderHalfInput = findViewById(R.id.serverBartenderHalfInput);
        barbackFullInput = findViewById(R.id.barbackFullInput);
        barbackHalfInput = findViewById(R.id.barbackHalfInput);
        runnerFullInput = findViewById(R.id.runnerFullInput);
        runnerHalfInput = findViewById(R.id.runnerHalfInput);
        busserFullInput = findViewById(R.id.busserFullInput);
        busserHalfInput = findViewById(R.id.busserHalfInput);
        errorText = findViewById(R.id.errorText);
        pointValueText = findViewById(R.id.pointValueText);
        totalPointsText = findViewById(R.id.totalPointsText);
        resultsPanel = findViewById(R.id.resultsPanel);
        payoutRows = findViewById(R.id.payoutRows);
        TextView versionText = findViewById(R.id.versionText);
        Button calculateButton = findViewById(R.id.calculateButton);

        versionText.setText("v" + getVersionName());
        setupFieldNavigation();
        calculateButton.setOnClickListener(v -> calculate());
    }

    private void setupFieldNavigation() {
        cashInput.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        cashInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                serverBartenderFullInput.requestFocus();
                return true;
            }
            return false;
        });

        // Normal entry path deliberately skips all Half fields.
        autoAdvanceAfterDigit(serverBartenderFullInput, barbackFullInput, false);
        autoAdvanceAfterDigit(barbackFullInput, runnerFullInput, false);
        autoAdvanceAfterDigit(runnerFullInput, busserFullInput, false);
        autoAdvanceAfterDigit(busserFullInput, null, true);

        setupHalfField(serverBartenderHalfInput);
        setupHalfField(barbackHalfInput);
        setupHalfField(runnerHalfInput);
        setupHalfField(busserHalfInput);
    }

    private void setupHalfField(EditText field) {
        field.setImeOptions(EditorInfo.IME_ACTION_DONE);
        field.setOnEditorActionListener((v, actionId, event) -> {
            boolean done = actionId == EditorInfo.IME_ACTION_DONE
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER);
            if (done) {
                hideKeyboard(field);
                field.clearFocus();
                return true;
            }
            return false;
        });
    }

    private void autoAdvanceAfterDigit(EditText current, EditText next, boolean hideAfterEntry) {
        current.addTextChangedListener(new TextWatcher() {
            private boolean hadText;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                hadText = s.length() > 0;
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!hadText && s.length() == 1 && Character.isDigit(s.charAt(0))) {
                    if (hideAfterEntry) {
                        current.post(() -> {
                            hideKeyboard(current);
                            current.clearFocus();
                        });
                    } else if (next != null) {
                        next.requestFocus();
                    }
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
            List<TipCalculator.Role> roles = new ArrayList<>();
            roles.add(new TipCalculator.Role("Server/Bartender", 10,
                    count(serverBartenderFullInput), count(serverBartenderHalfInput)));
            roles.add(new TipCalculator.Role("Barback", 6,
                    count(barbackFullInput), count(barbackHalfInput)));
            roles.add(new TipCalculator.Role("Runner", 5,
                    count(runnerFullInput), count(runnerHalfInput)));
            roles.add(new TipCalculator.Role("Busser", 4,
                    count(busserFullInput), count(busserHalfInput)));

            TipCalculator.Result result = TipCalculator.calculate(cash, roles);
            render(result);
            hideKeyboard(findViewById(R.id.calculateButton));
        } catch (NumberFormatException e) {
            showError("Enter valid numbers.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private int count(EditText input) {
        String text = input.getText().toString().trim();
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }

    private void render(TipCalculator.Result result) {
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);
        pointValueText.setText("1 point = " + currency.format(result.pointValue));
        totalPointsText.setText(formatPoints(result.totalPoints) + " total points");
        payoutRows.removeAllViews();

        for (int i = 0; i < result.payouts.size(); i++) {
            payoutRows.addView(makePayoutRow(result.payouts.get(i), currency, i < result.payouts.size() - 1));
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
        name.setText(payout.role.name);
        name.setTextSize(16);
        name.setTextColor(getColor(R.color.text_primary));
        name.setTypeface(name.getTypeface(), android.graphics.Typeface.BOLD);
        left.addView(name);

        TextView counts = new TextView(this);
        StringBuilder countText = new StringBuilder();
        if (payout.role.fullCount > 0) {
            countText.append(payout.role.fullCount).append(" full");
        }
        if (payout.role.halfCount > 0) {
            if (countText.length() > 0) countText.append(" · ");
            countText.append(payout.role.halfCount).append(" half");
        }
        counts.setText(countText.toString());
        counts.setTextSize(13);
        counts.setTextColor(getColor(R.color.text_secondary));
        left.addView(counts);

        TextView total = new TextView(this);
        total.setText("Total " + currency.format(payout.roleTotal));
        total.setTextSize(12);
        total.setTextColor(getColor(R.color.text_secondary));
        left.addView(total);

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.END);

        if (payout.role.fullCount > 0) {
            TextView full = new TextView(this);
            full.setText(currency.format(payout.fullPerPerson) + " full");
            full.setTextSize(20);
            full.setTextColor(getColor(R.color.text_primary));
            full.setTypeface(full.getTypeface(), android.graphics.Typeface.BOLD);
            right.addView(full);
        }

        if (payout.role.halfCount > 0) {
            TextView half = new TextView(this);
            half.setText(currency.format(payout.halfPerPerson) + " half");
            half.setTextSize(payout.role.fullCount > 0 ? 16 : 20);
            half.setTextColor(getColor(R.color.text_primary));
            half.setTypeface(half.getTypeface(), android.graphics.Typeface.BOLD);
            right.addView(half);
        }

        row.addView(left);
        row.addView(right);
        return row;
    }

    private String formatPoints(BigDecimal points) {
        return points.stripTrailingZeros().toPlainString();
    }

    private String getVersionName() {
        try {
            PackageInfo packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            return packageInfo.versionName == null ? "" : packageInfo.versionName;
        } catch (Exception e) {
            return "";
        }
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
